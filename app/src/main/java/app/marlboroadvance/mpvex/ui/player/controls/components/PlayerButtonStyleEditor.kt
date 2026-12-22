package app.marlboroadvance.mpvex.ui.player.controls.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.PlayerButtonIcons
import app.marlboroadvance.mpvex.preferences.SeekbarStyle
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.ui.player.DefaultPlayerButtonStyle
import app.marlboroadvance.mpvex.ui.player.PlayerButtonCustomMode
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconSize
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconStyle
import app.marlboroadvance.mpvex.ui.player.PlayerButtonShape
import app.marlboroadvance.mpvex.ui.player.PlayerButtonStyleMode
import app.marlboroadvance.mpvex.ui.player.PlayerStatusOverlayPosition
import app.marlboroadvance.mpvex.ui.player.VerticalSliderStyle
import app.marlboroadvance.mpvex.ui.theme.LocalActiveAppTheme
import app.marlboroadvance.mpvex.ui.theme.LocalIsDarkTheme
import app.marlboroadvance.mpvex.ui.theme.spacing
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.roundToInt

private enum class ColorTarget {
  Fill,
  Content,
  Border,
  Neon,
  Seekbar,
  OverlayText,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerButtonStyleEditorContent(
  appearancePreferences: AppearancePreferences,
  showLivePreview: Boolean,
  modifier: Modifier = Modifier,
  onSliderDragChange: (Boolean) -> Unit = {},
  onOverlaySliderDragChange: (Boolean) -> Unit = {},
) {
  val customMode by appearancePreferences.playerButtonCustomMode.collectAsState()
  val defaultButtonStyle by appearancePreferences.defaultPlayerButtonStyle.collectAsState()
  val hideBackground by appearancePreferences.hidePlayerButtonsBackground.collectAsState()
  val styleMode by appearancePreferences.playerButtonStyleMode.collectAsState()
  val buttonShape by appearancePreferences.playerButtonShape.collectAsState()
  val iconStyle by appearancePreferences.playerButtonIconStyle.collectAsState()
  val iconSize by appearancePreferences.playerButtonIconSize.collectAsState()
  val seekbarStyle by appearancePreferences.seekbarStyle.collectAsState()
  val seekbarColorArgb by appearancePreferences.playerSeekbarColor.collectAsState()
  val sliderStyle by appearancePreferences.verticalSliderStyle.collectAsState()
  val neonEnabled by appearancePreferences.playerButtonNeonEnabled.collectAsState()
  val neonColorArgb by appearancePreferences.playerButtonNeonColor.collectAsState()
  val neonIntensity by appearancePreferences.playerButtonNeonIntensity.collectAsState()
  val fillColorArgb by appearancePreferences.playerButtonFillColor.collectAsState()
  val fillAlpha by appearancePreferences.playerButtonFillAlpha.collectAsState()
  val contentColorArgb by appearancePreferences.playerButtonContentColor.collectAsState()
  val borderEnabled by appearancePreferences.playerButtonBorderEnabled.collectAsState()
  val borderWidth by appearancePreferences.playerButtonBorderWidth.collectAsState()
  val borderColorArgb by appearancePreferences.playerButtonBorderColor.collectAsState()
  val overlayEnabled by appearancePreferences.playerStatusOverlayEnabled.collectAsState()
  val overlayPosition by appearancePreferences.playerStatusOverlayPosition.collectAsState()
  val overlayHorizontalInset by appearancePreferences.playerStatusOverlayHorizontalInset.collectAsState()
  val overlayVerticalOffset by appearancePreferences.playerStatusOverlayVerticalOffset.collectAsState()
  val overlayTextAlpha by appearancePreferences.playerStatusOverlayTextAlpha.collectAsState()
  val overlayTextColorArgb by appearancePreferences.playerStatusOverlayTextColor.collectAsState()

  var activeColorTarget by remember { mutableStateOf<ColorTarget?>(null) }

  val isCustom = customMode == PlayerButtonCustomMode.Custom
  val effectiveStyleMode =
    if (hideBackground) PlayerButtonStyleMode.Minimal else styleMode

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
  ) {
    if (showLivePreview) {
      PlayerButtonStylePreviewCard(appearancePreferences = appearancePreferences)
    }

    SingleChoiceSegmentedButtonRow(
      modifier = Modifier.fillMaxWidth(),
    ) {
      PlayerButtonCustomMode.entries.forEachIndexed { index, mode ->
        SegmentedButton(
          selected = customMode == mode,
          onClick = {
            if (mode == PlayerButtonCustomMode.Default) {
              appearancePreferences.hidePlayerButtonsBackground.set(false)
            }
            appearancePreferences.playerButtonCustomMode.set(mode)
          },
          shape =
            SegmentedButtonDefaults.itemShape(
              index = index,
              count = PlayerButtonCustomMode.entries.size,
            ),
          modifier = Modifier.testTag("button_mode_${mode.name.lowercase()}"),
        ) {
          Text(text = stringResource(mode.titleRes))
        }
      }
    }

    if (!isCustom) {
      SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth(),
      ) {
        DefaultPlayerButtonStyle.entries.forEachIndexed { index, defaultStyle ->
          SegmentedButton(
            selected = defaultButtonStyle == defaultStyle,
            onClick = { appearancePreferences.defaultPlayerButtonStyle.set(defaultStyle) },
            shape =
              SegmentedButtonDefaults.itemShape(
                index = index,
                count = DefaultPlayerButtonStyle.entries.size,
              ),
            modifier = Modifier.testTag("default_style_${defaultStyle.name.lowercase()}"),
          ) {
            Text(text = stringResource(defaultStyle.titleRes))
          }
        }
      }

      DefaultThemeSyncCard(
        defaultButtonStyle = defaultButtonStyle,
        onSwitchToCustom = {
          appearancePreferences.playerButtonCustomMode.set(PlayerButtonCustomMode.Custom)
        },
      )

      SeekbarAndSliderStylePickers(
        seekbarStyle = seekbarStyle,
        sliderStyle = sliderStyle,
        onSelectSeekbar = { appearancePreferences.seekbarStyle.set(it) },
        onSelectSlider = { appearancePreferences.verticalSliderStyle.set(it) },
      )
    } else {

    Text(
      text = stringResource(R.string.player_button_presets_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      PlayerButtonColorPresets.designerPresets.forEach { preset ->
        val presetSelected =
          effectiveStyleMode == preset.styleMode &&
            buttonShape == preset.shape &&
            iconStyle == preset.iconStyle &&
            seekbarStyle == preset.seekbarStyle &&
            sliderStyle == preset.sliderStyle &&
            fillColorArgb == preset.fillColor &&
            contentColorArgb == preset.contentColor &&
            neonEnabled == preset.neonEnabled &&
            neonColorArgb == preset.neonColor
        Surface(
          shape = RoundedCornerShape(14.dp),
          color =
            if (presetSelected) {
              MaterialTheme.colorScheme.primaryContainer
            } else {
              MaterialTheme.colorScheme.surfaceContainerHigh
            },
          contentColor =
            if (presetSelected) {
              MaterialTheme.colorScheme.onPrimaryContainer
            } else {
              MaterialTheme.colorScheme.onSurface
            },
          modifier =
            Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable { PlayerButtonColorPresets.applyPreset(appearancePreferences, preset) }
              .testTag("preset_${preset.id}"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(14.dp)
                  .clip(CircleShape)
                  .background(Color(preset.previewColor))
                  .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape),
            )
            Text(
              text = preset.label,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = if (presetSelected) FontWeight.SemiBold else FontWeight.Medium,
            )
          }
        }
      }
    }

    Text(
      text = stringResource(R.string.player_button_style_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      PlayerButtonStyleMode.entries.forEach { mode ->
        FilterChip(
          selected = effectiveStyleMode == mode,
          onClick = {
            appearancePreferences.playerButtonStyleMode.set(mode)
            when (mode) {
              PlayerButtonStyleMode.Glass -> {
                appearancePreferences.hidePlayerButtonsBackground.set(false)
                appearancePreferences.playerButtonFillAlpha.set(0.60f)
                appearancePreferences.playerButtonBorderEnabled.set(true)
              }
              PlayerButtonStyleMode.Filled -> {
                appearancePreferences.hidePlayerButtonsBackground.set(false)
                appearancePreferences.playerButtonFillAlpha.set(0.90f)
                appearancePreferences.playerButtonBorderEnabled.set(false)
              }
              PlayerButtonStyleMode.Outline -> {
                appearancePreferences.hidePlayerButtonsBackground.set(false)
                appearancePreferences.playerButtonFillAlpha.set(0.12f)
                appearancePreferences.playerButtonBorderEnabled.set(true)
                if (borderWidth < 1.2f) {
                  appearancePreferences.playerButtonBorderWidth.set(1.5f)
                }
              }
              PlayerButtonStyleMode.Neon -> {
                appearancePreferences.hidePlayerButtonsBackground.set(false)
                appearancePreferences.playerButtonNeonEnabled.set(true)
                appearancePreferences.playerButtonBorderEnabled.set(true)
                if (fillAlpha > 0.85f || fillAlpha < 0.2f) {
                  appearancePreferences.playerButtonFillAlpha.set(0.68f)
                }
                if (borderWidth < 1.1f) {
                  appearancePreferences.playerButtonBorderWidth.set(1.3f)
                }
              }
              PlayerButtonStyleMode.Minimal -> {
                appearancePreferences.hidePlayerButtonsBackground.set(false)
                appearancePreferences.playerButtonNeonEnabled.set(false)
              }
            }
          },
          modifier = Modifier.testTag("style_chip_${mode.name.lowercase()}"),
          label = { Text(stringResource(mode.titleRes)) },
        )
      }
    }

    Text(
      text = stringResource(R.string.player_button_shape_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      PlayerButtonShape.entries.forEach { shapeOption ->
        FilterChip(
          selected = buttonShape == shapeOption,
          onClick = { appearancePreferences.playerButtonShape.set(shapeOption) },
          modifier = Modifier.testTag("shape_chip_${shapeOption.name.lowercase()}"),
          label = { Text(stringResource(shapeOption.titleRes)) },
        )
      }
    }

    SeekbarAndSliderStylePickers(
      seekbarStyle = seekbarStyle,
      sliderStyle = sliderStyle,
      onSelectSeekbar = { appearancePreferences.seekbarStyle.set(it) },
      onSelectSlider = { appearancePreferences.verticalSliderStyle.set(it) },
    )

    ColorPickerTriggerRow(
      title = stringResource(R.string.player_seekbar_color),
      selectedArgb = seekbarColorArgb,
      defaultPreviewColor = MaterialTheme.colorScheme.primary,
      testTag = "color_trigger_seekbar",
      onClick = { activeColorTarget = ColorTarget.Seekbar },
      onResetToTheme = { appearancePreferences.playerSeekbarColor.set(0L) },
    )

    Text(
      text = stringResource(R.string.player_button_icon_style_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      PlayerButtonIconStyle.entries.forEach { styleOption ->
        FilterChip(
          selected = iconStyle == styleOption,
          onClick = { appearancePreferences.playerButtonIconStyle.set(styleOption) },
          modifier = Modifier.testTag("icon_style_${styleOption.name.lowercase()}"),
          leadingIcon = {
            Icon(
              imageVector = PlayerButtonIcons.subtitles(styleOption),
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          label = { Text(stringResource(styleOption.titleRes)) },
        )
      }
    }

    Text(
      text = stringResource(R.string.player_button_icon_size_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      PlayerButtonIconSize.entries.forEach { sizeOption ->
        FilterChip(
          selected = iconSize == sizeOption,
          onClick = { appearancePreferences.playerButtonIconSize.set(sizeOption) },
          modifier = Modifier.testTag("icon_size_${sizeOption.name.lowercase()}"),
          label = { Text(stringResource(sizeOption.titleRes)) },
        )
      }
    }

    if (effectiveStyleMode != PlayerButtonStyleMode.Minimal) {
      val isNeonActive = neonEnabled || effectiveStyleMode == PlayerButtonStyleMode.Neon
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.player_button_neon_glow_enabled),
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
        )
        Switch(
          checked = isNeonActive,
          onCheckedChange = { enabled ->
            appearancePreferences.hidePlayerButtonsBackground.set(false)
            appearancePreferences.playerButtonNeonEnabled.set(enabled)
            if (!enabled && styleMode == PlayerButtonStyleMode.Neon) {
              appearancePreferences.playerButtonStyleMode.set(PlayerButtonStyleMode.Glass)
            }
          },
          modifier = Modifier.testTag("neon_glow_switch"),
        )
      }

      if (isNeonActive) {
        ColorPickerTriggerRow(
          title = stringResource(R.string.player_button_neon_color),
          selectedArgb = neonColorArgb,
          defaultPreviewColor = MaterialTheme.colorScheme.primary,
          testTag = "color_trigger_neon",
          onClick = { activeColorTarget = ColorTarget.Neon },
          onResetToTheme = { appearancePreferences.playerButtonNeonColor.set(0L) },
        )

        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.player_button_neon_intensity),
              style = MaterialTheme.typography.bodyMedium,
            )
            Text(
              text = "${(neonIntensity * 100f).roundToInt()}%",
              style = MaterialTheme.typography.labelLarge,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(
            value = neonIntensity.coerceIn(0.15f, 1f),
            onValueChange = { value ->
              onSliderDragChange(true)
              appearancePreferences.playerButtonNeonEnabled.set(true)
              appearancePreferences.playerButtonNeonIntensity.set(value)
            },
            onValueChangeFinished = { onSliderDragChange(false) },
            valueRange = 0.15f..1f,
          )
        }
      }

      ColorPickerTriggerRow(
        title = stringResource(R.string.player_button_fill_color),
        selectedArgb = fillColorArgb,
        defaultPreviewColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        testTag = "color_trigger_fill",
        onClick = { activeColorTarget = ColorTarget.Fill },
        onResetToTheme = { appearancePreferences.playerButtonFillColor.set(0L) },
      )

      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.player_button_fill_opacity),
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = "${(fillAlpha * 100f).roundToInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = fillAlpha.coerceIn(0f, 1f),
          onValueChange = { value ->
            onSliderDragChange(true)
            appearancePreferences.hidePlayerButtonsBackground.set(false)
            appearancePreferences.playerButtonFillAlpha.set(value)
          },
          onValueChangeFinished = { onSliderDragChange(false) },
          valueRange = 0f..1f,
        )
      }
    }

    ColorPickerTriggerRow(
      title = stringResource(R.string.player_button_content_color),
      selectedArgb = contentColorArgb,
      defaultPreviewColor = MaterialTheme.colorScheme.onSurface,
      testTag = "color_trigger_content",
      onClick = { activeColorTarget = ColorTarget.Content },
      onResetToTheme = { appearancePreferences.playerButtonContentColor.set(0L) },
    )

    if (effectiveStyleMode != PlayerButtonStyleMode.Minimal) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.player_button_border_enabled),
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
        )
        Switch(
          checked = borderEnabled,
          onCheckedChange = { enabled ->
            appearancePreferences.hidePlayerButtonsBackground.set(false)
            appearancePreferences.playerButtonBorderEnabled.set(enabled)
          },
        )
      }

      if (borderEnabled) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.player_button_border_width),
              style = MaterialTheme.typography.bodyMedium,
            )
            Text(
              text = String.format("%.1f dp", borderWidth),
              style = MaterialTheme.typography.labelLarge,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Slider(
            value = borderWidth.coerceIn(0.5f, 3.0f),
            onValueChange = { value ->
              onSliderDragChange(true)
              appearancePreferences.playerButtonBorderWidth.set(value)
            },
            onValueChangeFinished = { onSliderDragChange(false) },
            valueRange = 0.5f..3.0f,
          )
        }

        ColorPickerTriggerRow(
          title = stringResource(R.string.player_button_border_color),
          selectedArgb = borderColorArgb,
          defaultPreviewColor = MaterialTheme.colorScheme.outlineVariant,
          testTag = "color_trigger_border",
          onClick = { activeColorTarget = ColorTarget.Border },
          onResetToTheme = { appearancePreferences.playerButtonBorderColor.set(0L) },
        )
      }
    }
    }

    StatusOverlayCustomizationSection(
      enabled = overlayEnabled,
      position = overlayPosition,
      horizontalInset = overlayHorizontalInset,
      verticalOffset = overlayVerticalOffset,
      textAlpha = overlayTextAlpha,
      textColorArgb = overlayTextColorArgb,
      onEnabledChange = { appearancePreferences.playerStatusOverlayEnabled.set(it) },
      onPositionChange = { appearancePreferences.playerStatusOverlayPosition.set(it) },
      onHorizontalInsetChange = { appearancePreferences.playerStatusOverlayHorizontalInset.set(it) },
      onVerticalOffsetChange = { appearancePreferences.playerStatusOverlayVerticalOffset.set(it) },
      onTextAlphaChange = { appearancePreferences.playerStatusOverlayTextAlpha.set(it) },
      onSliderDragChange = onOverlaySliderDragChange,
      onPickTextColor = { activeColorTarget = ColorTarget.OverlayText },
      onResetTextColor = { appearancePreferences.playerStatusOverlayTextColor.set(0L) },
    )

    if (isCustom) {
      OutlinedButton(
        onClick = { appearancePreferences.resetButtonStyle() },
        modifier =
          Modifier
            .fillMaxWidth()
            .testTag("reset_button_style"),
      ) {
        Icon(
          imageVector = Icons.Outlined.RestartAlt,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.player_button_reset_style))
      }
    }
  }

  activeColorTarget?.let { target ->
    val (titleRes, initialArgb, fallbackColor) =
      when (target) {
        ColorTarget.Fill ->
          Triple(R.string.player_button_fill_color, fillColorArgb, MaterialTheme.colorScheme.surfaceContainerHigh)
        ColorTarget.Content ->
          Triple(R.string.player_button_content_color, contentColorArgb, MaterialTheme.colorScheme.onSurface)
        ColorTarget.Border ->
          Triple(R.string.player_button_border_color, borderColorArgb, MaterialTheme.colorScheme.primary)
        ColorTarget.Neon ->
          Triple(R.string.player_button_neon_color, neonColorArgb, MaterialTheme.colorScheme.primary)
        ColorTarget.Seekbar ->
          Triple(R.string.player_seekbar_color, seekbarColorArgb, MaterialTheme.colorScheme.primary)
        ColorTarget.OverlayText ->
          Triple(R.string.player_status_overlay_text_color, overlayTextColorArgb, Color.White)
      }

    val applyColor: (Long) -> Unit = { argb ->
      when (target) {
        ColorTarget.Fill -> {
          if (argb != 0L) appearancePreferences.hidePlayerButtonsBackground.set(false)
          appearancePreferences.playerButtonFillColor.set(argb)
        }
        ColorTarget.Content -> appearancePreferences.playerButtonContentColor.set(argb)
        ColorTarget.Border -> {
          if (argb != 0L) {
            appearancePreferences.hidePlayerButtonsBackground.set(false)
            appearancePreferences.playerButtonBorderEnabled.set(true)
          }
          appearancePreferences.playerButtonBorderColor.set(argb)
        }
        ColorTarget.Neon -> {
          if (argb != 0L) {
            appearancePreferences.hidePlayerButtonsBackground.set(false)
            appearancePreferences.playerButtonNeonEnabled.set(true)
          }
          appearancePreferences.playerButtonNeonColor.set(argb)
        }
        ColorTarget.Seekbar -> appearancePreferences.playerSeekbarColor.set(argb)
        ColorTarget.OverlayText -> appearancePreferences.playerStatusOverlayTextColor.set(argb)
      }
    }
    val originalTargetArgb = remember(target) { initialArgb }
    val initialHideBackground = remember(target) { hideBackground }
    val initialBorderEnabled = remember(target) { borderEnabled }
    val initialNeonEnabled = remember(target) { neonEnabled }

    PlayerColorWheelDialog(
      title = stringResource(titleRes),
      initialArgb = originalTargetArgb,
      themeFallbackColor = fallbackColor,
      onPreviewColor = { argb ->
        if (argb == originalTargetArgb) {
          when (target) {
            ColorTarget.Fill -> {
              appearancePreferences.hidePlayerButtonsBackground.set(initialHideBackground)
              appearancePreferences.playerButtonFillColor.set(argb)
            }
            ColorTarget.Border -> {
              appearancePreferences.hidePlayerButtonsBackground.set(initialHideBackground)
              appearancePreferences.playerButtonBorderEnabled.set(initialBorderEnabled)
              appearancePreferences.playerButtonBorderColor.set(argb)
            }
            ColorTarget.Neon -> {
              appearancePreferences.hidePlayerButtonsBackground.set(initialHideBackground)
              appearancePreferences.playerButtonNeonEnabled.set(initialNeonEnabled)
              appearancePreferences.playerButtonNeonColor.set(argb)
            }
            else -> applyColor(argb)
          }
        } else {
          applyColor(argb)
        }
      },
      onAdjustingChange = { adjusting ->
        if (target == ColorTarget.OverlayText) {
          onOverlaySliderDragChange(adjusting)
        } else {
          onSliderDragChange(adjusting)
        }
      },
      onDismiss = {
        if (target == ColorTarget.OverlayText) {
          onOverlaySliderDragChange(false)
        } else {
          onSliderDragChange(false)
        }
        activeColorTarget = null
      },
      onSelectColor = applyColor,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StatusOverlayCustomizationSection(
  enabled: Boolean,
  position: PlayerStatusOverlayPosition,
  horizontalInset: Float,
  verticalOffset: Float,
  textAlpha: Float,
  textColorArgb: Long,
  onEnabledChange: (Boolean) -> Unit,
  onPositionChange: (PlayerStatusOverlayPosition) -> Unit,
  onHorizontalInsetChange: (Float) -> Unit,
  onVerticalOffsetChange: (Float) -> Unit,
  onTextAlphaChange: (Float) -> Unit,
  onSliderDragChange: (Boolean) -> Unit,
  onPickTextColor: () -> Unit,
  onResetTextColor: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
  ) {
    Text(
      text = stringResource(R.string.player_status_overlay_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(R.string.player_status_overlay_enabled),
        style = MaterialTheme.typography.bodyMedium,
      )
      Switch(
        checked = enabled,
        onCheckedChange = onEnabledChange,
        modifier = Modifier.testTag("status_overlay_enabled_switch"),
      )
    }

    if (enabled) {
      Text(
        text = stringResource(R.string.player_status_overlay_position),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        PlayerStatusOverlayPosition.entries.forEach { pos ->
          FilterChip(
            selected = position == pos,
            onClick = { onPositionChange(pos) },
            modifier = Modifier.testTag("status_overlay_position_${pos.name.lowercase()}"),
            label = { Text(stringResource(pos.titleRes)) },
          )
        }
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.player_status_overlay_horizontal_inset),
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = "${(horizontalInset.coerceIn(0f, 0.35f) * 100f).roundToInt()}%",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = horizontalInset.coerceIn(0f, 0.35f),
          onValueChange = { value ->
            onSliderDragChange(true)
            onHorizontalInsetChange(value)
          },
          onValueChangeFinished = { onSliderDragChange(false) },
          valueRange = 0f..0.35f,
          modifier = Modifier.testTag("status_overlay_horizontal_slider"),
        )
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        val verticalPct = (verticalOffset.coerceIn(-0.10f, 0.50f) * 100f).roundToInt()
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.player_status_overlay_vertical_offset),
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = if (verticalPct > 0) "+$verticalPct%" else "$verticalPct%",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = verticalOffset.coerceIn(-0.10f, 0.50f),
          onValueChange = { value ->
            onSliderDragChange(true)
            onVerticalOffsetChange(value)
          },
          onValueChangeFinished = { onSliderDragChange(false) },
          valueRange = -0.10f..0.50f,
          modifier = Modifier.testTag("status_overlay_vertical_slider"),
        )
      }

      Column(modifier = Modifier.fillMaxWidth()) {
        val alphaPct = (textAlpha.coerceIn(0.10f, 1.0f) * 100f).roundToInt()
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.player_status_overlay_text_alpha),
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = "$alphaPct%",
            style = MaterialTheme.typography.labelLarge,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = textAlpha.coerceIn(0.10f, 1.0f),
          onValueChange = { value ->
            onSliderDragChange(true)
            onTextAlphaChange(value)
          },
          onValueChangeFinished = { onSliderDragChange(false) },
          valueRange = 0.10f..1.0f,
          modifier = Modifier.testTag("status_overlay_text_alpha_slider"),
        )
      }

      ColorPickerTriggerRow(
        title = stringResource(R.string.player_status_overlay_text_color),
        selectedArgb = textColorArgb,
        defaultPreviewColor = Color.White,
        testTag = "color_trigger_overlay_text",
        onClick = onPickTextColor,
        onResetToTheme = onResetTextColor,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeekbarAndSliderStylePickers(
  seekbarStyle: SeekbarStyle,
  sliderStyle: VerticalSliderStyle,
  onSelectSeekbar: (SeekbarStyle) -> Unit,
  onSelectSlider: (VerticalSliderStyle) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
  ) {
    Text(
      text = stringResource(R.string.player_seekbar_style_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      SeekbarStyle.entries.forEach { style ->
        FilterChip(
          selected = seekbarStyle == style,
          onClick = { onSelectSeekbar(style) },
          modifier = Modifier.testTag("seekbar_style_${style.name.lowercase()}"),
          label = { Text(stringResource(style.titleRes)) },
        )
      }
    }

    Text(
      text = stringResource(R.string.player_slider_style_section),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary,
    )
    FlowRow(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      VerticalSliderStyle.entries.forEach { style ->
        FilterChip(
          selected = sliderStyle == style,
          onClick = { onSelectSlider(style) },
          modifier = Modifier.testTag("slider_style_${style.name.lowercase()}"),
          label = { Text(stringResource(style.titleRes)) },
        )
      }
    }
  }
}

@Composable
private fun DefaultThemeSyncCard(
  defaultButtonStyle: DefaultPlayerButtonStyle,
  onSwitchToCustom: () -> Unit,
) {
  val activeTheme = LocalActiveAppTheme.current
  val isDark = LocalIsDarkTheme.current
  val themeName = stringResource(activeTheme.titleRes)
  val dayNightLabel =
    stringResource(
      if (isDark) R.string.player_button_mode_night else R.string.player_button_mode_day,
    )
  val isGlassGlow = defaultButtonStyle == DefaultPlayerButtonStyle.GlassGlow

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector =
            when {
              isGlassGlow -> Icons.Default.AutoAwesome
              isDark -> Icons.Default.DarkMode
              else -> Icons.Default.LightMode
            },
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text =
            if (isGlassGlow) {
              stringResource(R.string.player_button_default_glass_glow_title)
            } else {
              stringResource(R.string.player_button_default_card_title, themeName, dayNightLabel)
            },
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text =
          if (isGlassGlow) {
            stringResource(R.string.player_button_default_glass_glow_body)
          } else {
            stringResource(R.string.player_button_default_card_body)
          },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FilledTonalButton(
        onClick = onSwitchToCustom,
        modifier =
          Modifier
            .fillMaxWidth()
            .testTag("switch_to_custom_button"),
      ) {
        Icon(
          imageVector = Icons.Default.AutoAwesome,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.player_button_switch_to_custom))
      }
    }
  }
}

@Composable
fun PlayerButtonStylePreviewCard(
  appearancePreferences: AppearancePreferences,
  modifier: Modifier = Modifier,
) {
  val style =
    rememberPlayerButtonStyle(
      appearancePreferences = appearancePreferences,
      ignoreLocal = true,
    )
  val isDark = LocalIsDarkTheme.current
  val backdropColors =
    if (isDark) {
      listOf(Color(0xFF0E1520), Color(0xFF1A2638), Color(0xFF10141D))
    } else {
      listOf(Color(0xFF1E293B), Color(0xFF2B3A52), Color(0xFF1A2232))
    }

  CompositionLocalProvider(LocalPlayerButtonStyle provides style) {
    Box(
      modifier =
        modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(Brush.horizontalGradient(backdropColors))
          .padding(horizontal = 12.dp, vertical = 14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = style.shape,
              color = style.containerColor,
              contentColor = style.contentColor,
              border = style.border,
              modifier =
                Modifier
                  .size(40.dp)
                  .playerButtonNeonGlow(style),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = PlayerButtonIcons.backArrow(style.iconStyle),
                  contentDescription = null,
                  tint = style.contentColor,
                  modifier = Modifier.size(style.iconDp),
                )
              }
            }
            Surface(
              shape = style.shape,
              color = style.containerColor,
              contentColor = style.contentColor,
              border = style.border,
              modifier =
                Modifier
                  .height(40.dp)
                  .playerButtonNeonGlow(style),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp),
              ) {
                Text(
                  text = "HW+",
                  style = MaterialTheme.typography.bodySmall,
                  fontFamily = FontFamily.Monospace,
                  color = style.contentColor,
                )
              }
            }
            Surface(
              shape = style.shape,
              color = style.containerColor,
              contentColor = style.contentColor,
              border = style.border,
              modifier =
                Modifier
                  .height(40.dp)
                  .playerButtonNeonGlow(style),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 10.dp),
              ) {
                Icon(
                  imageVector = PlayerButtonIcons.speed(style.iconStyle),
                  contentDescription = null,
                  tint = style.accentColor,
                  modifier = Modifier.size(style.iconDp),
                )
                Text(
                  text = "1.25x",
                  style = MaterialTheme.typography.bodySmall,
                  fontFamily = FontFamily.Monospace,
                  color = style.contentColor,
                )
              }
            }
            Surface(
              shape = style.shape,
              color = style.containerColor,
              contentColor = style.contentColor,
              border = style.border,
              modifier =
                Modifier
                  .size(40.dp)
                  .playerButtonNeonGlow(style),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = PlayerButtonIcons.subtitles(style.iconStyle),
                  contentDescription = null,
                  tint = style.contentColor,
                  modifier = Modifier.size(style.iconDp),
                )
              }
            }
          }

          SeekbarContent(
            position = 62f,
            duration = 100f,
            chapters = persistentListOf(),
            isPaused = true,
            isScrubbing = false,
            seekbarStyle = style.seekbarStyle,
            activeColor = style.seekbarActiveColor,
            trackColor = style.seekbarTrackColor,
            thumbColor = style.seekbarThumbColor,
            neonEnabled = style.neonEnabled,
            neonIntensity = style.neonIntensity,
            onSeek = {},
            onSeekFinished = {},
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          )
        }

        VerticalSlider(
          value = 0.68f,
          range = 0f..1f,
          styleOverride = style.sliderStyle,
          modifier = Modifier.height(78.dp),
        )
      }
    }
  }
}
