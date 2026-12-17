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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.ui.player.PlayerButtonCustomMode
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconSize
import app.marlboroadvance.mpvex.ui.player.PlayerButtonIconStyle
import app.marlboroadvance.mpvex.ui.player.PlayerButtonShape
import app.marlboroadvance.mpvex.ui.player.PlayerButtonStyleMode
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

object PlayerButtonColorPresets {
  val fillColors =
    listOf(
      PlayerColorSwatch("Theme", 0L),
      PlayerColorSwatch("Obsidian", 0xFF0E121AL),
      PlayerColorSwatch("Midnight", 0xFF162038L),
      PlayerColorSwatch("Slate", 0xFF253042L),
      PlayerColorSwatch("Pearl", 0xFFF3F6FCL),
      PlayerColorSwatch("Emerald", 0xFF0C352AL),
      PlayerColorSwatch("Crimson", 0xFF401420L),
      PlayerColorSwatch("Amber", 0xFF3E2B0CL),
      PlayerColorSwatch("Violet", 0xFF291A47L),
      PlayerColorSwatch("Cyan", 0xFF0A3442L),
    )

  val accentColors =
    listOf(
      PlayerColorSwatch("Theme", 0L),
      PlayerColorSwatch("White", 0xFFFFFFFFL),
      PlayerColorSwatch("Cyan", 0xFF64E9FFL),
      PlayerColorSwatch("Gold", 0xFFFFD54FL),
      PlayerColorSwatch("Mint", 0xFF69F0AEL),
      PlayerColorSwatch("Coral", 0xFFFF8A80L),
      PlayerColorSwatch("Lavender", 0xFFD1B3FFL),
      PlayerColorSwatch("Ice", 0xFF90CAF9L),
      PlayerColorSwatch("Charcoal", 0xFF1A202CL),
    )

  val neonColors =
    listOf(
      PlayerColorSwatch("Theme", 0L),
      PlayerColorSwatch("Cyber Cyan", 0xFF00E5FFL),
      PlayerColorSwatch("Electric Pink", 0xFFFF4081L),
      PlayerColorSwatch("Ultraviolet", 0xFFB388FFL),
      PlayerColorSwatch("Matrix Mint", 0xFF00E676L),
      PlayerColorSwatch("Solar Amber", 0xFFFFC400L),
      PlayerColorSwatch("Crimson Pulse", 0xFFFF5252L),
      PlayerColorSwatch("Arctic White", 0xFFE8F4FFL),
    )

  val designerPresets =
    listOf(
      PlayerButtonDesignerPreset(
        id = "theme_frosted",
        label = "Theme Frosted",
        previewColor = 0xFF7C9EFFL,
        styleMode = PlayerButtonStyleMode.Glass,
        shape = PlayerButtonShape.Pill,
        iconStyle = PlayerButtonIconStyle.Rounded,
        iconSize = PlayerButtonIconSize.Balanced,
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
        iconStyle = PlayerButtonIconStyle.Outlined,
        iconSize = PlayerButtonIconSize.Balanced,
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
        iconStyle = PlayerButtonIconStyle.Filled,
        iconSize = PlayerButtonIconSize.Bold,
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
        iconStyle = PlayerButtonIconStyle.Rounded,
        iconSize = PlayerButtonIconSize.Balanced,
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
        iconStyle = PlayerButtonIconStyle.TwoTone,
        iconSize = PlayerButtonIconSize.Balanced,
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
        iconStyle = PlayerButtonIconStyle.Outlined,
        iconSize = PlayerButtonIconSize.Compact,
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
    appearancePreferences.hidePlayerButtonsBackground.set(preset.styleMode == PlayerButtonStyleMode.Minimal)
    appearancePreferences.playerButtonStyleMode.set(preset.styleMode)
    appearancePreferences.playerButtonShape.set(preset.shape)
    appearancePreferences.playerButtonIconStyle.set(preset.iconStyle)
    appearancePreferences.playerButtonIconSize.set(preset.iconSize)
    appearancePreferences.playerButtonFillColor.set(preset.fillColor)
    appearancePreferences.playerButtonFillAlpha.set(preset.fillAlpha)
    appearancePreferences.playerButtonContentColor.set(preset.contentColor)
    appearancePreferences.playerButtonBorderEnabled.set(preset.borderEnabled)
    appearancePreferences.playerButtonBorderWidth.set(preset.borderWidth)
    appearancePreferences.playerButtonBorderColor.set(preset.borderColor)
    appearancePreferences.playerButtonNeonEnabled.set(preset.neonEnabled)
    appearancePreferences.playerButtonNeonColor.set(preset.neonColor)
    appearancePreferences.playerButtonNeonIntensity.set(preset.neonIntensity)
  }
}

fun Modifier.playerButtonNeonGlow(style: ResolvedPlayerButtonStyle): Modifier {
  if (!style.neonEnabled || style.isMinimal || style.neonIntensity <= 0.02f) {
    return this
  }
  val glowColor = style.neonColor
  val intensity = style.neonIntensity.coerceIn(0.1f, 1f)
  val isCapsule = style.isCapsule
  val cornerDp = style.cornerDp
  return this.drawBehind {
    val baseRadius = if (isCapsule) size.minDimension / 2f else cornerDp.toPx()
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

  val isDark = LocalIsDarkTheme.current
  val colorScheme = MaterialTheme.colorScheme

  val isCustom = customMode == PlayerButtonCustomMode.Custom

  if (!isCustom) {
    val defaultShape = remember { RoundedCornerShape(50) }
    val defaultContainer =
      if (hideBackground) {
        Color.Transparent
      } else if (isDark) {
        lerp(colorScheme.surfaceContainer, colorScheme.primary, 0.14f).copy(alpha = 0.62f)
      } else {
        lerp(colorScheme.surfaceContainerHigh, colorScheme.primary, 0.10f).copy(alpha = 0.80f)
      }

    val defaultContent =
      overrideContentColor
        ?: if (hideBackground) {
          controlColor
        } else if (isDark) {
          lerp(colorScheme.onSurface, colorScheme.primary, 0.08f)
        } else {
          lerp(colorScheme.onSurface, colorScheme.primary, 0.12f)
        }

    val defaultBorder =
      if (hideBackground) {
        null
      } else {
        val borderTint =
          if (isDark) {
            lerp(colorScheme.outlineVariant, colorScheme.primary, 0.34f).copy(alpha = 0.42f)
          } else {
            lerp(colorScheme.outlineVariant, colorScheme.primary, 0.28f).copy(alpha = 0.36f)
          }
        BorderStroke(0.9.dp, borderTint)
      }

    return remember(
      defaultShape,
      defaultContainer,
      defaultContent,
      colorScheme.primary,
      defaultBorder,
      hideBackground,
    ) {
      ResolvedPlayerButtonStyle(
        customMode = PlayerButtonCustomMode.Default,
        shape = defaultShape,
        isCapsule = true,
        cornerDp = 24.dp,
        containerColor = defaultContainer,
        contentColor = defaultContent,
        accentColor = colorScheme.primary,
        border = defaultBorder,
        iconStyle = PlayerButtonIconStyle.Rounded,
        iconDp = 20.dp,
        neonEnabled = false,
        neonColor = colorScheme.primary,
        neonIntensity = 0f,
        isMinimal = hideBackground,
      )
    }
  }

  val isMinimal = hideBackground || styleMode == PlayerButtonStyleMode.Minimal
  val (shape, isCapsule, cornerDp) =
    remember(buttonShape) {
      when (buttonShape) {
        PlayerButtonShape.Pill -> Triple(RoundedCornerShape(50), true, 24.dp)
        PlayerButtonShape.Squircle -> Triple(RoundedCornerShape(14.dp), false, 14.dp)
        PlayerButtonShape.Rounded -> Triple(RoundedCornerShape(9.dp), false, 9.dp)
        PlayerButtonShape.Square -> Triple(RoundedCornerShape(4.dp), false, 4.dp)
      }
    }

  val iconDp =
    when (iconSizePref) {
      PlayerButtonIconSize.Compact -> 18.dp
      PlayerButtonIconSize.Balanced -> 20.dp
      PlayerButtonIconSize.Bold -> 23.dp
    }

  val resolvedNeonEnabled = !isMinimal && (neonEnabledPref || styleMode == PlayerButtonStyleMode.Neon)
  val resolvedNeonColor =
    if (neonColorArgb != 0L) {
      Color(neonColorArgb)
    } else {
      lerp(colorScheme.primary, Color(0xFF00E5FF), if (isDark) 0.18f else 0.10f)
    }
  val resolvedNeonIntensity = neonIntensityPref.coerceIn(0.15f, 1f)

  val themeAdaptiveSurface =
    if (isDark) {
      lerp(colorScheme.surfaceContainer, colorScheme.primary, 0.15f)
    } else {
      lerp(colorScheme.surfaceContainerHigh, colorScheme.primary, 0.10f)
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
        lerp(colorScheme.onSurface, colorScheme.primary, 0.08f)
      }

  val resolvedAccentColor =
    if (resolvedNeonEnabled) {
      resolvedNeonColor
    } else if (contentColorArgb != 0L) {
      Color(contentColorArgb)
    } else {
      colorScheme.primary
    }

  val resolvedBorder =
    if (isMinimal || (!borderEnabled && !resolvedNeonEnabled) || borderWidth <= 0.05f) {
      null
    } else {
      val baseBorder =
        if (borderColorArgb != 0L) {
          Color(borderColorArgb)
        } else if (resolvedNeonEnabled) {
          lerp(resolvedNeonColor, Color.White, 0.25f).copy(alpha = (0.55f + 0.40f * resolvedNeonIntensity).coerceAtMost(0.95f))
        } else {
          lerp(colorScheme.outlineVariant, colorScheme.primary, 0.30f).copy(alpha = 0.45f)
        }
      BorderStroke(borderWidth.coerceIn(0.5f, 3.5f).dp, baseBorder)
    }

  return remember(
    shape,
    isCapsule,
    cornerDp,
    resolvedContainerColor,
    resolvedContentColor,
    resolvedAccentColor,
    resolvedBorder,
    iconStylePref,
    iconDp,
    resolvedNeonEnabled,
    resolvedNeonColor,
    resolvedNeonIntensity,
    isMinimal,
  ) {
    ResolvedPlayerButtonStyle(
      customMode = PlayerButtonCustomMode.Custom,
      shape = shape,
      isCapsule = isCapsule,
      cornerDp = cornerDp,
      containerColor = resolvedContainerColor,
      contentColor = resolvedContentColor,
      accentColor = resolvedAccentColor,
      border = resolvedBorder,
      iconStyle = iconStylePref,
      iconDp = iconDp,
      neonEnabled = resolvedNeonEnabled,
      neonColor = resolvedNeonColor,
      neonIntensity = resolvedNeonIntensity,
      isMinimal = isMinimal,
    )
  }
}
