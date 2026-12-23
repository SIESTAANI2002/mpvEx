package app.marlboroadvance.mpvex.ui.player

data class RendererBackend(
  val videoOutput: String,
  val gpuApi: String,
  val gpuContext: String,
)

internal fun normalizedDecoderPriority(decoderPriority: List<Decoder>): List<Decoder> =
  (decoderPriority + Decoder.priorityModes).distinct().filter { it in Decoder.priorityModes }

internal fun resolveEffectiveDecoder(
  requestedDecoder: Decoder?,
  decoderPriority: List<Decoder>,
  vulkanActive: Boolean = false,
): Decoder {
  if (requestedDecoder != null && requestedDecoder != Decoder.Auto) {
    return requestedDecoder
  }
  val normalized = normalizedDecoderPriority(decoderPriority)
  if (vulkanActive && normalized.firstOrNull() == Decoder.HWPlus) {
    // HW+ uses zero-copy OpenGL surfaces incompatible with Vulkan; prefer HW (mediacodec-copy) so Vulkan stays active.
    return normalized.firstOrNull { it != Decoder.HWPlus } ?: Decoder.HW
  }
  return normalized.firstOrNull() ?: Decoder.HWPlus
}

internal fun initialHwdecValue(
  selectedDecoder: Decoder?,
  decoderPriority: List<Decoder>,
  vulkanActive: Boolean = false,
  autoFallbackToSw: Boolean = true,
): String =
  when {
    selectedDecoder == null || selectedDecoder == Decoder.Auto ->
      decoderPriorityHwdecValue(decoderPriority, excludeHwPlus = vulkanActive)
    selectedDecoder == Decoder.SW -> Decoder.SW.value
    selectedDecoder == Decoder.HW ->
      if (autoFallbackToSw) "${Decoder.HW.value},${Decoder.SW.value}" else Decoder.HW.value
    selectedDecoder == Decoder.HWPlus ->
      when {
        vulkanActive ->
          if (autoFallbackToSw) "${Decoder.HW.value},${Decoder.SW.value}" else Decoder.HW.value
        autoFallbackToSw ->
          "${Decoder.HWPlus.value},${Decoder.HW.value},${Decoder.SW.value}"
        else -> Decoder.HWPlus.value
      }
    else -> selectedDecoder.value
  }

internal fun decoderPriorityHwdecValue(
  priority: List<Decoder>,
  excludeHwPlus: Boolean = false,
): String {
  val normalized =
    normalizedDecoderPriority(priority).let { list ->
      if (excludeHwPlus) list.filter { it != Decoder.HWPlus } else list
    }
  val enabled = normalized.takeWhile { it != Decoder.SW }
  return if (enabled.isEmpty()) Decoder.SW.value else (enabled.map(Decoder::value) + Decoder.SW.value).joinToString(",")
}

internal fun requiresRendererRestart(
  currentBackend: RendererBackend,
  targetBackend: RendererBackend,
): Boolean =
  currentBackend.videoOutput != targetBackend.videoOutput ||
    currentBackend.gpuApi != targetBackend.gpuApi ||
    currentBackend.gpuContext != targetBackend.gpuContext

internal fun selectRendererBackend(
  gpuNextEnabled: Boolean,
  vulkanEnabled: Boolean,
  vulkanSupported: Boolean,
  hardwarePlusMode: Boolean = false,
  forceOpenGl: Boolean = false,
): RendererBackend {
  if (forceOpenGl || hardwarePlusMode) {
    return RendererBackend(if (gpuNextEnabled) "gpu-next" else "gpu", "opengl", "android")
  }

  val useVulkan = vulkanSupported && vulkanEnabled
  val output = if (gpuNextEnabled) "gpu-next" else "gpu"
  return if (useVulkan) {
    RendererBackend(output, "vulkan", "androidvk")
  } else {
    RendererBackend(output, "opengl", "android")
  }
}

internal fun safeVulkanCompatOptions(): List<Pair<String, String>> =
  listOf(
    "vulkan-async-transfer" to "no",
    "vulkan-async-compute" to "no",
    "vulkan-queue-count" to "1",
    "vulkan-swap-mode" to "fifo",
  )

private const val MPV_LOG_LEVEL_WARN = 30

private val FATAL_VULKAN_LOG_PATTERNS =
  listOf(
    "failed initializing vulkan",
    "failed importing vulkan",
    "failed to create vulkan instance",
    "failed creating android surface",
    "failed initializing any suitable gpu context",
    "failed (re)creating swapchain",
    "failed acquiring swapchain image",
    "failed holding swapchain image",
    "failed picking any valid, renderable surface format",
    "failed picking surface transform mode",
    "failed resizing swapchain",
    "vk_error_",
    "this is not a libplacebo vulkan gpu api context",
  )

internal fun isFatalVulkanLogError(
  prefix: String,
  level: Int,
  text: String,
): Boolean {
  if (level <= 0 || level > MPV_LOG_LEVEL_WARN) return false
  val lowerText = text.lowercase()
  if (FATAL_VULKAN_LOG_PATTERNS.any { lowerText.contains(it) }) return true
  val lowerPrefix = prefix.lowercase()
  return (lowerPrefix.contains("vulkan") || lowerPrefix.contains("gpu-next") || lowerPrefix == "vo/gpu") &&
    lowerText.contains("swapchain") &&
    lowerText.contains("fail")
}

internal enum class HdrRenderStrategy {
  /** Native Vulkan + gpu-next linear HDR output with inverse tone-mapping. */
  LinearVulkan,
  /** HW+ / OpenGL real Android colorspace-hint HDR output (no fake shader tint). */
  HardwarePlusColorspaceHint,
  /** Fallback standard SDR output when HDR boost is disabled or unsupported. */
  Standard,
}

internal fun selectAutoHdrStrategy(
  sourceType: VideoHdrType,
  boostSdrToHdr: Boolean,
  vulkanSupported: Boolean,
  vulkanActive: Boolean,
  hardwarePlusActive: Boolean,
): HdrRenderStrategy {
  val isHdrSource = sourceType.dynamicRange == VideoDynamicRange.HDR
  if (!isHdrSource && !boostSdrToHdr) return HdrRenderStrategy.Standard
  return when {
    vulkanSupported && vulkanActive && !hardwarePlusActive -> HdrRenderStrategy.LinearVulkan
    hardwarePlusActive -> HdrRenderStrategy.HardwarePlusColorspaceHint
    vulkanSupported -> HdrRenderStrategy.LinearVulkan
    else -> HdrRenderStrategy.HardwarePlusColorspaceHint
  }
}

internal fun optimalSwDecoderThreads(availableProcessors: Int): Int =
  availableProcessors.coerceIn(2, 8)

internal fun shouldApplyYuv420pFilter(
  useYuv420pPref: Boolean,
  activeDecoder: Decoder,
  vulkanActive: Boolean,
): Boolean = useYuv420pPref && !vulkanActive && activeDecoder != Decoder.SW

internal fun smoothFramedropMode(activeDecoder: Decoder): String =
  if (activeDecoder == Decoder.SW) "decoder+vo" else "vo"

internal fun swSkipLoopFilterMode(activeDecoder: Decoder): String =
  if (activeDecoder == Decoder.SW) "nonref" else "default"

internal enum class VulkanHealthAction {
  WAIT,
  HEALTHY,
  FALLBACK,
}

internal fun evaluateVulkanHealthCheck(
  vulkanActive: Boolean,
  fileLoaded: Boolean,
  hasVideoTrack: Boolean,
  isPaused: Boolean,
  voConfigured: Boolean,
  currentVo: String,
  videoOutWidth: Int,
  videoOutHeight: Int,
  alreadyRecovered: Boolean,
): VulkanHealthAction {
  if (!vulkanActive || !fileLoaded || !hasVideoTrack || alreadyRecovered) return VulkanHealthAction.WAIT
  if (currentVo.isBlank() || currentVo == "null") return VulkanHealthAction.FALLBACK
  if (isPaused) return VulkanHealthAction.WAIT
  return if (!voConfigured || videoOutWidth <= 0 || videoOutHeight <= 0) {
    VulkanHealthAction.FALLBACK
  } else {
    VulkanHealthAction.HEALTHY
  }
}

internal fun shouldTriggerVulkanFallbackToOpenGl(
  vulkanActive: Boolean,
  fileLoaded: Boolean,
  hasVideoTrack: Boolean,
  isPaused: Boolean,
  voConfigured: Boolean,
  currentVo: String,
  videoOutWidth: Int,
  videoOutHeight: Int,
  alreadyRecovered: Boolean,
): Boolean =
  evaluateVulkanHealthCheck(
    vulkanActive = vulkanActive,
    fileLoaded = fileLoaded,
    hasVideoTrack = hasVideoTrack,
    isPaused = isPaused,
    voConfigured = voConfigured,
    currentVo = currentVo,
    videoOutWidth = videoOutWidth,
    videoOutHeight = videoOutHeight,
    alreadyRecovered = alreadyRecovered,
  ) == VulkanHealthAction.FALLBACK

internal const val AUTO_LAG_SETTLE_GRACE_MS = 2_500L
internal const val AUTO_LAG_DROPS_PER_SEC_THRESHOLD = 4L
internal const val AUTO_LAG_FPS_RATIO_THRESHOLD = 0.62

internal data class AutoLagSample(
  val requestedDecoder: Decoder,
  val activeDecoder: Decoder,
  val autoFallbackEnabled: Boolean,
  val alreadyTriggered: Boolean,
  val isPaused: Boolean,
  val isPausedForCache: Boolean,
  val isSeeking: Boolean,
  val isPreparing: Boolean,
  val voConfigured: Boolean,
  val hwdecCurrent: String?,
  val elapsedSinceSettleMs: Long,
  val droppedFramesDelta: Long = 0L,
  val containerFps: Double = 0.0,
  val estimatedVfFps: Double = 0.0,
  val playbackSpeed: Double = 1.0,
  val playbackTimeDeltaSec: Double = 1.0,
  val wallDeltaMs: Long = 1_000L,
)

internal fun isSeverePlaybackLagSample(sample: AutoLagSample): Boolean {
  if (sample.requestedDecoder != Decoder.Auto) return false
  if (sample.activeDecoder == Decoder.SW) return false
  if (!sample.autoFallbackEnabled || sample.alreadyTriggered) return false
  if (sample.isPaused || sample.isPausedForCache || sample.isSeeking || sample.isPreparing || !sample.voConfigured) {
    return false
  }
  val hw = sample.hwdecCurrent?.trim()?.lowercase().orEmpty()
  if (hw == "no" || hw == "sw") return false
  if (sample.elapsedSinceSettleMs < AUTO_LAG_SETTLE_GRACE_MS) return false

  if (sample.droppedFramesDelta >= AUTO_LAG_DROPS_PER_SEC_THRESHOLD) {
    return true
  }

  val effectiveSpeed = sample.playbackSpeed.coerceIn(0.5, 4.0)
  val hasReliableContainerFps = sample.containerFps in 18.0..240.0
  val lowFps =
    hasReliableContainerFps &&
      sample.estimatedVfFps > 0.0 &&
      sample.estimatedVfFps < (sample.containerFps * effectiveSpeed * AUTO_LAG_FPS_RATIO_THRESHOLD)
  if (lowFps) {
    return true
  }

  if (sample.wallDeltaMs in 700L..2_500L && sample.playbackTimeDeltaSec >= 0.0) {
    val expectedAdvance = (sample.wallDeltaMs / 1000.0) * effectiveSpeed
    val advanceRatio = sample.playbackTimeDeltaSec / expectedAdvance.coerceAtLeast(0.1)
    val borderlineLowFps =
      hasReliableContainerFps &&
        sample.estimatedVfFps > 0.0 &&
        sample.estimatedVfFps < (sample.containerFps * effectiveSpeed * 0.80)
    if (advanceRatio < 0.55 && (sample.droppedFramesDelta >= 1L || borderlineLowFps)) {
      return true
    }
  }
  return false
}

internal class AutoDecoderLagTracker(
  private val requiredConsecutiveSamples: Int = 3,
) {
  private var consecutiveLagSamples = 0
  private var previousTotalDrops: Long? = null
  private var previousPlaybackTimeSec: Double? = null
  private var previousWallMs: Long? = null

  fun reset() {
    consecutiveLagSamples = 0
    previousTotalDrops = null
    previousPlaybackTimeSec = null
    previousWallMs = null
  }

  fun onSample(
    sample: AutoLagSample,
    totalDroppedFrames: Long,
    currentPlaybackTimeSec: Double,
    nowMs: Long,
  ): Boolean {
    if (
      sample.requestedDecoder != Decoder.Auto ||
      sample.activeDecoder == Decoder.SW ||
      !sample.autoFallbackEnabled ||
      sample.alreadyTriggered ||
      sample.isPaused ||
      sample.isPausedForCache ||
      sample.isSeeking ||
      sample.isPreparing ||
      !sample.voConfigured
    ) {
      reset()
      return false
    }

    val prevDrops = previousTotalDrops
    val prevTime = previousPlaybackTimeSec
    val prevWall = previousWallMs
    previousTotalDrops = totalDroppedFrames
    previousPlaybackTimeSec = currentPlaybackTimeSec
    previousWallMs = nowMs

    if (prevDrops == null || prevTime == null || prevWall == null) {
      return false
    }

    val droppedDelta = (totalDroppedFrames - prevDrops).coerceAtLeast(0L)
    val wallDeltaMs = (nowMs - prevWall).coerceAtLeast(1L)
    val timeDeltaSec = currentPlaybackTimeSec - prevTime

    if (timeDeltaSec < -0.1 || timeDeltaSec > (wallDeltaMs / 1000.0) * sample.playbackSpeed.coerceAtLeast(1.0) + 1.5) {
      consecutiveLagSamples = 0
      return false
    }

    val evaluated =
      isSeverePlaybackLagSample(
        sample.copy(
          droppedFramesDelta = droppedDelta,
          playbackTimeDeltaSec = timeDeltaSec,
          wallDeltaMs = wallDeltaMs,
        ),
      )
    if (evaluated) {
      consecutiveLagSamples++
      if (consecutiveLagSamples >= requiredConsecutiveSamples) {
        consecutiveLagSamples = 0
        return true
      }
    } else {
      consecutiveLagSamples = 0
    }
    return false
  }
}
