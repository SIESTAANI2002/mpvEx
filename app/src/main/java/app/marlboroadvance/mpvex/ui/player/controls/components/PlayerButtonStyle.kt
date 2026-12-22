package app.marlboroadvance.mpvex.ui.player.controls.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.SeekbarStyle
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.ui.player.DefaultPlayerButtonStyle
import app.marlboroadvance.mpvex.ui.player.PlayerButtonCustomMode
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconSize
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconStyle
import app.marlboroadvance.mpvex.ui.player.PlayerButtonShape
import app.marlboroadvance.mpvex.ui.player.PlayerButtonStyleMode
import app.marlboroadvance.mpvex.ui.player.VerticalSliderStyle
import app.marlboroadvance.mpvex.ui.theme.LocalIsDarkTheme
import app.marlboroadvance.mpvex.ui.theme.controlColor
import org.koin.compose.koinInject

@Immutable
data class ResolvedPlayerButtonStyle(
  val customMode: PlayerButtonCustomMode,
  val shape: Shape,
  val isCapsule: Boolean,
  val cornerDp: Dp,
  val containerColor: Color,
  val contentColor: Color,
  val accentColor: Color,
  val border: BorderStroke?,
  val iconStyle: PlayerButtonIconStyle,
  val iconDp: Dp,
  val neonEnabled: Boolean,
  val neonColor: Color,
  val neonIntensity: Float,
  val isMinimal: Boolean,
  val seekbarStyle: SeekbarStyle,
  val seekbarActiveColor: Color,
  val seekbarTrackColor: Color,
  val seekbarThumbColor: Color,
  val sliderStyle: VerticalSliderStyle,
  val sliderContainerColor: Color,
  val sliderTrackColor: Color,
  val sliderFillColor: Color,
  val sliderBoostColor: Color,
  val sliderContentColor: Color,
  val sliderBorder: BorderStroke?,
  val glassGlowEnabled: Boolean = false,
  val glassGlowStrength: Float = 0f,
)

val LocalPlayerButtonStyle = compositionLocalOf<ResolvedPlayerButtonStyle?> { null }

@Immutable
data class PlayerColorSwatch(
  val label: String,
  val argb: Long,
)

@Immutable
data class PlayerButtonDesignerPreset(
  val id: String,
  val label: String,
  val previewColor: Long,
  val styleMode: PlayerButtonStyleMode,
  val shape: PlayerButtonShape,
  val iconStyle: PlayerButtonIconStyle,
  val iconSize: PlayerButtonIconSize,
  val seekbarStyle: SeekbarStyle,
  val sliderStyle: VerticalSliderStyle,
  val fillColor: Long,
  val fillAlpha: Float,
  val contentColor: Long,
  val borderEnabled: Boolean,
  val borderWidth: Float,
  val borderColor: Long,
  val neonEnabled: Boolean,
  val neonColor: Long,
  val neonIntensity: Float,
)

fun boostSeekbarAccent(
  primary: Color,
  isDark: Boolean,
): Color {
  val r = primary.red.coerceIn(0f, 1f)
  val g = primary.green.coerceIn(0f, 1f)
  val b = primary.blue.coerceIn(0f, 1f)
  val max = maxOf(r, g, b)
  val min = minOf(r, g, b)
  val delta = max - min
  val hue =
    when {
      delta < 0.0001f -> 0f
      max == r -> 60f * (((g - b) / delta) % 6f)
      max == g -> 60f * (((b - r) / delta) + 2f)
      else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
  val sat = if (max < 0.0001f) 0f else delta / max
  val boostedSat =
    if (sat <= 0.05f) {
      sat
    } else {
      sat.coerceIn(0.74f, 0.96f)
    }
  val boostedVal =
    if (sat <= 0.05f) {
      if (isDark) 0.95f else 0.84f
    } else if (isDark) {
      max.coerceIn(0.88f, 1.0f)
    } else {
      max.coerceIn(0.78f, 0.96f)
    }
  return Color.hsv(hue = hue, saturation = boostedSat, value = boostedVal, alpha = 1f)
}

fun resolveUnifiedAccentColor(
  neonEnabled: Boolean,
  neonColor: Color,
  contentColorArgb: Long,
  borderEnabled: Boolean,
  borderColorArgb: Long,
  fallbackPrimary: Color,
): Color {
  if (neonEnabled) return neonColor
  if (contentColorArgb != 0L) {
    val content = Color(contentColorArgb)
    val luminance = content.red * 0.299f + content.green * 0.587f + content.blue * 0.114f
    if (luminance >= 0.22f) return content
  }
  if (borderEnabled && borderColorArgb != 0L) {
    return Color(borderColorArgb)
  }
  return fallbackPrimary
}

object PlayerButtonColorPresets {
  val designerPresets =
    listOf(
      PlayerButtonDesignerPreset(
        id = "theme_frosted",
        label = "Theme Frosted",
        previewColor = 0xFF7C9EFFL,
        styleMode = PlayerButtonStyleMode.Glass,
        shape = PlayerButtonShape.Pill,
        iconStyle = PlayerButtonIconStyle.Classic,
        iconSize = PlayerButtonIconSize.Balanced,
        seekbarStyle = SeekbarStyle.Wavy,
        sliderStyle = VerticalSliderStyle.Classic,
        fillColor = 0L,
        fillAlpha = 0.62f,
        contentColor = 0L,
        borderEnabled = true,
        borderWidth = 0.9f,
        borderColor = 0L,
        neonEnabled = false,
        neonColor = 0L,
        neonIntensity = 0.55f,
      ),
      PlayerButtonDesignerPreset(
        id = "cyber_neon",
        label = "Cyber Neon",
        previewColor = 0xFF00E5FFL,
        styleMode = PlayerButtonStyleMode.Neon,
        shape = PlayerButtonShape.Squircle,
        iconStyle = PlayerButtonIconStyle.Expressive,
        iconSize = PlayerButtonIconSize.Balanced,
        seekbarStyle = SeekbarStyle.NeonGlow,
        sliderStyle = VerticalSliderStyle.NeonGlow,
        fillColor = 0xFF0E121AL,
        fillAlpha = 0.72f,
        contentColor = 0xFFE6FCFFL,
        borderEnabled = true,
        borderWidth = 1.3f,
        borderColor = 0xFF00E5FFL,
        neonEnabled = true,
        neonColor = 0xFF00E5FFL,
        neonIntensity = 0.85f,
      ),
      PlayerButtonDesignerPreset(
        id = "obsidian_gold",
        label = "Obsidian Gold",
        previewColor = 0xFFFFD54FL,
        styleMode = PlayerButtonStyleMode.Filled,
        shape = PlayerButtonShape.Pill,
        iconStyle = PlayerButtonIconStyle.Studio,
        iconSize = PlayerButtonIconSize.Bold,
        seekbarStyle = SeekbarStyle.SleekPill,
        sliderStyle = VerticalSliderStyle.Segmented,
        fillColor = 0xFF0E121AL,
        fillAlpha = 0.86f,
        contentColor = 0xFFFFD54FL,
        borderEnabled = true,
        borderWidth = 1.1f,
        borderColor = 0xFFFFC400L,
        neonEnabled = true,
        neonColor = 0xFFFFC400L,
        neonIntensity = 0.45f,
      ),
      PlayerButtonDesignerPreset(
        id = "daylight_pearl",
        label = "Daylight Pearl",
        previewColor = 0xFFF3F6FCL,
        styleMode = PlayerButtonStyleMode.Glass,
        shape = PlayerButtonShape.Squircle,
        iconStyle = PlayerButtonIconStyle.Minimal,
        iconSize = PlayerButtonIconSize.Balanced,
        seekbarStyle = SeekbarStyle.Thick,
        sliderStyle = VerticalSliderStyle.SleekPill,
        fillColor = 0xFFF3F6FCL,
        fillAlpha = 0.82f,
        contentColor = 0xFF1A202CL,
        borderEnabled = true,
        borderWidth = 1.0f,
        borderColor = 0xFF90CAF9L,
        neonEnabled = false,
        neonColor = 0L,
        neonIntensity = 0.45f,
      ),
      PlayerButtonDesignerPreset(
        id = "midnight_pulse",
        label = "Midnight Pulse",
        previewColor = 0xFFB388FFL,
        styleMode = PlayerButtonStyleMode.Neon,
        shape = PlayerButtonShape.Rounded,
        iconStyle = PlayerButtonIconStyle.Expressive,
        iconSize = PlayerButtonIconSize.Balanced,
        seekbarStyle = SeekbarStyle.Segmented,
        sliderStyle = VerticalSliderStyle.NeonGlow,
        fillColor = 0xFF162038L,
        fillAlpha = 0.74f,
        contentColor = 0xFFD1B3FFL,
        borderEnabled = true,
        borderWidth = 1.2f,
        borderColor = 0xFFB388FFL,
        neonEnabled = true,
        neonColor = 0xFFB388FFL,
        neonIntensity = 0.78f,
      ),
      PlayerButtonDesignerPreset(
        id = "stealth_minimal",
        label = "Stealth Minimal",
        previewColor = 0xFF8C96A8L,
        styleMode = PlayerButtonStyleMode.Minimal,
        shape = PlayerButtonShape.Pill,
        iconStyle = PlayerButtonIconStyle.Minimal,
        iconSize = PlayerButtonIconSize.Compact,
        seekbarStyle = SeekbarStyle.Minimal,
        sliderStyle = VerticalSliderStyle.Minimal,
        fillColor = 0L,
        fillAlpha = 0f,
        contentColor = 0xFFFFFFFFL,
        borderEnabled = false,
        borderWidth = 0.5f,
        borderColor = 0L,
        neonEnabled = false,
        neonColor = 0L,
        neonIntensity = 0.4f,
      ),
    )

  fun applyPreset(
    appearancePreferences: AppearancePreferences,
    preset: PlayerButtonDesignerPreset,
  ) {
    appearancePreferences.playerButtonCustomMode.set(PlayerButtonCustomMode.Custom)
    appearancePreferences.hidePlayerButtonsBackground.set(false)
    appearancePreferences.playerButtonStyleMode.set(preset.styleMode)
    appearancePreferences.playerButtonShape.set(preset.shape)
    appearancePreferences.playerButtonIconStyle.set(preset.iconStyle)
    appearancePreferences.playerButtonIconSize.set(preset.iconSize)
    appearancePreferences.seekbarStyle.set(preset.seekbarStyle)
    appearancePreferences.verticalSliderStyle.set(preset.sliderStyle)
    appearancePreferences.playerButtonFillColor.set(preset.fillColor)
    appearancePreferences.playerButtonFillAlpha.set(preset.fillAlpha)
    appearancePreferences.playerButtonContentColor.set(preset.contentColor)
    appearancePreferences.playerButtonBorderEnabled.set(preset.borderEnabled)
    appearancePreferences.playerButtonBorderWidth.set(preset.borderWidth)
    appearancePreferences.playerButtonBorderColor.set(preset.borderColor)
    appearancePreferences.playerButtonNeonEnabled.set(preset.neonEnabled)
    appearancePreferences.playerButtonNeonColor.set(preset.neonColor)
    appearancePreferences.playerButtonNeonIntensity.set(preset.neonIntensity)
    appearancePreferences.playerSeekbarColor.set(0L)
  }
}

fun Modifier.playerButtonNeonGlow(style: ResolvedPlayerButtonStyle): Modifier {
  val drawGlassGlow = style.glassGlowEnabled && !style.isMinimal
  val drawNeon = style.neonEnabled && !style.isMinimal && style.neonIntensity > 0.02f
  if (!drawGlassGlow && !drawNeon) {
    return this
  }
  val glowColor = style.neonColor
  val intensity = style.neonIntensity.coerceIn(0.1f, 1f)
  val glassStrength = style.glassGlowStrength.coerceIn(0f, 1f)
  val isCapsule = style.isCapsule
  val cornerDp = style.cornerDp
  return this.drawBehind {
    val baseRadius = if (isCapsule) size.minDimension / 2f else cornerDp.toPx()
    val cornerRadius = CornerRadius(baseRadius, baseRadius)

    if (drawGlassGlow) {
      drawRoundRect(
        color = Color(0xFF0A0C10).copy(alpha = 0.32f),
        cornerRadius = cornerRadius,
      )
      if (glassStrength > 0.01f) {
        val glowRadius = maxOf(size.maxDimension * 0.56f, 1f)
        drawRoundRect(
          brush =
            Brush.radialGradient(
              0.0f to Color.White.copy(alpha = 0.26f * glassStrength),
              0.42f to Color.White.copy(alpha = 0.11f * glassStrength),
              0.82f to Color.White.copy(alpha = 0.02f * glassStrength),
              1.0f to Color.Transparent,
              center = Offset(size.width / 2f, size.height / 2f),
              radius = glowRadius,
            ),
          cornerRadius = cornerRadius,
        )
      }
    }

    if (drawNeon) {
      val stroke1 = 1.5.dp.toPx()
      val stroke2 = 2.8.dp.toPx()
      val stroke3 = 4.6.dp.toPx()
      val spread1 = 0.8.dp.toPx()
      val spread2 = 2.2.dp.toPx()
      val spread3 = 4.0.dp.toPx()

      drawRoundRect(
        color = glowColor.copy(alpha = 0.08f * intensity),
        topLeft = Offset(-spread3, -spread3),
        size = Size(size.width + spread3 * 2f, size.height + spread3 * 2f),
        cornerRadius = CornerRadius(baseRadius + spread3, baseRadius + spread3),
        style = Stroke(width = stroke3),
      )
      drawRoundRect(
        color = glowColor.copy(alpha = 0.17f * intensity),
        topLeft = Offset(-spread2, -spread2),
        size = Size(size.width + spread2 * 2f, size.height + spread2 * 2f),
        cornerRadius = CornerRadius(baseRadius + spread2, baseRadius + spread2),
        style = Stroke(width = stroke2),
      )
      drawRoundRect(
        color = glowColor.copy(alpha = 0.34f * intensity),
        topLeft = Offset(-spread1, -spread1),
        size = Size(size.width + spread1 * 2f, size.height + spread1 * 2f),
        cornerRadius = CornerRadius(baseRadius + spread1, baseRadius + spread1),
        style = Stroke(width = stroke1),
      )
    }
  }
}

internal fun resolvePlayerButtonStyle(
  customMode: PlayerButtonCustomMode,
  defaultButtonStyle: DefaultPlayerButtonStyle,
  hideBackground: Boolean,
  styleMode: PlayerButtonStyleMode,
  buttonShape: PlayerButtonShape,
  iconStyle: PlayerButtonIconStyle,
  iconSize: PlayerButtonIconSize,
  neonEnabled: Boolean,
  neonColorArgb: Long,
  neonIntensity: Float,
  fillColorArgb: Long,
  fillAlpha: Float,
  contentColorArgb: Long,
  borderEnabled: Boolean,
  borderWidth: Float,
  borderColorArgb: Long,
  seekbarStyle: SeekbarStyle,
  seekbarColorArgb: Long,
  sliderStyle: VerticalSliderStyle,
  isDark: Boolean,
  primaryColor: Color,
  tertiaryColor: Color,
  errorColor: Color,
  onSurfaceColor: Color,
  outlineVariantColor: Color,
  surfaceContainerColor: Color,
  surfaceContainerHighColor: Color,
  surfaceContainerHighestColor: Color,
  surfaceContainerLowColor: Color,
  overrideContentColor: Color? = null,
): ResolvedPlayerButtonStyle {
  val isCustom = customMode == PlayerButtonCustomMode.Custom

  if (!isCustom) {
    val defaultShape = RoundedCornerShape(50)
    val isGlassGlow = defaultButtonStyle == DefaultPlayerButtonStyle.GlassGlow
    val defaultContainer =
      if (hideBackground || isGlassGlow) {
        Color.Transparent
      } else if (isDark) {
        lerp(surfaceContainerColor, primaryColor, 0.14f).copy(alpha = 0.62f)
      } else {
        lerp(surfaceContainerHighColor, primaryColor, 0.10f).copy(alpha = 0.80f)
      }

    val defaultContent =
      overrideContentColor
        ?: if (hideBackground) {
          controlColor
        } else if (isGlassGlow) {
          Color.White
        } else if (isDark) {
          lerp(onSurfaceColor, primaryColor, 0.08f)
        } else {
          lerp(onSurfaceColor, primaryColor, 0.12f)
        }

    val defaultBorder =
      if (hideBackground) {
        null
      } else if (isGlassGlow) {
        BorderStroke(0.9.dp, Color.White.copy(alpha = 0.24f))
      } else {
        val borderTint =
          if (isDark) {
            lerp(outlineVariantColor, primaryColor, 0.34f).copy(alpha = 0.42f)
          } else {
            lerp(outlineVariantColor, primaryColor, 0.28f).copy(alpha = 0.36f)
          }
        BorderStroke(0.9.dp, borderTint)
      }

    val defaultSeekbarActive = boostSeekbarAccent(primaryColor, isDark)
    val defaultSeekbarThumb = lerp(defaultSeekbarActive, Color.White, 0.22f)
    val defaultSeekbarTrack =
      lerp(Color.White.copy(alpha = 0.30f), defaultSeekbarActive.copy(alpha = 0.38f), 0.30f)
    val defaultSliderContainer =
      if (hideBackground) {
        surfaceContainerColor.copy(alpha = 0.55f)
      } else if (isGlassGlow) {
        Color(0xFF0A0C10).copy(alpha = 0.36f)
      } else {
        defaultContainer
      }
    val defaultSliderTrack =
      if (isGlassGlow) {
        Color.White.copy(alpha = 0.18f)
      } else if (isDark) {
        surfaceContainerHighestColor.copy(alpha = 0.60f)
      } else {
        surfaceContainerLowColor.copy(alpha = 0.86f)
      }
    val defaultSliderFill = lerp(defaultSeekbarActive, tertiaryColor, 0.20f)
    val glassGlowActive = isGlassGlow && !hideBackground
    val glassGlowStrength = if (glassGlowActive) 0.48f else 0f

    return ResolvedPlayerButtonStyle(
      customMode = PlayerButtonCustomMode.Default,
      shape = defaultShape,
      isCapsule = true,
      cornerDp = 24.dp,
      containerColor = defaultContainer,
      contentColor = defaultContent,
      accentColor = defaultSeekbarActive,
      border = defaultBorder,
      iconStyle = PlayerButtonIconStyle.Classic,
      iconDp = 20.dp,
      neonEnabled = false,
      neonColor = primaryColor,
      neonIntensity = 0f,
      isMinimal = hideBackground,
      seekbarStyle = seekbarStyle,
      seekbarActiveColor = defaultSeekbarActive,
      seekbarTrackColor = defaultSeekbarTrack,
      seekbarThumbColor = defaultSeekbarThumb,
      sliderStyle = sliderStyle,
      sliderContainerColor = defaultSliderContainer,
      sliderTrackColor = defaultSliderTrack,
      sliderFillColor = defaultSliderFill,
      sliderBoostColor = errorColor,
      sliderContentColor =
        when {
          isGlassGlow -> Color.White
          hideBackground -> onSurfaceColor
          else -> defaultContent
        },
      sliderBorder = defaultBorder,
      glassGlowEnabled = glassGlowActive,
      glassGlowStrength = glassGlowStrength,
    )
  }

  val isMinimal = hideBackground || styleMode == PlayerButtonStyleMode.Minimal
  val (shape, isCapsule, cornerDp) =
    when (buttonShape) {
      PlayerButtonShape.Pill -> Triple(RoundedCornerShape(50), true, 24.dp)
      PlayerButtonShape.Squircle -> Triple(RoundedCornerShape(14.dp), false, 14.dp)
      PlayerButtonShape.Rounded -> Triple(RoundedCornerShape(9.dp), false, 9.dp)
      PlayerButtonShape.Square -> Triple(RoundedCornerShape(4.dp), false, 4.dp)
    }

  val iconDp =
    when (iconSize) {
      PlayerButtonIconSize.Compact -> 18.dp
      PlayerButtonIconSize.Balanced -> 20.dp
      PlayerButtonIconSize.Bold -> 23.dp
    }

  val resolvedNeonEnabled = !isMinimal && (neonEnabled || styleMode == PlayerButtonStyleMode.Neon)
  val resolvedNeonColor =
    if (neonColorArgb != 0L) {
      Color(neonColorArgb)
    } else {
      lerp(primaryColor, Color(0xFF00E5FF), if (isDark) 0.18f else 0.10f)
    }
  val resolvedNeonIntensity = neonIntensity.coerceIn(0.15f, 1f)

  val themeAdaptiveSurface =
    if (isDark) {
      lerp(surfaceContainerColor, primaryColor, 0.15f)
    } else {
      lerp(surfaceContainerHighColor, primaryColor, 0.10f)
    }

  val resolvedContainerColor =
    if (isMinimal) {
      Color.Transparent
    } else {
      val baseFill = if (fillColorArgb != 0L) Color(fillColorArgb) else themeAdaptiveSurface
      baseFill.copy(alpha = fillAlpha.coerceIn(0f, 1f))
    }

  val resolvedContentColor =
    overrideContentColor
      ?: if (contentColorArgb != 0L) {
        Color(contentColorArgb)
      } else if (isMinimal) {
        controlColor
      } else {
        lerp(onSurfaceColor, primaryColor, 0.08f)
      }

  val resolvedAccentColor =
    resolveUnifiedAccentColor(
      neonEnabled = resolvedNeonEnabled,
      neonColor = resolvedNeonColor,
      contentColorArgb = contentColorArgb,
      borderEnabled = borderEnabled,
      borderColorArgb = borderColorArgb,
      fallbackPrimary = primaryColor,
    )

  val resolvedBorder =
    if (isMinimal || (!borderEnabled && !resolvedNeonEnabled) || borderWidth <= 0.05f) {
      null
    } else {
      val baseBorder =
        if (borderColorArgb != 0L) {
          Color(borderColorArgb)
        } else if (resolvedNeonEnabled) {
          lerp(resolvedNeonColor, Color.White, 0.25f)
            .copy(alpha = (0.55f + 0.40f * resolvedNeonIntensity).coerceAtMost(0.95f))
        } else {
          lerp(outlineVariantColor, primaryColor, 0.30f).copy(alpha = 0.45f)
        }
      BorderStroke(borderWidth.coerceIn(0.5f, 3.5f).dp, baseBorder)
    }

  val customSeekbarBase =
    if (seekbarColorArgb != 0L) Color(seekbarColorArgb) else resolvedAccentColor
  val seekbarActive = customSeekbarBase
  val seekbarThumb =
    if (seekbarColorArgb != 0L) {
      lerp(customSeekbarBase, Color.White, 0.18f)
    } else if (resolvedNeonEnabled) {
      lerp(resolvedNeonColor, Color.White, 0.28f)
    } else {
      customSeekbarBase
    }
  val seekbarTrack =
    if (isMinimal) {
      customSeekbarBase.copy(alpha = 0.26f)
    } else {
      lerp(resolvedContainerColor.copy(alpha = 1f), customSeekbarBase, 0.35f).copy(alpha = 0.32f)
    }

  val sliderContainer =
    if (isMinimal) {
      Color.Black.copy(alpha = 0.38f)
    } else {
      val solidBase = if (fillColorArgb != 0L) Color(fillColorArgb) else themeAdaptiveSurface
      solidBase.copy(alpha = fillAlpha.coerceAtLeast(0.55f).coerceAtMost(0.95f))
    }
  val sliderTrack =
    if (isMinimal) {
      Color.White.copy(alpha = 0.22f)
    } else {
      val containerLuminance =
        sliderContainer.red * 0.299f + sliderContainer.green * 0.587f + sliderContainer.blue * 0.114f
      if (containerLuminance > 0.55f) {
        lerp(sliderContainer.copy(alpha = 1f), Color.Black, 0.14f).copy(alpha = 0.65f)
      } else {
        lerp(sliderContainer.copy(alpha = 1f), Color.White, 0.14f).copy(alpha = 0.24f)
      }
    }
  val sliderFill = customSeekbarBase
  val sliderContent = if (isMinimal) Color.White else resolvedContentColor
  val sliderBorder = if (isMinimal) null else resolvedBorder

  return ResolvedPlayerButtonStyle(
    customMode = PlayerButtonCustomMode.Custom,
    shape = shape,
    isCapsule = isCapsule,
    cornerDp = cornerDp,
    containerColor = resolvedContainerColor,
    contentColor = resolvedContentColor,
    accentColor = resolvedAccentColor,
    border = resolvedBorder,
    iconStyle = iconStyle,
    iconDp = iconDp,
    neonEnabled = resolvedNeonEnabled,
    neonColor = resolvedNeonColor,
    neonIntensity = resolvedNeonIntensity,
    isMinimal = isMinimal,
    seekbarStyle = seekbarStyle,
    seekbarActiveColor = seekbarActive,
    seekbarTrackColor = seekbarTrack,
    seekbarThumbColor = seekbarThumb,
    sliderStyle = sliderStyle,
    sliderContainerColor = sliderContainer,
    sliderTrackColor = sliderTrack,
    sliderFillColor = sliderFill,
    sliderBoostColor = errorColor,
    sliderContentColor = sliderContent,
    sliderBorder = sliderBorder,
  )
}

@Composable
fun rememberPlayerButtonStyle(
  overrideContentColor: Color? = null,
  appearancePreferences: AppearancePreferences = koinInject(),
  ignoreLocal: Boolean = false,
): ResolvedPlayerButtonStyle {
  if (!ignoreLocal) {
    val localStyle = LocalPlayerButtonStyle.current
    if (localStyle != null) {
      return if (overrideContentColor == null) {
        localStyle
      } else {
        remember(localStyle, overrideContentColor) {
          localStyle.copy(contentColor = overrideContentColor)
        }
      }
    }
  }

  val customMode by appearancePreferences.playerButtonCustomMode.collectAsState()
  val defaultButtonStyle by appearancePreferences.defaultPlayerButtonStyle.collectAsState()
  val hideBackground by appearancePreferences.hidePlayerButtonsBackground.collectAsState()
  val styleMode by appearancePreferences.playerButtonStyleMode.collectAsState()
  val buttonShape by appearancePreferences.playerButtonShape.collectAsState()
  val iconStylePref by appearancePreferences.playerButtonIconStyle.collectAsState()
  val iconSizePref by appearancePreferences.playerButtonIconSize.collectAsState()
  val neonEnabledPref by appearancePreferences.playerButtonNeonEnabled.collectAsState()
  val neonColorArgb by appearancePreferences.playerButtonNeonColor.collectAsState()
  val neonIntensityPref by appearancePreferences.playerButtonNeonIntensity.collectAsState()
  val fillColorArgb by appearancePreferences.playerButtonFillColor.collectAsState()
  val fillAlpha by appearancePreferences.playerButtonFillAlpha.collectAsState()
  val contentColorArgb by appearancePreferences.playerButtonContentColor.collectAsState()
  val borderEnabled by appearancePreferences.playerButtonBorderEnabled.collectAsState()
  val borderWidth by appearancePreferences.playerButtonBorderWidth.collectAsState()
  val borderColorArgb by appearancePreferences.playerButtonBorderColor.collectAsState()
  val seekbarStylePref by appearancePreferences.seekbarStyle.collectAsState()
  val seekbarColorArgb by appearancePreferences.playerSeekbarColor.collectAsState()
  val sliderStylePref by appearancePreferences.verticalSliderStyle.collectAsState()

  val isDark = LocalIsDarkTheme.current
  val colorScheme = MaterialTheme.colorScheme

  return remember(
    customMode,
    defaultButtonStyle,
    hideBackground,
    styleMode,
    buttonShape,
    iconStylePref,
    iconSizePref,
    neonEnabledPref,
    neonColorArgb,
    neonIntensityPref,
    fillColorArgb,
    fillAlpha,
    contentColorArgb,
    borderEnabled,
    borderWidth,
    borderColorArgb,
    seekbarStylePref,
    seekbarColorArgb,
    sliderStylePref,
    isDark,
    colorScheme,
    overrideContentColor,
  ) {
    resolvePlayerButtonStyle(
      customMode = customMode,
      defaultButtonStyle = defaultButtonStyle,
      hideBackground = hideBackground,
      styleMode = styleMode,
      buttonShape = buttonShape,
      iconStyle = iconStylePref,
      iconSize = iconSizePref,
      neonEnabled = neonEnabledPref,
      neonColorArgb = neonColorArgb,
      neonIntensity = neonIntensityPref,
      fillColorArgb = fillColorArgb,
      fillAlpha = fillAlpha,
      contentColorArgb = contentColorArgb,
      borderEnabled = borderEnabled,
      borderWidth = borderWidth,
      borderColorArgb = borderColorArgb,
      seekbarStyle = seekbarStylePref,
      seekbarColorArgb = seekbarColorArgb,
      sliderStyle = sliderStylePref,
      isDark = isDark,
      primaryColor = colorScheme.primary,
      tertiaryColor = colorScheme.tertiary,
      errorColor = colorScheme.error,
      onSurfaceColor = colorScheme.onSurface,
      outlineVariantColor = colorScheme.outlineVariant,
      surfaceContainerColor = colorScheme.surfaceContainer,
      surfaceContainerHighColor = colorScheme.surfaceContainerHigh,
      surfaceContainerHighestColor = colorScheme.surfaceContainerHighest,
      surfaceContainerLowColor = colorScheme.surfaceContainerLow,
      overrideContentColor = overrideContentColor,
    )
  }
}
