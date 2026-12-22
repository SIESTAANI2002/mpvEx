package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.DecoderPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.ui.player.Decoder
import app.marlboroadvance.mpvex.ui.player.VulkanCapabilities
import app.marlboroadvance.mpvex.ui.player.normalizedDecoderPriority
import kotlinx.collections.immutable.toImmutableList
import org.koin.compose.koinInject

@Composable
fun DecodersSheet(
  selectedDecoder: Decoder,
  onSelect: (Decoder) -> Unit,
  onDismissRequest: () -> Unit,
) {
  val decoderPreferences = koinInject<DecoderPreferences>()
  val decoderPriority by decoderPreferences.decoderPriority.collectAsState()
  val useVulkan by decoderPreferences.useVulkan.collectAsState()
  val autoFallbackToSw by decoderPreferences.autoFallbackToSw.collectAsState()
  val context = LocalContext.current
  val vulkanActive = remember(useVulkan) { useVulkan && VulkanCapabilities.isDeviceSupported(context) }

  GenericTracksSheet(
    Decoder.entries.toImmutableList(),
    track = { decoder ->
      val title =
        when (decoder) {
          Decoder.Auto -> {
            val ordered =
              normalizedDecoderPriority(decoderPriority).let { list ->
                if (vulkanActive && list.firstOrNull() == Decoder.HWPlus) {
                  list.filter { it != Decoder.HWPlus } + Decoder.HWPlus
                } else {
                  list
                }
              }
            val prioritySummary = ordered.joinToString(" → ") { context.getString(it.titleRes) }
            stringResource(R.string.player_sheets_decoder_formatted, stringResource(decoder.titleRes), prioritySummary)
          }
          Decoder.HWPlus -> {
            val detail = if (autoFallbackToSw) "zero-copy → HW → SW" else "zero-copy"
            stringResource(R.string.player_sheets_decoder_formatted, stringResource(decoder.titleRes), detail)
          }
          Decoder.HW -> {
            val detail = if (autoFallbackToSw) "mediacodec-copy → SW" else "mediacodec-copy"
            stringResource(R.string.player_sheets_decoder_formatted, stringResource(decoder.titleRes), detail)
          }
          Decoder.SW ->
            stringResource(R.string.player_sheets_decoder_formatted, stringResource(decoder.titleRes), "CPU multi-core")
        }
      AudioTrackRow(
        title = title,
        isSelected = selectedDecoder == decoder,
        onClick = { onSelect(decoder) },
      )
    },
    onDismissRequest = onDismissRequest,
  )
}
