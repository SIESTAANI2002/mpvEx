package app.marlboroadvance.mpvex.ui.player

import android.content.Context
import android.os.Environment
import android.util.AttributeSet
import android.util.Log

import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.SurfaceHolder
import app.marlboroadvance.mpvex.preferences.AdvancedPreferences
import app.marlboroadvance.mpvex.preferences.AudioPreferences
import app.marlboroadvance.mpvex.preferences.DecoderPreferences
import app.marlboroadvance.mpvex.preferences.PlayerPreferences
import app.marlboroadvance.mpvex.preferences.SubtitlesPreferences
import app.marlboroadvance.mpvex.domain.hdr.HdrToysManager
import app.marlboroadvance.mpvex.domain.hdr.HdrToysProfile
import app.marlboroadvance.mpvex.ui.player.PlayerActivity.Companion.TAG
import app.marlboroadvance.mpvex.ui.player.controls.components.panels.toColorHexString
import `is`.xyz.mpv.BaseMPVView
import `is`.xyz.mpv.MPVLib
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.reflect.KProperty

class MPVView(
  context: Context,
  attributes: AttributeSet,
) : BaseMPVView(context, attributes),
  KoinComponent {
  private val audioPreferences: AudioPreferences by inject()
  private val playerPreferences: PlayerPreferences by inject()
  private val decoderPreferences: DecoderPreferences by inject()
  private val advancedPreferences: AdvancedPreferences by inject()
  private val subtitlesPreferences: SubtitlesPreferences by inject()
  private val hdrToysManager: HdrToysManager by inject()
  private var appliedShaderChain: String? = null
  private var hardwarePlusHdrShaderPaths: List<String> = emptyList()
  private var sdrBoostShaderPaths: List<String> = emptyList()
  private var isLinearHdrPipelineActive: Boolean = false
  var isVulkanBackendActive: Boolean = false
    private set
  private var isSurfaceAttached: Boolean = false
  private var lastSurfaceWidth: Int = 0
  private var lastSurfaceHeight: Int = 0
  private var pausedRedrawRunnable: Runnable? = null
  private var restoreBrightnessRunnable: Runnable? = null

  var isExiting = false
  var forceOpenGlOverride = false
  var onSurfaceReadyForPlayback: ((Int, Int) -> Unit)? = null
  var decoderOverride: Decoder? = null
  var requestedDecoder: Decoder = Decoder.Auto
    private set
  var activeDecoder: Decoder = Decoder.HWPlus
    private set

  fun isSurfaceReadyForPlayback(): Boolean =
    isSurfaceAttached && !isExiting && holder.surface.isValid && lastSurfaceWidth > 0 && lastSurfaceHeight > 0

  fun updateDecoderState(requested: Decoder, active: Decoder) {
    requestedDecoder = requested
    activeDecoder = active
  }

  override fun surfaceCreated(holder: SurfaceHolder) {
    isSurfaceAttached = true
    val w = width
    val h = height
    if (w > 0 && h > 0 && !isExiting) {
      lastSurfaceWidth = w
      lastSurfaceHeight = h
      // Push dimensions before super.surfaceCreated re-enables vo so Vulkan/libplacebo
      // never attempts swapchain creation with an unknown surface size.
      runCatching { MPVLib.setPropertyString("android-surface-size", "${w}x${h}") }
    }
    super.surfaceCreated(holder)
    if (w > 0 && h > 0 && !isExiting) {
      runCatching { MPVLib.setPropertyString("android-surface-size", "${w}x${h}") }
      onSurfaceReadyForPlayback?.invoke(w, h)
    }
  }

  override fun surfaceChanged(
    holder: SurfaceHolder,
    format: Int,
    width: Int,
    height: Int,
  ) {
    super.surfaceChanged(holder, format, width, height)
    if (width <= 0 || height <= 0) return
    val sizeChanged = width != lastSurfaceWidth || height != lastSurfaceHeight
    lastSurfaceWidth = width
    lastSurfaceHeight = height
    if (!isSurfaceAttached || isExiting) return
    runCatching { MPVLib.setPropertyString("android-surface-size", "${width}x${height}") }
    onSurfaceReadyForPlayback?.invoke(width, height)
    if (!sizeChanged) return
    schedulePausedSurfaceSync(width, height)
  }

  fun requestPausedSurfaceSync() {
    if (!isSurfaceAttached || isExiting) return
    val w = width.takeIf { it > 0 } ?: lastSurfaceWidth
    val h = height.takeIf { it > 0 } ?: lastSurfaceHeight
    if (w > 0 && h > 0) {
      schedulePausedSurfaceSync(w, h)
    }
  }

  private fun cancelPendingSurfaceRedraw() {
    pausedRedrawRunnable?.let { removeCallbacks(it) }
    pausedRedrawRunnable = null
    restoreBrightnessRunnable?.let { removeCallbacks(it) }
    restoreBrightnessRunnable = null
  }

  private fun schedulePausedSurfaceSync(fallbackWidth: Int, fallbackHeight: Int) {
    cancelPendingSurfaceRedraw()
    val redraw =
      Runnable {
        pausedRedrawRunnable = null
        if (!isSurfaceAttached || isExiting || !holder.surface.isValid) return@Runnable
        val targetWidth = width.takeIf { it > 0 } ?: fallbackWidth
        val targetHeight = height.takeIf { it > 0 } ?: fallbackHeight
        runCatching {
          MPVLib.setPropertyString("android-surface-size", "${targetWidth}x${targetHeight}")
          if (MPVLib.getPropertyBoolean("pause") == true) {
            val baseBrightness = MPVLib.getPropertyDouble("brightness") ?: 0.0
            val nudgedBrightness = if (baseBrightness >= 99.9) baseBrightness - 0.01 else baseBrightness + 0.01
            MPVLib.setPropertyDouble("brightness", nudgedBrightness)
            val restore =
              Runnable {
                restoreBrightnessRunnable = null
                if (!isSurfaceAttached || isExiting) return@Runnable
                runCatching {
                  MPVLib.setPropertyDouble("brightness", baseBrightness)
                }
              }
            restoreBrightnessRunnable = restore
            postOnAnimation(restore)
          }
        }
      }
    pausedRedrawRunnable = redraw
    postOnAnimation(redraw)
  }

  override fun surfaceDestroyed(holder: SurfaceHolder) {
    isSurfaceAttached = false
    cancelPendingSurfaceRedraw()
    super.surfaceDestroyed(holder)
  }

  /**
   * Stop SurfaceView callbacks before asking mpv to quit. Leaving the callback
   * attached lets the old Activity call detachSurface after a new MPV instance
   * has started, which can access already-destroyed GPU mutexes.
   */
  fun detachSurfaceForDecoderRestart() {
    isSurfaceAttached = false
    onSurfaceReadyForPlayback = null
    cancelPendingSurfaceRedraw()
    holder.removeCallback(this)
    runCatching {
      MPVLib.setPropertyString("vo", "null")
      MPVLib.setPropertyString("force-window", "no")
      MPVLib.detachSurface()
    }.onFailure { error ->
      Log.w(TAG, "Failed to detach playback surface before decoder restart", error)
    }
  }

  fun getVideoOutAspect(): Double? {
    // Try to get aspect from video-params/aspect first
    val rawAspect = MPVLib.getPropertyDouble("video-params/aspect")
    val rotate = MPVLib.getPropertyInt("video-params/rotate") ?: 0

    // If aspect is not available or 0, calculate from width and height
    val finalAspect = if (rawAspect == null || rawAspect < 0.001) {
      val width = runCatching {
        MPVLib.getPropertyInt("width") ?: MPVLib.getPropertyInt("video-params/w") ?: 0
      }.getOrDefault(0)

      val height = runCatching {
        MPVLib.getPropertyInt("height") ?: MPVLib.getPropertyInt("video-params/h") ?: 0
      }.getOrDefault(0)

      if (width > 0 && height > 0) {
        width.toDouble() / height.toDouble()
      } else {
        null
      }
    } else {
      rawAspect
    }

    return finalAspect?.let { aspect ->
      if (aspect <= 0.001) {
        return null
      }
      val isRotated = (rotate % 180 == 90)
      val correctedAspect = if (isRotated) 1.0 / aspect else aspect
      correctedAspect
    }
  }

  class TrackDelegate(
    private val name: String,
  ) {
    operator fun getValue(
      thisRef: Any?,
      property: KProperty<*>,
    ): Int {
      val v = MPVLib.getPropertyString(name)
      // we can get null here for "no" or other invalid value
      return v?.toIntOrNull() ?: -1
    }

    operator fun setValue(
      thisRef: Any?,
      property: KProperty<*>,
      value: Int,
    ) {
      if (value == -1) MPVLib.setPropertyString(name, "no") else MPVLib.setPropertyInt(name, value)
    }
  }

  var sid: Int by TrackDelegate("sid")
  var secondarySid: Int by TrackDelegate("secondary-sid")
  var aid: Int by TrackDelegate("aid")

  override fun initOptions() {
    isExiting = false
    appliedShaderChain = null
    hardwarePlusHdrShaderPaths = emptyList()
    sdrBoostShaderPaths = emptyList()
    val profile = decoderPreferences.profile.get()
    MPVLib.setOptionString("profile", profile)
    val priority = decoderPreferences.decoderPriority.get()
    val vulkanSupported = VulkanCapabilities.isDeviceSupported(context)
    val vulkanEnabled = !forceOpenGlOverride && decoderPreferences.useVulkan.get()
    val vulkanRequested = vulkanSupported && vulkanEnabled
    requestedDecoder = decoderOverride ?: Decoder.Auto
    activeDecoder = resolveEffectiveDecoder(requestedDecoder, priority, vulkanActive = vulkanRequested)
    val hardwarePlusMode = activeDecoder == Decoder.HWPlus
    val backend =
      selectRendererBackend(
        gpuNextEnabled = decoderPreferences.gpuNext.get(),
        vulkanEnabled = vulkanEnabled,
        vulkanSupported = vulkanSupported,
        hardwarePlusMode = hardwarePlusMode,
        forceOpenGl = forceOpenGlOverride,
      )
    isVulkanBackendActive = backend.gpuApi == "vulkan"
    isLinearHdrPipelineActive =
      !hardwarePlusMode && backend.videoOutput == "gpu-next" && isVulkanBackendActive
    setVo(backend.videoOutput)
    MPVLib.setOptionString("gpu-api", backend.gpuApi)
    MPVLib.setOptionString("gpu-context", backend.gpuContext)
    if (isVulkanBackendActive) {
      safeVulkanCompatOptions().forEach { (option, value) ->
        MPVLib.setOptionString(option, value)
      }
    }

    if (hardwarePlusMode) {
      applyHardwarePlusHdrOutputOptions(VideoHdrType.UNKNOWN, runtime = false)
    } else {
      applyLinearHdrOutputOptions(
        pipelineReady = isLinearHdrPipelineActive,
        // The source is still unknown here. Enabling inverse tone mapping before
        // detecting SDR can make the first HDR frames appear washed out.
        boostSdrToHdr = false,
      )
      if (isVulkanBackendActive) {
        // Defer HDR swapchain colorspace hints on Vulkan 1.1 drivers until actual HDR metadata loads.
        MPVLib.setOptionString("target-colorspace-hint", "auto")
      }
    }

    // Pass real fallback lists (e.g. HW+ -> HW -> SW) when auto-fallback is enabled
    // so streams rejected by MediaCodec decode smoothly in SW.
    val autoFallback = decoderPreferences.autoFallbackToSw.get()
    MPVLib.setOptionString(
      "hwdec",
      initialHwdecValue(
        selectedDecoder = decoderOverride,
        decoderPriority = priority,
        vulkanActive = isVulkanBackendActive && !hardwarePlusMode,
        autoFallbackToSw = autoFallback,
      ),
    )
    MPVLib.setOptionString("hwdec-codecs", "all")

    // Skip software format=yuv420p conversion on Vulkan (prevents swapchain black screens)
    // and on SW (avoids extra per-frame CPU pixel copies that cause stutter).
    val applyYuv420p =
      shouldApplyYuv420pFilter(
        useYuv420pPref = decoderPreferences.useYUV420P.get(),
        activeDecoder = activeDecoder,
        vulkanActive = isVulkanBackendActive,
      )
    if (applyYuv420p) {
      MPVLib.setOptionString("vf", "format=yuv420p")
    }

    // Smooth playback defaults: explicit multi-core SW threads, direct rendering when safe,
    // clean A/V sync, smart framedrop on SW, and generous mobile cache for high-bitrate streams.
    val swThreads = optimalSwDecoderThreads(Runtime.getRuntime().availableProcessors())
    MPVLib.setOptionString("video-sync", "audio")
    MPVLib.setOptionString("framedrop", smoothFramedropMode(activeDecoder))
    MPVLib.setOptionString("interpolation", "no")
    MPVLib.setOptionString("vd-lavc-dr", if (applyYuv420p || isVulkanBackendActive) "no" else "yes")
    MPVLib.setOptionString("vd-lavc-threads", swThreads.toString())
    MPVLib.setOptionString("vd-lavc-skiploopfilter", swSkipLoopFilterMode(activeDecoder))
    MPVLib.setOptionString("vd-lavc-film-grain", "auto")
    MPVLib.setOptionString("cache", "yes")
    MPVLib.setOptionString("demuxer-readahead-secs", "15")
    MPVLib.setOptionString("cache-secs", "15")

    // Cap demuxer cache for mobile to prevent memory issues
    val cacheMegs = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) 96 else 32
    MPVLib.setOptionString("demuxer-max-bytes", "${cacheMegs * 1024 * 1024}")
    MPVLib.setOptionString("demuxer-max-back-bytes", "${(cacheMegs / 2) * 1024 * 1024}")

    val logLevel = if (advancedPreferences.verboseLogging.get()) "v" else "warn"
    MPVLib.setOptionString("msg-level", "all=$logLevel")

    MPVLib.setPropertyBoolean("keep-open", true)
    MPVLib.setPropertyBoolean("input-default-bindings", true)

    MPVLib.setOptionString("tls-verify", "yes")
    MPVLib.setOptionString("tls-ca-file", "${context.filesDir.path}/cacert.pem")

    val screenshotDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
    screenshotDir.mkdirs()
    MPVLib.setOptionString("screenshot-directory", screenshotDir.path)

    val initialEffectiveFilters =
      computeEffectiveVideoFilters(
        brightness = decoderPreferences.brightnessFilter.get(),
        saturation = decoderPreferences.saturationFilter.get(),
        contrast = decoderPreferences.contrastFilter.get(),
        gamma = decoderPreferences.gammaFilter.get(),
        hue = decoderPreferences.hueFilter.get(),
        sharpness = decoderPreferences.sharpnessFilter.get(),
        sdrHdrLookActive = decoderPreferences.boostSdrToHdr.get(),
      )
    MPVLib.setOptionString(VideoFilters.BRIGHTNESS.mpvProperty, initialEffectiveFilters.brightness.toString())
    MPVLib.setOptionString(VideoFilters.SATURATION.mpvProperty, initialEffectiveFilters.saturation.toString())
    MPVLib.setOptionString(VideoFilters.CONTRAST.mpvProperty, initialEffectiveFilters.contrast.toString())
    MPVLib.setOptionString(VideoFilters.GAMMA.mpvProperty, initialEffectiveFilters.gamma.toString())
    MPVLib.setOptionString(VideoFilters.HUE.mpvProperty, initialEffectiveFilters.hue.toString())
    MPVLib.setOptionString(VideoFilters.SHARPNESS.mpvProperty, initialEffectiveFilters.sharpness.toString())
    DebandSettings.entries.forEach {
      MPVLib.setOptionString(it.mpvProperty, it.preference(decoderPreferences).get().toString())
    }

    MPVLib.setOptionString("speed", playerPreferences.defaultSpeed.get().toString())

    // Apply the saved aspect ratio before mpv loads the first file. PlayerActivity
    // reapplies it after FILE_LOADED as well, because some containers reset video
    // properties while their tracks are initialized.
    applySavedAspectRatioOptions()

    val preciseSeek = playerPreferences.usePreciseSeeking.get()
    MPVLib.setOptionString("hr-seek", if (preciseSeek) "yes" else "no")
    MPVLib.setOptionString("hr-seek-framedrop", if (preciseSeek) "no" else "yes")

    applyShaderStack(backend, runtime = false)

    setupSubtitlesOptions()
    setupAudioOptions()
  }

  private fun applySavedAspectRatioOptions() {
    val customRatio = playerPreferences.defaultCustomAspectRatio.get()
    if (customRatio > 0.0) {
      MPVLib.setOptionString("panscan", "0")
      MPVLib.setOptionString("video-aspect-override", customRatio.toString())
      return
    }

    when (playerPreferences.defaultVideoAspect.get()) {
      VideoAspect.Fit -> {
        MPVLib.setOptionString("panscan", "0")
        MPVLib.setOptionString("video-aspect-override", "-1")
      }
      VideoAspect.Crop -> {
        MPVLib.setOptionString("video-aspect-override", "-1")
        MPVLib.setOptionString("panscan", "1")
      }
      VideoAspect.Stretch -> {
        val metrics = resources.displayMetrics
        val screenRatio = metrics.widthPixels.toDouble() / metrics.heightPixels.toDouble()
        MPVLib.setOptionString("panscan", "0")
        MPVLib.setOptionString("video-aspect-override", screenRatio.toString())
      }
    }
  }

  override fun observeProperties() {
    for ((name, format) in observedProps) MPVLib.observeProperty(name, format)
  }

  override fun postInitOptions() {
    applyEffectiveVideoFilters(sdrHdrLookActive = decoderPreferences.boostSdrToHdr.get())
    DebandSettings.entries.forEach { debandSetting ->
      MPVLib.setPropertyInt(debandSetting.mpvProperty, debandSetting.preference(decoderPreferences).get())
    }
    when (decoderPreferences.debanding.get()) {
      Debanding.None -> {
        MPVLib.setPropertyString("deband", "no")
        runCatching { MPVLib.command("vf", "remove", "@deband") }
      }
      Debanding.CPU -> {
        MPVLib.setPropertyString("deband", "no")
        runCatching { MPVLib.command("vf", "remove", "@deband") }
        MPVLib.command("vf", "add", "@deband:gradfun=radius=12")
      }
      Debanding.GPU -> {
        runCatching { MPVLib.command("vf", "remove", "@deband") }
        MPVLib.setPropertyString("deband", "yes")
      }
    }

    advancedPreferences.enabledStatisticsPage.get().let {
      if (it != 0) {
        MPVLib.command("script-binding", "stats/display-stats-toggle")
        MPVLib.command("script-binding", "stats/display-page-$it")
      }
    }
  }

  private val keyMapping: Map<Int, String> = mapOf(
    KeyEvent.KEYCODE_SPACE to "SPACE",
    KeyEvent.KEYCODE_ENTER to "ENTER",
    KeyEvent.KEYCODE_NUMPAD_ENTER to "KP_ENTER",
    KeyEvent.KEYCODE_DPAD_CENTER to "ENTER",
    KeyEvent.KEYCODE_DPAD_UP to "UP",
    KeyEvent.KEYCODE_DPAD_DOWN to "DOWN",
    KeyEvent.KEYCODE_DPAD_LEFT to "LEFT",
    KeyEvent.KEYCODE_DPAD_RIGHT to "RIGHT",
    KeyEvent.KEYCODE_ESCAPE to "ESC",
    KeyEvent.KEYCODE_DEL to "BS",
    KeyEvent.KEYCODE_FORWARD_DEL to "DEL",
    KeyEvent.KEYCODE_TAB to "TAB",
    KeyEvent.KEYCODE_INSERT to "INS",
    KeyEvent.KEYCODE_MOVE_HOME to "HOME",
    KeyEvent.KEYCODE_MOVE_END to "END",
    KeyEvent.KEYCODE_PAGE_UP to "PGUP",
    KeyEvent.KEYCODE_PAGE_DOWN to "PGDWN",
    KeyEvent.KEYCODE_MEDIA_PLAY to "PLAYONLY",
    KeyEvent.KEYCODE_MEDIA_PAUSE to "PAUSEONLY",
    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE to "PLAYPAUSE",
    KeyEvent.KEYCODE_MEDIA_STOP to "STOP",
    KeyEvent.KEYCODE_MEDIA_NEXT to "NEXT",
    KeyEvent.KEYCODE_MEDIA_PREVIOUS to "PREV",
    KeyEvent.KEYCODE_MEDIA_REWIND to "REWIND",
    KeyEvent.KEYCODE_MEDIA_FAST_FORWARD to "FORWARD",
    KeyEvent.KEYCODE_VOLUME_UP to "VOLUME_UP",
    KeyEvent.KEYCODE_VOLUME_DOWN to "VOLUME_DOWN",
    KeyEvent.KEYCODE_VOLUME_MUTE to "MUTE",
    KeyEvent.KEYCODE_F1 to "F1",
    KeyEvent.KEYCODE_F2 to "F2",
    KeyEvent.KEYCODE_F3 to "F3",
    KeyEvent.KEYCODE_F4 to "F4",
    KeyEvent.KEYCODE_F5 to "F5",
    KeyEvent.KEYCODE_F6 to "F6",
    KeyEvent.KEYCODE_F7 to "F7",
    KeyEvent.KEYCODE_F8 to "F8",
    KeyEvent.KEYCODE_F9 to "F9",
    KeyEvent.KEYCODE_F10 to "F10",
    KeyEvent.KEYCODE_F11 to "F11",
    KeyEvent.KEYCODE_F12 to "F12",
  )

  @Suppress("ReturnCount", "DEPRECATION")
  fun onKey(event: KeyEvent): Boolean {
    if (event.action == KeyEvent.ACTION_MULTIPLE || KeyEvent.isModifierKey(event.keyCode)) {
      return false
    }

    var mapped: String? = keyMapping[event.keyCode]
    if (mapped == null) {
      // Fallback to produced glyph
      if (!event.isPrintingKey) {
        return false
      }

      val ch = event.unicodeChar
      if (ch.and(KeyCharacterMap.COMBINING_ACCENT) != 0) {
        return false // dead key
      }
      mapped = ch.toChar().toString()
    }

    if (event.repeatCount > 0) {
      return true
    }

    val mod: MutableList<String> = mutableListOf()
    event.isShiftPressed && mod.add("shift")
    event.isCtrlPressed && mod.add("ctrl")
    event.isAltPressed && mod.add("alt")
    event.isMetaPressed && mod.add("meta")

    val action = if (event.action == KeyEvent.ACTION_DOWN) "keydown" else "keyup"
    mod.add(mapped)
    MPVLib.command(action, mod.joinToString("+"))

    return true
  }

  private val observedProps =
    mapOf(
      "pause" to MPVLib.MpvFormat.MPV_FORMAT_FLAG,
      "paused-for-cache" to MPVLib.MpvFormat.MPV_FORMAT_FLAG,
      "vo-configured" to MPVLib.MpvFormat.MPV_FORMAT_FLAG,
      "video-out-params/dw" to MPVLib.MpvFormat.MPV_FORMAT_INT64,
      "seeking" to MPVLib.MpvFormat.MPV_FORMAT_FLAG,
      "video-params/aspect" to MPVLib.MpvFormat.MPV_FORMAT_DOUBLE,
      "video-params/w" to MPVLib.MpvFormat.MPV_FORMAT_INT64,
      "video-params/h" to MPVLib.MpvFormat.MPV_FORMAT_INT64,
      "video-params/gamma" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "video-params/primaries" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "video-params/sig-peak" to MPVLib.MpvFormat.MPV_FORMAT_DOUBLE,
      "eof-reached" to MPVLib.MpvFormat.MPV_FORMAT_FLAG,
      "user-data/mpvex/show_text" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/toggle_ui" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/show_panel" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/set_button_title" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/reset_button_title" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/toggle_button" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/seek_by" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/seek_to" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/seek_by_with_text" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/seek_to_with_text" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
      "user-data/mpvex/software_keyboard" to MPVLib.MpvFormat.MPV_FORMAT_STRING,
    )

  private fun setupAudioOptions() {
    // Disable MPV's automatic audio selection
    // App will handle track selection manually via TrackSelector to respect user choices
    MPVLib.setOptionString("alang", "")
    MPVLib.setOptionString("audio-delay", (audioPreferences.defaultAudioDelay.get() / 1000.0).toString())
    MPVLib.setOptionString("audio-pitch-correction", audioPreferences.audioPitchCorrection.get().toString())
    MPVLib.setOptionString("volume-max", (audioPreferences.volumeBoostCap.get() + 100).toString())
    
    // Volume normalization using dynamic audio normalization filter
    if (audioPreferences.volumeNormalization.get()) {
      MPVLib.setOptionString("af", "dynaudnorm")
    }
  }

  // Setup
  private fun setupSubtitlesOptions() {
    // Disable MPV's automatic subtitle selection
    // App will handle track selection manually via TrackSelector to respect user choices
    MPVLib.setOptionString("slang", "")
    MPVLib.setOptionString("sub-auto", "no")
    MPVLib.setOptionString("sub-file-paths", "")
    MPVLib.setOptionString("subs-fallback", "no")

    val fontsDirPath = "${context.filesDir.path}/fonts/"
    MPVLib.setOptionString("sub-fonts-dir", fontsDirPath)
    
    // Delay and speed for both primary and secondary
    val subDelay = (subtitlesPreferences.defaultSubDelay.get() / 1000.0).toString()
    val subSpeed = subtitlesPreferences.defaultSubSpeed.get().toString()
    MPVLib.setOptionString("sub-delay", subDelay)
    MPVLib.setOptionString("sub-speed", subSpeed)
    MPVLib.setOptionString("secondary-sub-delay", subDelay)
    MPVLib.setOptionString("secondary-sub-speed", subSpeed)

    val preferredFont = subtitlesPreferences.font.get()
    if (preferredFont.isNotBlank()) {
      MPVLib.setOptionString("sub-font", preferredFont)
      MPVLib.setOptionString("secondary-sub-font", preferredFont)
    }
    // If blank, MPV uses its default font

    if (subtitlesPreferences.overrideAssSubs.get()) {
      MPVLib.setOptionString("sub-ass-override", "force")
      MPVLib.setOptionString("sub-ass-justify", "yes")
      MPVLib.setOptionString("secondary-sub-ass-override", "force")
    } else {
      MPVLib.setOptionString("sub-ass-override", "no")
      MPVLib.setOptionString("secondary-sub-ass-override", "no")
    }

    // Typography and styling for both primary and secondary
    val fontSize = subtitlesPreferences.fontSize.get().toString()
    val bold = if (subtitlesPreferences.bold.get()) "yes" else "no"
    val italic = if (subtitlesPreferences.italic.get()) "yes" else "no"
    val justify = subtitlesPreferences.justification.get().value
    val textColor = subtitlesPreferences.textColor.get().toColorHexString()
    val backgroundColor = subtitlesPreferences.backgroundColor.get().toColorHexString()
    val borderColor = subtitlesPreferences.borderColor.get().toColorHexString()
    val borderSize = subtitlesPreferences.borderSize.get().toString()
    val borderStyle = subtitlesPreferences.borderStyle.get().value
    val shadowOffset = subtitlesPreferences.shadowOffset.get().toString()
    val subPos = subtitlesPreferences.subPos.get().toString()
    val subScale = subtitlesPreferences.subScale.get().toString()

    MPVLib.setOptionString("sub-font-size", fontSize)
    MPVLib.setOptionString("sub-bold", bold)
    MPVLib.setOptionString("sub-italic", italic)
    MPVLib.setOptionString("sub-justify", justify)
    MPVLib.setOptionString("sub-color", textColor)
    MPVLib.setOptionString("sub-back-color", backgroundColor)
    MPVLib.setOptionString("sub-border-color", borderColor)
    MPVLib.setOptionString("sub-border-size", borderSize)
    MPVLib.setOptionString("sub-border-style", borderStyle)
    MPVLib.setOptionString("sub-shadow-offset", shadowOffset)
    MPVLib.setOptionString("sub-scale", subScale)
    MPVLib.setOptionString("sub-pos", subPos)
    
    MPVLib.setOptionString("secondary-sub-font-size", fontSize)
    MPVLib.setOptionString("secondary-sub-bold", bold)
    MPVLib.setOptionString("secondary-sub-italic", italic)
    MPVLib.setOptionString("secondary-sub-justify", justify)
    MPVLib.setOptionString("secondary-sub-color", textColor)
    MPVLib.setOptionString("secondary-sub-back-color", backgroundColor)
    MPVLib.setOptionString("secondary-sub-border-color", borderColor)
    MPVLib.setOptionString("secondary-sub-border-size", borderSize)
    MPVLib.setOptionString("secondary-sub-border-style", borderStyle)
    MPVLib.setOptionString("secondary-sub-shadow-offset", shadowOffset)
    MPVLib.setOptionString("secondary-sub-scale", subScale)
    // Position secondary subtitle at top (10) instead of bottom to avoid overlap with primary
    MPVLib.setOptionString("secondary-sub-pos", "10")

    val scaleByWindow = if (subtitlesPreferences.scaleByWindow.get()) "yes" else "no"
    MPVLib.setOptionString("sub-scale-by-window", scaleByWindow)
    MPVLib.setOptionString("sub-use-margins", scaleByWindow)
    MPVLib.setOptionString("secondary-sub-scale-by-window", scaleByWindow)
    MPVLib.setOptionString("secondary-sub-use-margins", scaleByWindow)
  }


  private fun currentBackend(): RendererBackend {
    val hardwarePlusMode = activeDecoder == Decoder.HWPlus
    val vulkanSupported = VulkanCapabilities.isDeviceSupported(context)
    return selectRendererBackend(
      gpuNextEnabled = decoderPreferences.gpuNext.get(),
      vulkanEnabled = !forceOpenGlOverride && decoderPreferences.useVulkan.get(),
      vulkanSupported = vulkanSupported,
      hardwarePlusMode = hardwarePlusMode,
      forceOpenGl = forceOpenGlOverride,
    )
  }

  private fun applyShaderStack(
    backend: RendererBackend,
    runtime: Boolean,
  ) {
    runCatching {
      val shaderChain =
        (hardwarePlusHdrShaderPaths + sdrBoostShaderPaths)
          .distinct()
          .joinToString(":")
      if (runtime && shaderChain == appliedShaderChain) return@runCatching
      if (runtime) {
        MPVLib.setPropertyString("glsl-shaders", shaderChain)
      } else if (shaderChain.isNotEmpty()) {
        MPVLib.setOptionString("glsl-shaders", shaderChain)
      }
      appliedShaderChain = shaderChain
    }
  }

  fun currentVideoDynamicRange(): VideoDynamicRange =
    currentVideoHdrType().dynamicRange

  fun currentVideoHdrType(): VideoHdrType =
    classifyVideoHdrType(
      transfer = MPVLib.getPropertyString("video-params/gamma"),
      primaries = MPVLib.getPropertyString("video-params/primaries"),
      signalPeak = MPVLib.getPropertyDouble("video-params/sig-peak"),
    )

  fun applyHardwarePlusHdrForSource(sourceType: VideoHdrType) {
    if (activeDecoder != Decoder.HWPlus) return
    val boostSdr = decoderPreferences.boostSdrToHdr.get()
    val profile = sourceType.hdrToysProfile
    hardwarePlusHdrShaderPaths =
      if (sourceType.dynamicRange == VideoDynamicRange.HDR) {
        sdrBoostShaderPaths = emptyList()
        profile?.let(hdrToysManager::getShaderPaths).orEmpty()
      } else {
        emptyList()
      }
    val sdrHdrLookActive = sourceType.dynamicRange != VideoDynamicRange.HDR && boostSdr
    applyHardwarePlusHdrOutputOptions(
      sourceType = sourceType,
      runtime = true,
      boostSdrToHdr = sdrHdrLookActive,
    )
    applyEffectiveVideoFilters(sdrHdrLookActive = sdrHdrLookActive)
    applyShaderStack(
      backend = RendererBackend(if (decoderPreferences.gpuNext.get()) "gpu-next" else "gpu", "opengl", "android"),
      runtime = true,
    )
  }

  private fun applyEffectiveVideoFilters(sdrHdrLookActive: Boolean) {
    val effective =
      computeEffectiveVideoFilters(
        brightness = decoderPreferences.brightnessFilter.get(),
        saturation = decoderPreferences.saturationFilter.get(),
        contrast = decoderPreferences.contrastFilter.get(),
        gamma = decoderPreferences.gammaFilter.get(),
        hue = decoderPreferences.hueFilter.get(),
        sharpness = decoderPreferences.sharpnessFilter.get(),
        sdrHdrLookActive = sdrHdrLookActive,
      )
    MPVLib.setPropertyInt(VideoFilters.BRIGHTNESS.mpvProperty, effective.brightness)
    MPVLib.setPropertyInt(VideoFilters.SATURATION.mpvProperty, effective.saturation)
    MPVLib.setPropertyInt(VideoFilters.CONTRAST.mpvProperty, effective.contrast)
    MPVLib.setPropertyInt(VideoFilters.GAMMA.mpvProperty, effective.gamma)
    MPVLib.setPropertyInt(VideoFilters.HUE.mpvProperty, effective.hue)
    MPVLib.setPropertyDouble(VideoFilters.SHARPNESS.mpvProperty, effective.sharpness)
  }

  fun applySdrHdrBoost(enabled: Boolean, sourceType: VideoHdrType) {
    val shouldEnable = enabled && sourceType.dynamicRange != VideoDynamicRange.HDR
    // Clear any legacy SDR-to-HDR GLSL shader tints and keep SDR colorspace standard (no washed-out PQ haze).
    if (sdrBoostShaderPaths.isNotEmpty()) {
      sdrBoostShaderPaths = emptyList()
      applyShaderStack(currentBackend(), runtime = true)
    }
    if (isLinearHdrPipelineActive) {
      applySdrHdrBoostProperty(shouldEnable)
    } else {
      applyHardwarePlusHdrOutputOptions(
        sourceType = sourceType,
        runtime = true,
        boostSdrToHdr = shouldEnable,
      )
    }
    applyEffectiveVideoFilters(sdrHdrLookActive = shouldEnable)
  }
}
