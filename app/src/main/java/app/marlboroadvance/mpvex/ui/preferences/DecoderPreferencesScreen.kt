package app.marlboroadvance.mpvex.ui.preferences

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.DecoderPreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.presentation.Screen
import app.marlboroadvance.mpvex.ui.player.Debanding
import app.marlboroadvance.mpvex.ui.player.Decoder
import app.marlboroadvance.mpvex.ui.player.MPVProfile
import app.marlboroadvance.mpvex.ui.player.VulkanCapabilities
import app.marlboroadvance.mpvex.ui.utils.LocalBackStack
import kotlinx.serialization.Serializable
import me.zhanghai.compose.preference.ListPreference
import me.zhanghai.compose.preference.ProvidePreferenceLocals
import me.zhanghai.compose.preference.SwitchPreference
import org.koin.compose.koinInject

@Serializable
object DecoderPreferencesScreen : Screen {
  @OptIn(ExperimentalMaterial3Api::class)
  @Composable
  override fun Content() {
    val preferences = koinInject<DecoderPreferences>()
    val backstack = LocalBackStack.current
    val context = LocalContext.current
    val isVulkanSupported = remember { VulkanCapabilities.isDeviceSupported(context) }
    var showGpuNextWarning by remember { mutableStateOf(false) }
    var showDecoderPriorityDialog by remember { mutableStateOf(false) }
    var showDecoderGuideDialog by remember { mutableStateOf(false) }
    Scaffold(
      topBar = {
        TopAppBar(
          title = {
            Text(
              text = stringResource(R.string.pref_decoder),
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.primary,
            )
          },
          navigationIcon = {
            IconButton(onClick = backstack::removeLastOrNull) {
              Icon(
                Icons.AutoMirrored.Default.ArrowBack,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
            }
          },
        )
      },
    ) { padding ->
      ProvidePreferenceLocals {
        LazyColumn(
          modifier =
            Modifier
              .fillMaxSize()
              .padding(padding),
        ) {
          item {
            PreferenceSectionHeader(title = stringResource(R.string.pref_decoder))
          }

          item {
            PreferenceCard {
              val profile by preferences.profile.collectAsState()
              val currentProfile = MPVProfile.fromValue(profile)
              ListPreference(
                value = currentProfile,
                onValueChange = { preferences.profile.set(it.value) },
                values = MPVProfile.entries,
                valueToText = { AnnotatedString(context.getString(it.titleRes)) },
                title = { Text(stringResource(R.string.pref_decoder_profile_title)) },
                summary = {
                  Text(
                    stringResource(currentProfile.titleRes),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
              )

              PreferenceDivider()

              val decoderPriority by preferences.decoderPriority.collectAsState()
              val useVulkan by preferences.useVulkan.collectAsState()
              val effectivePrioritySummary =
                if (useVulkan && isVulkanSupported && decoderPriority.firstOrNull() == Decoder.HWPlus) {
                  val vulkanPriority = decoderPriority.filter { it != Decoder.HWPlus } + Decoder.HWPlus
                  vulkanPriority.joinToString(" → ") { context.getString(it.titleRes) } + " (Vulkan active)"
                } else {
                  decoderPriority.joinToString(" → ") { context.getString(it.titleRes) }
                }
              Column(
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .clickable { showDecoderPriorityDialog = true }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Text(stringResource(R.string.pref_decoder_priority_title), style = MaterialTheme.typography.bodyLarge)
                Text(
                  effectivePrioritySummary,
                  color = MaterialTheme.colorScheme.outline,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }

              PreferenceDivider()

              val autoFallbackToSw by preferences.autoFallbackToSw.collectAsState()
              SwitchPreference(
                value = autoFallbackToSw,
                onValueChange = { preferences.autoFallbackToSw.set(it) },
                title = { Text(stringResource(R.string.pref_decoder_hw_fallback_title)) },
                summary = {
                  Text(
                    stringResource(R.string.pref_decoder_hw_fallback_summary),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
              )

              PreferenceDivider()

              val gpuNext by preferences.gpuNext.collectAsState()
              SwitchPreference(
                value = gpuNext,
                onValueChange = { enabled ->
                  if (enabled && !gpuNext && !useVulkan) {
                    showGpuNextWarning = true
                  } else {
                    preferences.gpuNext.set(enabled)
                  }
                },
                title = { Text(stringResource(R.string.pref_decoder_gpu_next_title)) },
                summary = {
                  Text(
                    stringResource(R.string.pref_decoder_gpu_next_summary),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
              )

              if (showGpuNextWarning) {
                AlertDialog(
                  onDismissRequest = { showGpuNextWarning = false },
                  title = { Text(stringResource(R.string.pref_decoder_gpu_next_enable_title)) },
                  text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Text(stringResource(R.string.pref_decoder_gpu_next_warning))
                      Text(stringResource(R.string.pref_decoder_gpu_next_purple_screen_fix))
                    }
                  },
                  confirmButton = {
                    Button(
                      onClick = {
                        preferences.gpuNext.set(true)
                        showGpuNextWarning = false
                      },
                    ) {
                      Text(stringResource(R.string.pref_decoder_gpu_next_enable_anyway))
                    }
                  },
                  dismissButton = {
                    TextButton(onClick = { showGpuNextWarning = false }) {
                      Text(stringResource(R.string.generic_cancel))
                    }
                  },
                )
              }

              PreferenceDivider()

              SwitchPreference(
                value = useVulkan,
                onValueChange = { enabled ->
                  preferences.useVulkan.set(enabled)
                },
                enabled = isVulkanSupported,
                title = { Text(stringResource(R.string.pref_decoder_vulkan_title)) },
                summary = {
                  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      stringResource(
                        if (isVulkanSupported) {
                          R.string.pref_decoder_vulkan_summary
                        } else {
                          R.string.pref_decoder_vulkan_not_supported
                        },
                      ),
                      color =
                        if (isVulkanSupported) {
                          MaterialTheme.colorScheme.outline
                        } else {
                          MaterialTheme.colorScheme.error
                        },
                    )
                    Text(
                      text = stringResource(R.string.pref_decoder_guide_link),
                      color = MaterialTheme.colorScheme.primary,
                      style = MaterialTheme.typography.bodySmall,
                      textDecoration = TextDecoration.Underline,
                      modifier =
                        Modifier
                          .clickable { showDecoderGuideDialog = true }
                          .padding(vertical = 4.dp),
                    )
                  }
                },
              )

              PreferenceDivider()

              val debanding by preferences.debanding.collectAsState()
              ListPreference(
                value = debanding,
                onValueChange = { preferences.debanding.set(it) },
                values = Debanding.entries,
                title = { Text(stringResource(R.string.pref_decoder_debanding_title)) },
                summary = {
                  Text(
                    debanding.name,
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
              )

              PreferenceDivider()

              val useYUV420p by preferences.useYUV420P.collectAsState()
              SwitchPreference(
                value = useYUV420p,
                onValueChange = {
                  preferences.useYUV420P.set(it)
                },
                title = { Text(stringResource(R.string.pref_decoder_yuv420p_title)) },
                summary = {
                  Text(
                    stringResource(R.string.pref_decoder_yuv420p_summary),
                    color = MaterialTheme.colorScheme.outline,
                  )
                },
              )
            }
          }
        }
      }
    }

    if (showDecoderPriorityDialog) {
      val priority by preferences.decoderPriority.collectAsState()
      AlertDialog(
        onDismissRequest = { showDecoderPriorityDialog = false },
        title = { Text(stringResource(R.string.pref_decoder_priority_title)) },
        text = {
          Column {
            Text(
              stringResource(R.string.pref_decoder_priority_summary),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.outline,
              modifier = Modifier.padding(bottom = 8.dp),
            )
            priority.forEachIndexed { index, decoder ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = context.getString(decoder.titleRes),
                  style = MaterialTheme.typography.bodyLarge,
                  modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                )
                IconButton(
                  onClick = {
                    val updated = priority.toMutableList()
                    val item = updated.removeAt(index)
                    updated.add(index - 1, item)
                    preferences.decoderPriority.set(updated)
                  },
                  enabled = index > 0,
                ) {
                  Icon(Icons.Default.ExpandLess, contentDescription = null)
                }
                IconButton(
                  onClick = {
                    val updated = priority.toMutableList()
                    val item = updated.removeAt(index)
                    updated.add(index + 1, item)
                    preferences.decoderPriority.set(updated)
                  },
                  enabled = index < priority.lastIndex,
                ) {
                  Icon(Icons.Default.ExpandMore, contentDescription = null)
                }
              }
            }
          }
        },
        confirmButton = {
          TextButton(onClick = { showDecoderPriorityDialog = false }) {
            Text(stringResource(R.string.generic_ok))
          }
        },
      )
    }

    if (showDecoderGuideDialog) {
      AlertDialog(
        onDismissRequest = { showDecoderGuideDialog = false },
        title = {
          Text(
            text = stringResource(R.string.pref_decoder_guide_link),
            fontWeight = FontWeight.Bold,
          )
        },
        text = {
          Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            GuideSection(
              title = "Recommended Smooth & Battery Setup",
              body = "For smooth playback and low heat on most phones, use MPV Profile = Fast, classic gpu (gpu-next Off), Use Vulkan = Off (unless needed), and keep custom shaders empty.",
            )
            GuideSection(
              title = "Decoder Priority (Auto Mode)",
              body = "Decoder Priority controls the fallback order tried when playback opens in Auto mode. Switching decoders inside the video player overrides only the current playback session without altering your saved priority.",
            )
            GuideSection(
              title = "HW+ vs HW vs SW",
              body = "• HW+: Zero-copy hardware decoding for 4K/HDR with minimal battery usage and real Android colorspace HDR hints.\n• HW: Copy-back MediaCodec decoding that pairs cleanly with Vulkan and gpu-next linear HDR.\n• SW: Multi-threaded CPU decoding for maximum codec compatibility (auto-used when Auto fallback to SW is enabled).",
            )
            GuideSection(
              title = "Use Vulkan & gpu-next",
              body = "For real HDR tone-mapping and SDR-to-HDR inverse tone-mapping, enable Use Vulkan + gpu-next on supported GPUs. On HW+, real Android colorspace hints are sent directly without fake tint filters.",
            )
          }
        },
        confirmButton = {
          TextButton(onClick = { showDecoderGuideDialog = false }) {
            Text(stringResource(R.string.generic_ok))
          }
        },
      )
    }
  }
}

@Composable
private fun GuideSection(
  title: String,
  body: String,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.primary,
    )
    Text(
      text = body,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
