package com.pubg.imobile.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.view.isVisible
import com.pubg.imobile.engine.EngineState
import com.pubg.imobile.engine.SceneAnalyzer
import com.pubg.imobile.model.AppSettings

/**
 * The compact companion panel. Dragging, pinching and snapping are handled by the service;
 * this class only builds the sheet and repaints the readouts.
 */
class PanelView(context: Context) : LinearLayout(context) {

    var onArm: (() -> Unit)? = null
    var onOpenApp: (() -> Unit)? = null
    var onCollapse: (() -> Unit)? = null
    var onClose: (() -> Unit)? = null
    var onOpacity: ((Float) -> Unit)? = null
    var onSize: ((Float) -> Unit)? = null

    private val density = context.resources.displayMetrics.density
    private fun dp(value: Int): Int = (value * density).toInt()

    private val values = LinkedHashMap<String, TextView>()
    private val rows = LinkedHashMap<String, View>()

    private val header: LinearLayout
    private val dot: TextView
    private val title: TextView
    private val openApp: TextView
    private val collapse: TextView
    private val close: TextView
    private val armButton: TextView
    private val content: LinearLayout
    private val controls: LinearLayout

    private var collapsed = false

    init {
        orientation = VERTICAL
        setPadding(dp(12), dp(10), dp(12), dp(10))
        background = GradientDrawable().apply {
            cornerRadius = dp(16).toFloat()
            setColor(Color.parseColor("#F00A1014"))
            setStroke(dp(1), Color.parseColor("#552BE38A"))
        }

        header = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        dot = TextView(context).apply {
            text = "◉"
            setTextColor(Color.parseColor("#2BE38A"))
            textSize = 17f
            setPadding(dp(4), 0, dp(8), 0)
            setOnClickListener { toggleCollapsed() }
        }
        title = TextView(context).apply {
            text = "SANJOY HACK"
            setTextColor(Color.parseColor("#2BE38A"))
            textSize = 10f
            typeface = Typeface.MONOSPACE
        }
        header.addView(dot)
        header.addView(title, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))

        openApp = TextView(context).apply {
            text = "⤢"
            setTextColor(Color.parseColor("#3DC8FF"))
            textSize = 14f
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener { onOpenApp?.invoke() }
        }
        collapse = TextView(context).apply {
            text = "–"
            setTextColor(Color.parseColor("#E8EDF2"))
            textSize = 15f
            setPadding(dp(8), 0, dp(8), 0)
            setOnClickListener { setCollapsed(true) }
        }
        close = TextView(context).apply {
            text = "✕"
            setTextColor(Color.parseColor("#FF5B5B"))
            textSize = 13f
            setPadding(dp(8), 0, 0, 0)
            setOnClickListener { onClose?.invoke() }
        }
        header.addView(openApp)
        header.addView(collapse)
        header.addView(close)
        addView(header)

        content = LinearLayout(context).apply { orientation = VERTICAL }
        addView(content)

        armButton = TextView(context).apply {
            text = "ARM ON"
            setTextColor(Color.parseColor("#07090C"))
            textSize = 12f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(9), dp(8), dp(9))
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#2BE38A"))
            }
            setOnClickListener { onArm?.invoke() }
        }
        content.addView(armButton, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(8)
            bottomMargin = dp(4)
        })

        addRow(content, "status", "AI")
        addRow(content, "fps", "Processed FPS")
        addRow(content, "players", "Visible players")
        addRow(content, "confidence", "Top confidence")
        addRow(content, "latency", "Latency")
        addRow(content, "capture", "Capture")
        addRow(content, "health", "Enemy HP")
        addRow(content, "battery", "Battery")
        addRow(content, "thermal", "Thermal")
        addRow(content, "profile", "Vision profile")

        controls = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(0, dp(6), 0, 0)
        }
        content.addView(controls)

        controls.addView(caption("Opacity"))
        controls.addView(SeekBar(context).apply {
            max = 100
            progress = 90
            setOnSeekBarChangeListener(object : SimpleSeek() {
                override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) onOpacity?.invoke((progress / 100f).coerceIn(0.15f, 1f))
                }
            })
        })
        controls.addView(caption("Size"))
        controls.addView(SeekBar(context).apply {
            max = 100
            progress = 33
            setOnSeekBarChangeListener(object : SimpleSeek() {
                override fun onProgressChanged(bar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) onSize?.invoke((0.6f + progress / 100f * 1.2f).coerceIn(0.6f, 1.8f))
                }
            })
        })

        render(EngineState(), AppSettings())
    }

    private fun caption(text: String): TextView = TextView(context).apply {
        this.text = text
        setTextColor(Color.parseColor("#98A5B3"))
        textSize = 10.5f
        setPadding(0, dp(6), 0, 0)
    }

    private fun addRow(parent: LinearLayout, key: String, label: String) {
        val row = LinearLayout(context).apply { orientation = HORIZONTAL }
        val caption = TextView(context).apply {
            text = label
            setTextColor(Color.parseColor("#98A5B3"))
            textSize = 10.5f
            setPadding(0, dp(2), dp(6), dp(2))
        }
        val value = TextView(context).apply {
            text = "—"
            setTextColor(Color.parseColor("#E8EDF2"))
            textSize = 11.5f
            typeface = Typeface.MONOSPACE
            setPadding(0, dp(2), 0, dp(2))
        }
        row.addView(caption, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))
        row.addView(value)
        values[key] = value
        rows[key] = row
        parent.addView(row)
    }

    private fun toggleCollapsed() {
        if (collapsed) setCollapsed(false) else onCollapse?.invoke()
    }

    fun setCollapsed(value: Boolean) {
        collapsed = value
        content.isVisible = !value
        title.isVisible = !value
        openApp.isVisible = !value
        collapse.isVisible = !value
        close.isVisible = !value
        dot.text = if (value) "◉ EXPAND" else "◉"
    }

    fun isCollapsed(): Boolean = collapsed

    fun applyAppearance(alpha: Float, scale: Float) {
        this.alpha = alpha.coerceIn(0.15f, 1f)
        scaleX = scale.coerceIn(0.6f, 1.8f)
        scaleY = scale.coerceIn(0.6f, 1.8f)
    }

    fun render(state: EngineState, settings: AppSettings) {
        val armed = settings.masterEnabled
        armButton.text = if (armed) "ARM ON" else "ARM OFF"
        armButton.setTextColor(if (armed) Color.parseColor("#07090C") else Color.parseColor("#FF5B5B"))
        (armButton.background as? GradientDrawable)?.setColor(
            if (armed) Color.parseColor("#2BE38A") else Color.parseColor("#1A2026")
        )

        values["status"]?.text = when {
            state.error != null -> state.error
            state.running -> state.status
            else -> state.status
        }
        values["fps"]?.text = if (state.running) "%.1f".format(state.fps) else "—"
        values["players"]?.text = if (state.running) state.playerCount.toString() else "—"
        values["confidence"]?.text =
            if (state.running && state.topConfidence > 0f) "${(state.topConfidence * 100).toInt()}%" else "—"
        values["latency"]?.text = if (state.running) "${state.latencyMs.toInt()} ms" else "—"
        values["capture"]?.text = when {
            state.captureActive -> "On · ${state.captureW}×${state.captureH}"
            state.running -> "Waiting"
            else -> "Off"
        }
        values["health"]?.text = state.health?.let { reading ->
            if (!reading.hasValue) "—" else "${reading.summary()} (${reading.label})"
        } ?: "—"
        values["battery"]?.text = "${state.battery}%"
        values["thermal"]?.text = state.thermal
        values["profile"]?.text = SceneAnalyzer.label(state.profile)

        rows["status"]?.isVisible = true
        rows["fps"]?.isVisible = settings.showFps
        rows["players"]?.isVisible = settings.showPlayers
        rows["confidence"]?.isVisible = settings.showConfidence
        rows["latency"]?.isVisible = settings.showLatency
        rows["capture"]?.isVisible = settings.showCapture
        rows["health"]?.isVisible = settings.showHealth && settings.healthEnabled
        rows["battery"]?.isVisible = settings.showBattery
        rows["thermal"]?.isVisible = settings.showThermal
        rows["profile"]?.isVisible = settings.showProfile
    }

    private abstract class SimpleSeek : SeekBar.OnSeekBarChangeListener {
        override fun onStartTrackingTouch(bar: SeekBar?) = Unit
        override fun onStopTrackingTouch(bar: SeekBar?) = Unit
    }
}
