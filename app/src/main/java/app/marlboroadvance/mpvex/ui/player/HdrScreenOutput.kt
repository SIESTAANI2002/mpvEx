package app.marlboroadvance.mpvex.ui.player

import app.marlboroadvance.mpvex.domain.hdr.HdrToysProfile
import `is`.xyz.mpv.MPVLib

enum class VideoDynamicRange { UNKNOWN, SDR, HDR }

enum class VideoHdrType {
  UNKNOWN,
  SDR,
  PQ,
  HLG,
  BT2020,
  ;

  val dynamicRange: VideoDynamicRange
    get() =
      when (this) {
        UNKNOWN -> VideoDynamicRange.UNKNOWN
        SDR -> VideoDynamicRange.SDR
        PQ, HLG, BT2020 -> VideoDynamicRange.HDR
      }

  val hdrToysProfile: HdrToysProfile?
    get() =
      when (this) {
        PQ -> HdrToysProfile.BT_2100_PQ
        HLG -> HdrToysProfile.BT_2100_HLG
        BT2020 -> HdrToysProfile.BT_2020
        UNKNOWN, SDR -> null
      }
}

private val PQ_TRANSFERS = setOf("pq", "st2084", "smpte2084")
private val HLG_TRANSFERS = setOf("hlg", "aribstdb67")
private val BT2020_PRIMARIES = setOf("bt2020", "rec2020")

internal fun classifyVideoHdrType(
  transfer: String?,
  primaries: String?,
  signalPeak: Double?,
): VideoHdrType {
  val normalizedTransfer = transfer?.trim()?.lowercase()?.replace(".", "")?.replace("-", "")
  val normalizedPrimaries = primaries?.trim()?.lowercase()?.replace(".", "")?.replace("-", "")
  return when {
    normalizedTransfer in PQ_TRANSFERS -> VideoHdrType.PQ
    normalizedTransfer in HLG_TRANSFERS -> VideoHdrType.HLG
    (signalPeak != null && signalPeak > 1.01) || normalizedPrimaries in BT2020_PRIMARIES -> VideoHdrType.BT2020
    !normalizedTransfer.isNullOrEmpty() || !normalizedPrimaries.isNullOrEmpty() || signalPeak != null -> VideoHdrType.SDR
    else -> VideoHdrType.UNKNOWN
  }
}

internal fun classifyVideoDynamicRange(
  transfer: String?,
  signalPeak: Double?,
): VideoDynamicRange = classifyVideoHdrType(transfer, null, signalPeak).dynamicRange

internal data class EffectiveVideoFilterValues(
  val brightness: Int,
  val saturation: Int,
  val contrast: Int,
  val gamma: Int,
  val hue: Int,
  val sharpness: Double,
)

internal const val OLED_HDR_BRIGHTNESS_OFFSET = 2
internal const val OLED_HDR_CONTRAST_OFFSET = 16
internal const val OLED_HDR_SATURATION_OFFSET = 20
internal const val OLED_HDR_GAMMA_OFFSET = -4
internal const val OLED_HDR_SHARPNESS_OFFSET = 0.35

internal fun computeEffectiveVideoFilters(
  brightness: Int,
  saturation: Int,
  contrast: Int,
  gamma: Int,
  hue: Int,
  sharpness: Int,
  sdrHdrLookActive: Boolean,
): EffectiveVideoFilterValues {
  if (!sdrHdrLookActive) {
    return EffectiveVideoFilterValues(
      brightness = brightness.coerceIn(-100, 100),
      saturation = saturation.coerceIn(-100, 100),
      contrast = contrast.coerceIn(-100, 100),
      gamma = gamma.coerceIn(-100, 100),
      hue = hue.coerceIn(-100, 100),
      sharpness = sharpness.toDouble().coerceIn(-5.0, 5.0),
    )
  }
  return EffectiveVideoFilterValues(
    brightness = (brightness + OLED_HDR_BRIGHTNESS_OFFSET).coerceIn(-100, 100),
    saturation = (saturation + OLED_HDR_SATURATION_OFFSET).coerceIn(-100, 100),
    contrast = (contrast + OLED_HDR_CONTRAST_OFFSET).coerceIn(-100, 100),
    gamma = (gamma + OLED_HDR_GAMMA_OFFSET).coerceIn(-100, 100),
    hue = hue.coerceIn(-100, 100),
    sharpness = (sharpness.toDouble() + OLED_HDR_SHARPNESS_OFFSET).coerceIn(-5.0, 5.0),
  )
}

internal fun linearHdrSettings(
  pipelineReady: Boolean,
  boostSdrToHdr: Boolean,
): List<Pair<String, String>> =
  listOf(
    // Keep SDR on standard swapchain metadata to avoid milky/washed-out raw PQ output.
    "target-colorspace-hint" to if (pipelineReady && !boostSdrToHdr) "yes" else "auto",
    "target-colorspace-hint-mode" to "target",
    "target-prim" to "auto",
    "target-trc" to "auto",
    "target-peak" to "auto",
    "inverse-tone-mapping" to "no",
    "tone-mapping" to if (pipelineReady && !boostSdrToHdr) "clip" else "auto",
    "gamut-mapping-mode" to if (pipelineReady) "clip" else "auto",
    "hdr-compute-peak" to if (pipelineReady && !boostSdrToHdr) "yes" else "auto",
    "hdr-reference-white" to "203",
    "tone-mapping-visualize" to "no",
    "glsl-shader-opts" to "",
  )

fun applyLinearHdrOutputOptions(pipelineReady: Boolean, boostSdrToHdr: Boolean) {
  linearHdrSettings(pipelineReady, boostSdrToHdr).forEach { (property, value) ->
    MPVLib.setOptionString(property, value)
  }
}

fun applySdrHdrBoostProperty(enabled: Boolean) {
  linearHdrSettings(pipelineReady = true, boostSdrToHdr = enabled).forEach { (property, value) ->
    MPVLib.setPropertyString(property, value)
  }
}

internal fun hardwarePlusHdrSettings(
  sourceType: VideoHdrType,
  boostSdrToHdr: Boolean = false,
): List<Pair<String, String>> {
  val isHdrSource = sourceType.dynamicRange == VideoDynamicRange.HDR
  val profile = sourceType.hdrToysProfile
  return when {
    isHdrSource && profile != null ->
      listOf(
        "target-colorspace-hint" to "yes",
        "target-colorspace-hint-mode" to "target",
        "target-prim" to profile.targetPrim,
        "target-trc" to profile.targetTrc,
        "target-peak" to "auto",
        "inverse-tone-mapping" to "no",
        "tone-mapping" to "clip",
        "gamut-mapping-mode" to "clip",
        "hdr-compute-peak" to "auto",
        "hdr-reference-white" to "203",
        "tone-mapping-visualize" to "no",
        "glsl-shader-opts" to profile.shaderOptionsValue,
      )
    else ->
      // For SDR (including OLED HDR-look), keep standard colorspace so the display never renders washed-out PQ haze.
      listOf(
        "target-colorspace-hint" to "no",
        "target-colorspace-hint-mode" to "target",
        "target-prim" to "auto",
        "target-trc" to "auto",
        "target-peak" to "auto",
        "inverse-tone-mapping" to "no",
        "tone-mapping" to "auto",
        "gamut-mapping-mode" to "auto",
        "hdr-compute-peak" to "auto",
        "hdr-reference-white" to "203",
        "tone-mapping-visualize" to "no",
        "glsl-shader-opts" to "",
      )
  }
}

fun applyHardwarePlusHdrOutputOptions(
  sourceType: VideoHdrType,
  runtime: Boolean,
  boostSdrToHdr: Boolean = false,
) {
  hardwarePlusHdrSettings(sourceType, boostSdrToHdr = boostSdrToHdr).forEach { (property, value) ->
    if (runtime) MPVLib.setPropertyString(property, value) else MPVLib.setOptionString(property, value)
  }
}
