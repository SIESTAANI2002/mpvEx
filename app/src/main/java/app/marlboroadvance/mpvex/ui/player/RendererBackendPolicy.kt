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

