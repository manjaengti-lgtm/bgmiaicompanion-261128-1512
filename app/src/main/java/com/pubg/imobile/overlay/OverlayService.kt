package com.pubg.imobile.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.WindowManager
import androidx.core.content.ContextCompat
import com.pubg.imobile.CompanionApp
import com.pubg.imobile.MainActivity
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.SecurityEventType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Owns the two overlay windows: the non-touchable box sheet and the movable panel.
 * Nothing is drawn when the engine has no boxes, and the service never stops because
 * the panel was hidden.
 */
class OverlayService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val container get() = (application as CompanionApp).container
    private lateinit var windowManager: WindowManager
    private val handler = Handler(Looper.getMainLooper())

    private var espView: EspOverlayView? = null
    private var panel: PanelView? = null
    private var panelParams: WindowManager.LayoutParams? = null

    private var settings: AppSettings = AppSettings()
    private var stateJob: Job? = null
    private var settingsJob: Job? = null
    private var obscuredLogged = false

    private val foregroundCheck = object : Runnable {
        override fun run() {
            checkForeground()
            handler.postDelayed(this, 2500)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        windowManager = getSystemService(WindowManager::class.java)
        settingsJob = scope.launch {
            container.settings.settings.collect { value ->
                settings = value
                applyAppearance()
            }
        }
        stateJob = scope.launch {
            container.engine.state.collect { value ->
                espView?.submit(value, settings)
                panel?.render(value, settings)
            }
        }
        addEspSheet()
        addPanel()
        handler.postDelayed(foregroundCheck, 2500)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        container.engine.onScreenSizeChanged()
    }

    override fun onDestroy() {
        handler.removeCallbacks(foregroundCheck)
        stateJob?.cancel()
        settingsJob?.cancel()
        espView?.let { runCatching { windowManager.removeView(it) } }
        panel?.let { runCatching { windowManager.removeView(it) } }
        espView = null
        panel = null
        super.onDestroy()
    }

    private fun addEspSheet() {
        val view = EspOverlayView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        runCatching { windowManager.addView(view, params) }
        espView = view
    }

    private fun addPanel() {
        val view = PanelView(this)
        view.onArm = { toggleMaster() }
        view.onOpenApp = { openApp() }
        view.onClose = { closeEverything() }
        view.onCollapse = { view.setCollapsed(true) }
        view.onOpacity = { value -> scope.launch { container.settings.update { it.copy(overlayAlpha = value) } } }
        view.onSize = { value -> scope.launch { container.settings.update { it.copy(overlayScale = value) } } }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = settings.panelX
            y = settings.panelY
        }
        runCatching { windowManager.addView(view, params) }
        panel = view
        panelParams = params
        attachGestures(view, params)
        applyAppearance()
        view.render(container.engine.state.value, settings)
    }

    private fun attachGestures(view: View, params: WindowManager.LayoutParams) {
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var dragging = false

        val scaleDetector = ScaleGestureDetector(
            this,
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val next = (settings.overlayScale * detector.scaleFactor).coerceIn(0.6f, 1.8f)
                    scope.launch { container.settings.update { it.copy(overlayScale = next) } }
                    return true
                }
            }
        )

        view.setOnTouchListener { _, event ->
            scaleDetector.onTouchEvent(event)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    dragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    if (scaleDetector.isInProgress) return@setOnTouchListener true
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) dragging = true
                    if (dragging) {
                        params.x = (startX + dx).coerceAtLeast(0)
                        params.y = (startY + dy).coerceAtLeast(0)
                        runCatching { windowManager.updateViewLayout(view, params) }
                    }
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging) {
                        snapToEdge(params, view)
                        persistPosition(params)
                    }
                    true
                }

                else -> false
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun snapToEdge(params: WindowManager.LayoutParams, view: View) {
        if (!settings.edgeSnap) return
        val metrics = resources.displayMetrics
        val panelWidth = if (view.width > 0) view.width else metrics.widthPixels / 2
        val centre = params.x + panelWidth / 2
        params.x = if (centre < metrics.widthPixels / 2) dp(12)
        else (metrics.widthPixels - panelWidth - dp(12)).coerceAtLeast(0)
        params.y = params.y.coerceIn(dp(24), (metrics.heightPixels - dp(200)).coerceAtLeast(dp(24)))
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun persistPosition(params: WindowManager.LayoutParams) {
        scope.launch { container.settings.update { it.copy(panelX = params.x, panelY = params.y) } }
    }

    private fun applyAppearance() {
        panel?.applyAppearance(settings.overlayAlpha, settings.overlayScale)
        val params = panelParams ?: return
        val view = panel ?: return
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun toggleMaster() {
        scope.launch {
            val next = !settings.masterEnabled
            container.settings.update { it.copy(masterEnabled = next) }
            container.securityLog.log(
                if (next) SecurityEventType.ARM_ON else SecurityEventType.ARM_OFF,
                "INFO",
                "source" to "panel"
            )
        }
    }

    private fun openApp() {
        runCatching {
            startActivity(
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    private fun closeEverything() {
        runCatching { stopService(Intent(this, com.pubg.imobile.capture.CaptureService::class.java)) }
        stopSelf()
    }

    /**
     * When the game comes to the front the panel steps out of the way to a dot, so the
     * HUD is not covered, and the drop-in is written to the security log once.
     */
    private fun checkForeground() {
        val view = panel ?: return
        val gameForeground = CompanionAccessibilityService.instance?.isGameForeground() ?: false
        if (gameForeground && !view.isCollapsed()) {
            view.setCollapsed(true)
            if (!obscuredLogged) {
                obscuredLogged = true
                container.engine.notifyOverlayObscured("panel collapsed while the game is in front")
            }
        } else if (!gameForeground) {
            obscuredLogged = false
        }
    }

    companion object {
        fun start(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            runCatching {
                ContextCompat.startForegroundService(
                    context,
                    Intent(context, OverlayService::class.java)
                )
            }
        }

        fun stop(context: Context) {
            runCatching { context.stopService(Intent(context, OverlayService::class.java)) }
        }
    }
}
