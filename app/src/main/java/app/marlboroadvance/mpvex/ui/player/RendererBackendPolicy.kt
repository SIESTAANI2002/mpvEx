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
): String =
  if (selectedDecoder == null || selectedDecoder == Decoder.Auto) {
    decoderPriorityHwdecValue(decoderPriority, excludeHwPlus = vulkanActive)
  } else {
    selectedDecoder.value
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

internal fun selectRendererBackend(
  gpuNextEnabled: Boolean,
  vulkanEnabled: Boolean,
  vulkanSupported: Boolean,
  hardwarePlusMode: Boolean = false,
): RendererBackend {
  if (hardwarePlusMode) {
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
