package com.pubg.imobile.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.PowerManager
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.Display
import com.pubg.imobile.data.ModelRepository
import com.pubg.imobile.data.SecurityLogRepository
import com.pubg.imobile.data.SettingsRepository
import com.pubg.imobile.data.SprayProfileRepository
import com.pubg.imobile.input.CompanionAccessibilityService
import com.pubg.imobile.model.AimMode
import com.pubg.imobile.model.AppSettings
import com.pubg.imobile.model.Backend
import com.pubg.imobile.model.DetClass
import com.pubg.imobile.model.Detection
import com.pubg.imobile.model.HealthReading
import com.pubg.imobile.model.HudMap
import com.pubg.imobile.model.HudRegion
import com.pubg.imobile.model.NormProfile
import com.pubg.imobile.model.Provider
import com.pubg.imobile.model.SceneClass
import com.pubg.imobile.model.SecurityEventType
import com.pubg.imobile.model.SpraySample
import com.pubg.imobile.model.Track
import com.pubg.imobile.model.modelById
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

/** Aim point in capture pixels. Converted to real screen pixels before any touch is sent. */
data class AimTarget(val x: Float, val y: Float, val trackId: Int)

data class EngineState(
    val running: Boolean = false,
    val status: String = "Idle",
    val error: String? = null,
    val captureActive: Boolean = false,
    val backend: String = "—",
    val profile: NormProfile = NormProfile.NEUTRAL,
    val scene: SceneClass = SceneClass.MATCH,
    val fps: Float = 0f,
    val latencyMs: Float = 0f,
    val dropped: Int = 0,
    val tracks: List<Track> = emptyList(),
    val playerCount: Int = 0,
    val avgConfidence: Float = 0f,
    val topConfidence: Float = 0f,
    val battery: Int = 100,
    val thermal: String = "Nominal",
    val thermalSeverity: Int = 0,
    val aimTarget: AimTarget? = null,
    val aimEngaged: Boolean = false,
    val health: HealthReading? = null,
    val healthTrackId: Int = -1,
    val captureW: Int = 0,
    val captureH: Int = 0,
    val screenW: Int = 0,
    val screenH: Int = 0,
    val hudRegions: List<HudRegion> = emptyList(),
    val dropsPerSecond: Int = 0,
    val stageSceneMs: Float = 0f,
    val stagePreMs: Float = 0f,
    val stageInferMs: Float = 0f,
    val stagePostMs: Float = 0f,
    val armed: Boolean = true,
    val framesProcessed: Int = 0
)

/** Live state of the spray recorder, so the screen can plot the curve while it is being taken. */
data class RecordState(
    val active: Boolean = false,
    val weapon: String = "",
    val take: Int = 0,
    val remainingMs: Long = 0,
    val samples: List<Float> = emptyList(),
    val finished: Boolean = false
)

sealed interface StartOutcome {
    data object Started : StartOutcome
    data class Blocked(val reasons: List<String>) : StartOutcome
    data class Failed(val message: String) : StartOutcome
}

/**
 * Capture + inference + tracking + aim orchestration. Everything runs off the main thread;
 * frames live in memory only and the queue always drops the oldest frame instead of stacking lag.
 */
class CompanionEngine(
    private val context: Context,
    private val settings: SettingsRepository,
    private val log: SecurityLogRepository,
    private val models: ModelRepository,
    private val sprays: SprayProfileRepository,
    private val scope: CoroutineScope
) {

    private val _state = MutableStateFlow(EngineState())
    val state: StateFlow<EngineState> = _state.asStateFlow()

    private val _record = MutableStateFlow(RecordState())
    val record: StateFlow<RecordState> = _record.asStateFlow()

    @Volatile
    private var cfg: AppSettings = AppSettings()

    private val queue = FrameQueue(2)
    private val detector = OnnxDetector()
    private val tracker = Tracker()

    @Volatile
    private var running = false
    private var worker: Thread? = null
    private var captureThread: HandlerThread? = null

    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null

    private var captureW = 0
    private var captureH = 0
    private var screenW = 0
    private var screenH = 0
    private var scaleX = 1f
    private var scaleY = 1f

    @Volatile
    private var lastFrameAt = 0L

    @Volatile
    private var projectionRevoked = false

    private var profileCandidate = NormProfile.NEUTRAL
    private var profileHold = 0
    private var activeProfile = NormProfile.NEUTRAL

    private var frameWindowStart = 0L
    private var framesInWindow = 0
    private var lastDropCount = 0
    private var dropWindowStart = 0L
    private var dropWindowCount = 0
    private var framesProcessed = 0

    private var aimJob: Job? = null
    private var recoilJob: Job? = null
    private var batteryJob: Job? = null
    private var watchdogJob: Job? = null
    private var recordJob: Job? = null
    private var aimAcquiredAt = 0L
    private var aimTargetId = -1
    private var overshootUsed = false
    private var sprayIndex = 0
    private var hudMap: HudMap? = null

    private var gridBuffer: IntArray? = null
    private val recordSamples = ArrayList<Float>(96)

    @Volatile
    private var appliedThermalStep = 0

    @Volatile
    var lastAimDragX: Float = 0f
        private set

    @Volatile
    var lastAimDragY: Float = 0f
        private set

    private val powerManager = context.getSystemService(PowerManager::class.java)

    private val thermalListener = PowerManager.OnThermalStatusChangedListener { status ->
        val label = thermalLabel(status)
        _state.value = _state.value.copy(thermal = label, thermalSeverity = status)
        if (status >= PowerManager.THERMAL_STATUS_MODERATE) {
            log.log(SecurityEventType.THERMAL_WARNING, "WARN", "status" to label)
        }
        if (status >= PowerManager.THERMAL_STATUS_SEVERE && cfg.thermalStepDown && appliedThermalStep < status) {
            appliedThermalStep = status
            scope.launch {
                settings.update { current ->
                    current.copy(
                        targetFps = when {
                            current.targetFps > 90 -> 90
                            current.targetFps > 60 -> 60
                            current.targetFps > 30 -> 30
                            else -> 30
                        }
                    )
                }
            }
        }
    }

    init {
        scope.launch { settings.settings.collect { cfg = it; _state.value = _state.value.copy(armed = it.masterEnabled) } }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) powerManager?.addThermalStatusListener(thermalListener)
        }
    }

    fun noteStatus(text: String) {
        _state.value = _state.value.copy(status = text)
    }

    fun compatibilityIssues(): List<String> {
        val issues = ArrayList<String>()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            issues.add("Android 11 (API 30) or newer is required.")
        }
        if (models.installedIds().isEmpty()) {
            issues.add("No detection model available yet — the bundled model is still being put in place.")
        }
        if (context.getSystemService(Context.DISPLAY_SERVICE) == null) {
            issues.add("No display service available for capture.")
        }
        return issues
    }

    suspend fun start(): StartOutcome {
        if (running) return StartOutcome.Started
        val config = settings.current()
        cfg = config
        val issues = compatibilityIssues()
        if (issues.isNotEmpty()) {
            log.log(SecurityEventType.COMPAT_BLOCKED, "WARN", "issues" to issues.joinToString("; "))
            _state.value = _state.value.copy(error = issues.first(), status = "Blocked")
            return StartOutcome.Blocked(issues)
        }
        val modelId = config.activeModelId
        val loaded = models.loadVerified(modelId)
        if (loaded.isFailure) {
            val message = loaded.exceptionOrNull()?.message ?: "Model could not be loaded"
            _state.value = _state.value.copy(error = message, status = "Model error")
            return StartOutcome.Failed(message)
        }
        val info = modelById(modelId)
        val preferred = if (config.provider == Provider.CPU) Backend.CPU else Backend.NNAPI
        val backendResult = detector.load(loaded.getOrThrow(), info.inputSize, info.labels.size, preferred)
        if (backendResult.isFailure) {
            val message = backendResult.exceptionOrNull()?.message ?: "Model failed to initialise"
            _state.value = _state.value.copy(error = message, status = "Model error")
            return StartOutcome.Failed(message)
        }
        tracker.reset()
        log.log(
            SecurityEventType.MODEL_LOADED,
            "INFO",
            "model" to modelId,
            "backend" to backendResult.getOrThrow().name
        )
        running = true
        projectionRevoked = false
        framesProcessed = 0
        frameWindowStart = SystemClock.elapsedRealtime()
        framesInWindow = 0
        dropWindowStart = SystemClock.elapsedRealtime()
        dropWindowCount = 0
        lastFrameAt = SystemClock.elapsedRealtime()
        _state.value = _state.value.copy(
            running = true,
            status = "Starting",
            backend = backendResult.getOrThrow().name,
            error = null
        )
        log.log(SecurityEventType.ENGINE_STARTED, "INFO", "model" to modelId)
        startWorker()
        startAimLoop()
        startRecoilLoop()
        startBatteryLoop()
        startWatchdog()
        return StartOutcome.Started
    }

    fun stop() {
        if (!running && projection == null) return
        running = false
        aimJob?.cancel()
        recoilJob?.cancel()
        batteryJob?.cancel()
        watchdogJob?.cancel()
        recordJob?.cancel()
        aimJob = null
        recoilJob = null
        batteryJob = null
        watchdogJob = null
        recordJob = null
        _record.value = RecordState()
        worker?.interrupt()
        worker = null
        queue.clear()
        detachCapture()
        detector.close()
        tracker.reset()
        CompanionAccessibilityService.instance?.release()
        log.log(SecurityEventType.CAPTURE_STOPPED, "INFO", "reason" to "stop")
        _state.value = EngineState(
            status = "Stopped",
            battery = _state.value.battery,
            thermal = _state.value.thermal,
            thermalSeverity = _state.value.thermalSeverity,
            error = _state.value.error,
            armed = cfg.masterEnabled
        )
    }

    /** Stops because something broke, keeping the real cause on screen instead of a silent 0.0. */
    fun stopWithCause(cause: String, level: String = "ERROR") {
        log.log(SecurityEventType.CAPTURE_STALL, level, "cause" to cause)
        _state.value = _state.value.copy(status = "Stopped: $cause", error = cause)
        stop()
        _state.value = _state.value.copy(status = "Stopped: $cause", error = cause)
    }

    fun notifyOverlayObscured(reason: String) {
        log.log(SecurityEventType.OVERLAY_OBSCURED, "INFO", "reason" to reason)
    }

    // ---------------------------------------------------------------- capture

    fun attachCapture(mediaProjection: MediaProjection) {
        detachCapture()
        projection = mediaProjection
        projectionRevoked = false

        val metrics = DisplayMetrics()
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
        @Suppress("DEPRECATION")
        runCatching { display?.getRealMetrics(metrics) }
        screenW = if (metrics.widthPixels > 0) metrics.widthPixels
        else context.resources.displayMetrics.widthPixels.coerceAtLeast(320)
        screenH = if (metrics.heightPixels > 0) metrics.heightPixels
        else context.resources.displayMetrics.heightPixels.coerceAtLeast(320)

        val downscale = if (maxOf(screenW, screenH) > 1500) 0.45f else 0.7f
        captureW = (screenW * downscale).toInt().coerceAtLeast(240)
        captureH = (screenH * downscale).toInt().coerceAtLeast(240)
        scaleX = screenW.toFloat() / captureW
        scaleY = screenH.toFloat() / captureH
        val density = metrics.densityDpi

        val thread = HandlerThread("capture-loop").also { it.start() }
        captureThread = thread
        val handler = Handler(thread.looper)

        val reader = ImageReader.newInstance(captureW, captureH, PixelFormat.RGBA_8888, 3)
        imageReader = reader
        reader.setOnImageAvailableListener({ r -> onImageAvailable(r) }, handler)

        virtualDisplay = runCatching {
            mediaProjection.createVirtualDisplay(
                "companion-capture",
                captureW,
                captureH,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.surface,
                null,
                handler
            )
        }.getOrNull()

        val stored = HudCloak.load(cfg.hudMapsJson)
        val resolutionChanged = cfg.lastScreenWidth != screenW || cfg.lastScreenHeight != screenH
        hudMap = if (resolutionChanged) HudCloak.default(screenW, screenH)
        else HudCloak.forScreen(stored, screenW, screenH)
        val map = hudMap
        if (map != null) {
            scope.launch {
                settings.update {
                    it.copy(
                        hudMapsJson = HudCloak.encode(HudCloak.withMap(HudCloak.load(it.hudMapsJson), map)),
                        lastScreenWidth = screenW,
                        lastScreenHeight = screenH
                    )
                }
            }
        }
        lastFrameAt = SystemClock.elapsedRealtime()
        _state.value = _state.value.copy(
            captureActive = true,
            status = "Capturing",
            captureW = captureW,
            captureH = captureH,
            screenW = screenW,
            screenH = screenH,
            hudRegions = map?.regions.orEmpty(),
            error = null
        )
        log.log(
            SecurityEventType.CAPTURE_STARTED,
            "INFO",
            "captureW" to captureW.toString(),
            "captureH" to captureH.toString(),
            "screenW" to screenW.toString(),
            "screenH" to screenH.toString()
        )
    }

    /**
     * Rebuilds the virtual display after a rotation so captured pixels and drawn pixels stay
     * one-to-one in meaning. Landscape and portrait both stay correct.
     */
    fun onScreenSizeChanged() {
        val current = projection ?: return
        if (!running) return
        attachCapture(current)
    }

    fun detachCapture() {
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        runCatching { projection?.stop() }
        projection = null
        captureThread?.quitSafely()
        captureThread = null
        _state.value = _state.value.copy(captureActive = false, captureW = 0, captureH = 0, tracks = emptyList())
    }

    fun onProjectionRevoked() {
        projectionRevoked = true
        log.log(SecurityEventType.PERMISSION_REVOKED, "WARN", "permission" to "media projection")
        val message = "Screen capture permission was revoked by Android"
        _state.value = _state.value.copy(status = "Capture revoked", error = message)
        running = false
        aimJob?.cancel()
        recoilJob?.cancel()
        batteryJob?.cancel()
        watchdogJob?.cancel()
        recordJob?.cancel()
        _record.value = RecordState()
        worker?.interrupt()
        worker = null
        queue.clear()
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        projection = null
        captureThread?.quitSafely()
        captureThread = null
        detector.close()
        log.log(SecurityEventType.CAPTURE_STOPPED, "WARN", "reason" to "revoked")
        _state.value = _state.value.copy(
            running = false,
            captureActive = false,
            captureW = 0,
            captureH = 0,
            tracks = emptyList(),
            status = "Capture revoked",
            error = message
        )
    }

    private fun onImageAvailable(reader: ImageReader) {
        val image = try {
            reader.acquireLatestImage()
        } catch (t: Throwable) {
            log.log(SecurityEventType.SURFACE_LOST, "ERROR", "cause" to (t.message ?: "acquire failed"))
            null
        } ?: return
        try {
            val plane = image.planes[0]
            val rowStride = plane.rowStride
            val pixelStride = plane.pixelStride
            val padded = rowStride / pixelStride
            val buffer = plane.buffer
            val raw = Bitmap.createBitmap(padded, image.height, Bitmap.Config.ARGB_8888)
            buffer.rewind()
            raw.copyPixelsFromBuffer(buffer)
            val frame = if (padded != image.width) {
                val cropped = Bitmap.createBitmap(raw, 0, 0, image.width, image.height)
                raw.recycle()
                cropped
            } else raw
            lastFrameAt = SystemClock.elapsedRealtime()
            queue.offer(
                CapturedFrame(
                    bitmap = frame,
                    timestampMs = SystemClock.elapsedRealtime(),
                    screenWidth = captureW,
                    screenHeight = captureH,
                    captureWidth = image.width,
                    captureHeight = image.height
                )
            )
        } catch (t: Throwable) {
            _state.value = _state.value.copy(error = "Frame grab failed: ${t.message}")
        } finally {
            runCatching { image.close() }
        }
    }

    // ---------------------------------------------------------------- worker

    private fun startWorker() {
        val thread = Thread {
            while (running) {
                val frame = queue.take(80) ?: continue
                val started = SystemClock.elapsedRealtime()
                try {
                    processFrame(frame)
                } catch (t: Throwable) {
                    _state.value = _state.value.copy(error = t.message ?: "Inference error")
                } finally {
                    if (!frame.bitmap.isRecycled) frame.bitmap.recycle()
                }
                val budget = (1000L / cfg.targetFps.coerceIn(15, 120))
                val spent = SystemClock.elapsedRealtime() - started
                if (spent < budget) runCatching { Thread.sleep(budget - spent) }
            }
        }
        thread.name = "inference-worker"
        thread.priority = Thread.NORM_PRIORITY - 1
        worker = thread
        thread.start()
    }

    private fun processFrame(frame: CapturedFrame) {
        val config = cfg
        val bitmap = frame.bitmap
        val started = SystemClock.elapsedRealtime()

        if (_record.value.active) sampleRecoil(bitmap)

        val stats = SceneAnalyzer.analyze(bitmap)
        val sceneMs = (SystemClock.elapsedRealtime() - started).toFloat()
        val scene = SceneAnalyzer.classify(stats)
        val decided = SceneAnalyzer.decide(stats)
        if (decided != profileCandidate) {
            profileCandidate = decided
            profileHold = 0
        } else if (decided != activeProfile) {
            profileHold++
            if (profileHold >= HYSTERESIS_FRAMES) {
                activeProfile = decided
                profileHold = 0
            }
        } else {
            profileHold = 0
        }

        val inferStart = SystemClock.elapsedRealtime()
        val thresholds = floatArrayOf(config.confPlayer, config.confBot, config.confBeast, config.confSnow)
        val standard = if (config.tiling) {
            detector.detectTiled(bitmap, activeProfile, thresholds, config.nmsIou)
        } else {
            detector.detect(bitmap, null, activeProfile, thresholds, config.nmsIou)
        }

        var detections = standard
        if (config.upscalePass) {
            val inset = Rect(
                (bitmap.width * 0.25f).toInt(),
                (bitmap.height * 0.22f).toInt(),
                (bitmap.width * 0.75f).toInt(),
                (bitmap.height * 0.78f).toInt()
            )
            val zoomed = detector.detect(bitmap, inset, activeProfile, thresholds, config.nmsIou, maxBoxes = 12)
            detections = mergeDetections(standard, zoomed)
        }
        val inferTotalMs = (SystemClock.elapsedRealtime() - inferStart).toFloat()
        val preMs = detector.lastPreMs
        val inferMs = detector.lastInferMs

        val map = hudMap
        if (config.hudCloakEnabled && map != null && bitmap.width > 0 && bitmap.height > 0) {
            detections = detections.filter { det ->
                !HudCloak.isInside(map, det.cx / bitmap.width, det.cy / bitmap.height)
            }
        }

        val tracked = tracker.update(
            detections,
            bitmap.width.toFloat(),
            bitmap.height.toFloat(),
            config.botHeightCutoff
        )
        val selfId = tracker.selfTrackId()

        val bestTarget = tracked
            .filter { !it.isSelf && it.det.cls != DetClass.BEAST && it.det.cls != DetClass.SNOW_PARTICLE }
            .maxByOrNull { it.det.confidence }

        var health: HealthReading? = null
        var healthId = -1
        if (bestTarget != null && config.healthEnabled) {
            health = HealthReader.read(bitmap, bestTarget.det)
            healthId = bestTarget.id
        }

        val elapsed = (SystemClock.elapsedRealtime() - started).toFloat()
        val postMs = (elapsed - sceneMs - inferTotalMs).coerceAtLeast(0f)
        framesInWindow++
        framesProcessed++
        val now = SystemClock.elapsedRealtime()
        val measured = if (now - frameWindowStart >= 1000) {
            val value = framesInWindow * 1000f / (now - frameWindowStart)
            framesInWindow = 0
            frameWindowStart = now
            value
        } else {
            _state.value.fps
        }

        val dropped = queue.dropped
        dropWindowCount += (dropped - lastDropCount).coerceAtLeast(0)
        lastDropCount = dropped
        if (now - dropWindowStart >= 1000) {
            dropWindowStart = now
            dropWindowCount = 0
        }

        val visible = tracked.filter { track ->
            if (config.onlyEnemies) track.det.cls != DetClass.BOT
            else if (!config.showBots) track.det.cls != DetClass.BOT
            else true
        }
        val players = visible.count {
            !it.isSelf && (it.det.cls == DetClass.PLAYER || it.det.cls == DetClass.BOT)
        }
        val seen = visible.filter { !it.isSelf }
        val averageConfidence = if (seen.isEmpty()) 0f else seen.map { it.det.confidence }.average().toFloat()
        val topConfidence = seen.maxOfOrNull { it.det.confidence } ?: 0f
        val target = selectAimTarget(tracked, bitmap.width.toFloat(), bitmap.height.toFloat(), selfId)

        _state.value = _state.value.copy(
            tracks = visible,
            playerCount = players,
            avgConfidence = if (averageConfidence.isNaN()) 0f else averageConfidence,
            topConfidence = topConfidence,
            dropped = dropped,
            dropsPerSecond = dropWindowCount,
            aimTarget = target,
            health = health,
            healthTrackId = healthId,
            stageSceneMs = sceneMs,
            stagePreMs = preMs,
            stageInferMs = inferMs,
            stagePostMs = postMs,
            profile = activeProfile,
            scene = scene,
            fps = measured,
            latencyMs = elapsed,
            framesProcessed = framesProcessed,
            status = if (running) "Scanning" else "Stopped"
        )
    }

    private fun mergeDetections(first: List<Detection>, second: List<Detection>): List<Detection> {
        val all = (first + second).sortedByDescending { it.confidence }
        val kept = ArrayList<Detection>(all.size)
        for (det in all) {
            val duplicate = kept.any { other -> other.cls == det.cls && iou(other, det) > 0.5f }
            if (!duplicate) kept.add(det)
        }
        return kept
    }

    private fun iou(a: Detection, b: Detection): Float {
        val ix = maxOf(0f, minOf(a.right, b.right) - maxOf(a.left, b.left))
        val iy = maxOf(0f, minOf(a.bottom, b.bottom) - maxOf(a.top, b.top))
        val intersection = ix * iy
        val union = a.area + b.area - intersection
        return if (union <= 0f) 0f else intersection / union
    }

    // ---------------------------------------------------------------- aim

    private fun selectAimTarget(tracks: List<Track>, width: Float, height: Float, selfId: Int?): AimTarget? {
        if (!running) return null
        val config = cfg
        if (config.aimMode == AimMode.OFF || !config.masterEnabled) return null
        val cx = width * config.crosshairX
        val cy = height * config.crosshairY
        val radiusCapture = (config.aimRadiusPx / scaleX.coerceAtLeast(0.01f))
        var best: Track? = null
        var bestScore = -1f
        for (track in tracks) {
            if (track.isSelf || track.id == selfId) continue
            if (track.det.cls == DetClass.BEAST || track.det.cls == DetClass.SNOW_PARTICLE) continue
            val distance = hypot(track.det.headX - cx, track.det.headY - cy)
            if (distance > radiusCapture) continue
            val score = track.det.confidence * 2f +
                (track.ageFrames.coerceAtMost(30) / 30f) -
                (distance / radiusCapture.coerceAtLeast(1f))
            if (score > bestScore) {
                bestScore = score
                best = track
            }
        }
        val chosen = best ?: return null
        val headX = if (config.aimMode == AimMode.HEADLOCK) chosen.det.headX else chosen.det.cx
        val headY = if (config.aimMode == AimMode.HEADLOCK) chosen.det.headY
        else chosen.det.top + chosen.det.height * 0.35f
        return AimTarget(headX, headY, chosen.id)
    }

    private fun startAimLoop() {
        aimJob?.cancel()
        aimJob = scope.launch(Dispatchers.Default) {
            while (running) {
                delay(AIM_TICK_MS)
                val config = cfg
                val target = _state.value.aimTarget
                val service = CompanionAccessibilityService.instance
                if (config.aimMode == AimMode.OFF || !config.masterEnabled || target == null || service == null) {
                    aimAcquiredAt = 0L
                    aimTargetId = -1
                    overshootUsed = false
                    continue
                }
                if (!service.isGameForeground()) {
                    aimAcquiredAt = 0L
                    aimTargetId = -1
                    continue
                }
                if (target.trackId != aimTargetId) {
                    aimTargetId = target.trackId
                    aimAcquiredAt = SystemClock.elapsedRealtime()
                    overshootUsed = false
                    continue
                }
                if (aimAcquiredAt == 0L) aimAcquiredAt = SystemClock.elapsedRealtime()
                val low = config.assistDelayMinMs
                val high = config.assistDelayMaxMs.coerceAtLeast(low + 1)
                val wait = low + Random.nextInt(high - low)
                if (SystemClock.elapsedRealtime() - aimAcquiredAt < wait) continue

                val stateValue = _state.value
                if (stateValue.screenW == 0 || stateValue.screenH == 0) continue
                val crossX = stateValue.screenW * config.crosshairX
                val crossY = stateValue.screenH * config.crosshairY
                val headScreenX = target.x * scaleX
                val headScreenY = target.y * scaleY
                var dx = (headScreenX - crossX) * config.aimSensitivity
                var dy = (headScreenY - crossY) * config.aimSensitivity
                val distance = hypot(dx, dy)
                if (distance < 1.2f) continue
                if (distance < 6f && !overshootUsed) {
                    overshootUsed = true
                    dx *= 1.30f
                    dy *= 1.30f
                }
                val gain = if (distance < 30f) 1f else config.aimSmoothing.coerceIn(0.15f, 1f)
                val jitterX = if (config.jitterEnabled) Random.nextFloat() * 1.4f - 0.7f else 0f
                val jitterY = if (config.jitterEnabled) Random.nextFloat() * 1.4f - 0.7f else 0f
                val outX = (dx * gain).coerceIn(-160f, 160f) + jitterX
                val outY = (dy * gain).coerceIn(-160f, 160f) + jitterY
                lastAimDragX = outX
                lastAimDragY = outY
                service.dragBy(crossX, crossY, outX, outY, AIM_TICK_MS)
                _state.value = _state.value.copy(aimEngaged = true)
            }
        }
    }

    private fun startRecoilLoop() {
        recoilJob?.cancel()
        recoilJob = scope.launch(Dispatchers.Default) {
            while (running) {
                delay(RECOIL_TICK_MS)
                val config = cfg
                val service = CompanionAccessibilityService.instance
                if (!config.recoilEnabled || !config.masterEnabled || service == null) continue
                if (_record.value.active) continue
                if (!service.isGameForeground()) continue
                if (_state.value.tracks.isEmpty()) continue
                val profile = sprays.profileFor(config.activeWeapon)
                if (profile.samples.isEmpty()) continue
                sprayIndex = (sprayIndex + 1) % profile.samples.size
                val sample = profile.samples[sprayIndex]
                val rescale = 0.9f + Random.nextFloat() * 0.2f
                val pull = (sample.dy * 0.35f * config.recoilSensitivity * config.recoilPull * rescale)
                    .coerceIn(0.5f, 26f)
                val wobble = if (config.jitterEnabled) Random.nextFloat() * 1.2f - 0.6f else 0f
                val stateValue = _state.value
                if (stateValue.screenW == 0 || stateValue.screenH == 0) continue
                val crossX = stateValue.screenW * config.crosshairX
                val crossY = stateValue.screenH * config.crosshairY
                lastAimDragY = pull
                service.dragBy(crossX, crossY, wobble, pull, RECOIL_TICK_MS)
            }
        }
    }

    private fun startBatteryLoop() {
        batteryJob?.cancel()
        batteryJob = scope.launch(Dispatchers.Default) {
            while (running) {
                val level = readBattery()
                if (level >= 0) _state.value = _state.value.copy(battery = level)
                if (level in 1..cfg.batteryStopPercent) {
                    _state.value = _state.value.copy(status = "Battery low — consider stopping")
                }
                delay(10_000)
            }
        }
    }

    private fun startWatchdog() {
        watchdogJob?.cancel()
        watchdogJob = scope.launch(Dispatchers.Default) {
            while (running) {
                delay(1000)
                if (!running) break
                if (!_state.value.captureActive) continue
                val idle = SystemClock.elapsedRealtime() - lastFrameAt
                if (idle < 2500) continue
                val cause = when {
                    projectionRevoked -> "capture revoked by Android"
                    projection == null -> "capture revoked"
                    virtualDisplay == null -> "surface lost"
                    imageReader == null -> "surface lost"
                    else -> "decoder stalled — no frames arriving"
                }
                stopWithCause(cause)
                break
            }
        }
    }

    // ---------------------------------------------------------------- recoil recorder

    fun startRecording(weapon: String, take: Int) {
        if (!running || !_state.value.captureActive || _record.value.active) return
        recordSamples.clear()
        gridBuffer = null
        _record.value = RecordState(active = true, weapon = weapon, take = take, remainingMs = RECORD_MS)
        recordJob?.cancel()
        recordJob = scope.launch(Dispatchers.Default) {
            val started = SystemClock.elapsedRealtime()
            while (SystemClock.elapsedRealtime() - started < RECORD_MS) {
                delay(40)
                val left = (RECORD_MS - (SystemClock.elapsedRealtime() - started)).coerceAtLeast(0)
                _record.value = _record.value.copy(remainingMs = left)
            }
            finishRecording()
        }
    }

    fun finishRecording(): List<SpraySample> {
        recordJob?.cancel()
        recordJob = null
        val raw = recordSamples.toList()
        val span = (raw.size - 1).coerceAtLeast(1).toFloat()
        val samples = raw.mapIndexed { index, dy -> SpraySample(t = index / span, dy = dy) }
        _record.value = _record.value.copy(active = false, finished = true, remainingMs = 0, samples = raw)
        gridBuffer = null
        return samples
    }

    /**
     * Measures how far the picture slid vertically between two frames. A shot kicks the camera
     * up, so the world moves down; the shift is a real measurement of that weapon's climb.
     */
    private fun sampleRecoil(bitmap: Bitmap) {
        val cols = 20
        val rows = 40
        val stepX = bitmap.width / cols
        val stepY = bitmap.height / rows
        if (stepX < 2 || stepY < 2) return
        val grid = IntArray(cols * rows)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val px = (col * stepX + stepX / 2).coerceIn(0, bitmap.width - 1)
                val py = (row * stepY + stepY / 2).coerceIn(0, bitmap.height - 1)
                val c = bitmap.getPixel(px, py)
                grid[row * cols + col] = (Color.red(c) + Color.green(c) + Color.blue(c)) / 3
            }
        }
        val previous = gridBuffer
        gridBuffer = grid
        if (previous == null) return
        var bestShift = 0
        var bestScore = Float.MAX_VALUE
        for (shift in -12..12) {
            var sad = 0L
            var count = 0
            for (row in 4 until rows - 4) {
                val sourceRow = row - shift
                if (sourceRow < 0 || sourceRow >= rows) continue
                for (col in 0 until cols) {
                    sad += abs(previous[sourceRow * cols + col] - grid[row * cols + col])
                    count++
                }
            }
            if (count == 0) continue
            val score = sad.toFloat() / count
            if (score < bestScore) {
                bestScore = score
                bestShift = shift
            }
        }
        recordSamples.add(bestShift.toFloat())
        _record.value = _record.value.copy(samples = recordSamples.toList())
    }

    private fun readBattery(): Int = runCatching {
        val manager = context.getSystemService(BatteryManager::class.java) ?: return@runCatching -1
        manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }.getOrDefault(-1)

    private fun thermalLabel(status: Int): String = when (status) {
        PowerManager.THERMAL_STATUS_NONE -> "Nominal"
        PowerManager.THERMAL_STATUS_LIGHT -> "Light"
        PowerManager.THERMAL_STATUS_MODERATE -> "Moderate"
        PowerManager.THERMAL_STATUS_SEVERE -> "Severe"
        PowerManager.THERMAL_STATUS_CRITICAL -> "Critical"
        else -> "Emergency"
    }

    fun previewSprayCurve(weapon: String): FloatArray =
        sprays.profileFor(weapon).samples.map { it.dy }.toFloatArray()

    fun currentSettings(): AppSettings = cfg

    companion object {
        private const val HYSTERESIS_FRAMES = 8
        private const val AIM_TICK_MS = 42L
        private const val RECOIL_TICK_MS = 40L
        private const val RECORD_MS = 2400L
    }
}
