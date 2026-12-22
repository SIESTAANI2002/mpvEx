package app.marlboroadvance.mpvex.ui.player.controls.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeDown
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.ui.player.VerticalSliderStyle
import app.marlboroadvance.mpvex.ui.theme.spacing
import kotlin.math.roundToInt

fun percentage(
  value: Float,
  range: ClosedFloatingPointRange<Float>,
): Float = ((value - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)

fun percentage(
  value: Int,
  range: ClosedRange<Int>,
): Float = ((value - range.start - 0f) / (range.endInclusive - range.start)).coerceIn(0f, 1f)

@Composable
fun VerticalSlider(
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  modifier: Modifier = Modifier,
  overflowValue: Float? = null,
  overflowRange: ClosedFloatingPointRange<Float>? = null,
  styleOverride: VerticalSliderStyle? = null,
) {
  val coercedValue = value.coerceIn(range)
  val targetFraction by animateFloatAsState(percentage(coercedValue, range), label = "vsliderheight")
  val overflowFraction by animateFloatAsState(
    if (overflowRange != null && overflowValue != null) percentage(overflowValue, overflowRange) else 0f,
    label = "vslideroverflowheight",
  )

  val buttonStyle = LocalPlayerButtonStyle.current
  val effectiveStyle = styleOverride ?: buttonStyle?.sliderStyle ?: VerticalSliderStyle.Classic
  val trackColor = buttonStyle?.sliderTrackColor ?: MaterialTheme.colorScheme.background
  val fillColor = buttonStyle?.sliderFillColor ?: MaterialTheme.colorScheme.tertiary
  val boostColor = buttonStyle?.sliderBoostColor ?: MaterialTheme.colorScheme.errorContainer
  val borderColor = buttonStyle?.sliderBorder?.brush

  StyledVerticalMeter(
    fraction = targetFraction,
    overflowFraction = if (overflowRange != null && overflowValue != null) overflowFraction else null,
    style = effectiveStyle,
    trackColor = trackColor,
    fillColor = fillColor,
    boostColor = boostColor,
    neonEnabled = (buttonStyle?.neonEnabled == true) || effectiveStyle == VerticalSliderStyle.NeonGlow,
    neonIntensity = (buttonStyle?.neonIntensity ?: 0.7f).coerceAtLeast(if (effectiveStyle == VerticalSliderStyle.NeonGlow) 0.75f else 0.4f),
    modifier = modifier,
  )
}

@Composable
fun VerticalSlider(
  value: Int,
  range: ClosedRange<Int>,
  modifier: Modifier = Modifier,
  overflowValue: Int? = null,
  overflowRange: ClosedRange<Int>? = null,
  styleOverride: VerticalSliderStyle? = null,
) {
  val coercedValue = value.coerceIn(range)
  val targetFraction by animateFloatAsState(percentage(coercedValue, range), label = "vsliderheight")
  val overflowFraction by animateFloatAsState(
    if (overflowRange != null && overflowValue != null) percentage(overflowValue, overflowRange) else 0f,
    label = "vslideroverflowheight",
  )

  val buttonStyle = LocalPlayerButtonStyle.current
  val effectiveStyle = styleOverride ?: buttonStyle?.sliderStyle ?: VerticalSliderStyle.Classic
  val trackColor = buttonStyle?.sliderTrackColor ?: MaterialTheme.colorScheme.background
  val fillColor = buttonStyle?.sliderFillColor ?: MaterialTheme.colorScheme.tertiary
  val boostColor = buttonStyle?.sliderBoostColor ?: MaterialTheme.colorScheme.errorContainer

  StyledVerticalMeter(
    fraction = targetFraction,
    overflowFraction = if (overflowRange != null && overflowValue != null) overflowFraction else null,
    style = effectiveStyle,
    trackColor = trackColor,
    fillColor = fillColor,
    boostColor = boostColor,
    neonEnabled = (buttonStyle?.neonEnabled == true) || effectiveStyle == VerticalSliderStyle.NeonGlow,
    neonIntensity = (buttonStyle?.neonIntensity ?: 0.7f).coerceAtLeast(if (effectiveStyle == VerticalSliderStyle.NeonGlow) 0.75f else 0.4f),
    modifier = modifier,
  )
}

@Composable
private fun StyledVerticalMeter(
  fraction: Float,
  overflowFraction: Float?,
  style: VerticalSliderStyle,
  trackColor: Color,
  fillColor: Color,
  boostColor: Color,
  neonEnabled: Boolean,
  neonIntensity: Float,
  modifier: Modifier = Modifier,
) {
  when (style) {
    VerticalSliderStyle.Classic -> {
      Box(
        modifier =
          modifier
            .height(120.dp)
            .aspectRatio(0.2f)
            .clip(RoundedCornerShape(16.dp))
            .background(trackColor)
            .border(
              width = 1.dp,
              color = fillColor.copy(alpha = 0.28f),
              shape = RoundedCornerShape(16.dp),
            ),
        contentAlignment = Alignment.BottomCenter,
      ) {
        Box(
          Modifier
            .fillMaxWidth()
            .fillMaxHeight(fraction)
            .background(fillColor),
        )
        if (overflowFraction != null && overflowFraction > 0.005f) {
          Box(
            Modifier
              .fillMaxWidth()
              .fillMaxHeight(overflowFraction)
              .background(boostColor),
          )
        }
      }
    }

    VerticalSliderStyle.SleekPill -> {
      Box(
        modifier =
          modifier
            .height(128.dp)
            .width(12.dp)
            .clip(CircleShape)
            .background(trackColor),
        contentAlignment = Alignment.BottomCenter,
      ) {
        Box(
          Modifier
            .fillMaxWidth()
            .fillMaxHeight(fraction)
            .clip(CircleShape)
            .background(fillColor),
        )
        if (overflowFraction != null && overflowFraction > 0.005f) {
          Box(
            Modifier
              .fillMaxWidth()
              .fillMaxHeight(overflowFraction)
              .clip(CircleShape)
              .background(boostColor),
          )
        }
      }
    }

    VerticalSliderStyle.Segmented -> {
      Canvas(
        modifier =
          modifier
            .height(124.dp)
            .width(26.dp),
      ) {
        val segments = 10
        val gap = 4.dp.toPx()
        val segHeight = ((size.height - gap * (segments - 1)) / segments).coerceAtLeast(2f)
        val activeSegments = (fraction * segments)
        val boostSegments = (overflowFraction ?: 0f) * segments
        val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

        for (i in 0 until segments) {
          val indexFromBottom = i
          val top = size.height - ((indexFromBottom + 1) * segHeight + indexFromBottom * gap)
          val color =
            when {
              overflowFraction != null && indexFromBottom < boostSegments -> boostColor
              indexFromBottom < activeSegments -> fillColor
              else -> trackColor
            }
          drawRoundRect(
            color = color,
            topLeft = Offset(0f, top),
            size = Size(size.width, segHeight),
            cornerRadius = radius,
          )
        }
      }
    }

    VerticalSliderStyle.Minimal -> {
      Box(
        modifier =
          modifier
            .height(124.dp)
            .width(6.dp)
            .clip(CircleShape)
            .background(trackColor),
        contentAlignment = Alignment.BottomCenter,
      ) {
        Box(
          Modifier
            .fillMaxWidth()
            .fillMaxHeight(fraction)
            .clip(CircleShape)
            .background(fillColor),
        )
        if (overflowFraction != null && overflowFraction > 0.005f) {
          Box(
            Modifier
              .fillMaxWidth()
              .fillMaxHeight(overflowFraction)
              .clip(CircleShape)
              .background(boostColor),
          )
        }
      }
    }

    VerticalSliderStyle.NeonGlow -> {
      Canvas(
        modifier =
          modifier
            .height(124.dp)
            .width(16.dp),
      ) {
        val radius = CornerRadius(size.width / 2f, size.width / 2f)
        drawRoundRect(
          color = trackColor,
          size = size,
          cornerRadius = radius,
        )
        val fillH = size.height * fraction
        if (fillH > 1f) {
          val top = size.height - fillH
          val effectiveIntensity = if (neonEnabled) neonIntensity else 0.7f
          drawRoundRect(
            color = fillColor.copy(alpha = 0.25f * effectiveIntensity),
            topLeft = Offset(-3.dp.toPx(), (top - 2.dp.toPx()).coerceAtLeast(0f)),
            size = Size(size.width + 6.dp.toPx(), (fillH + 4.dp.toPx()).coerceAtMost(size.height)),
            cornerRadius = radius,
          )
          drawRoundRect(
            color = fillColor,
            topLeft = Offset(0f, top),
            size = Size(size.width, fillH),
            cornerRadius = radius,
          )
          val coreW = size.width * 0.34f
          drawRoundRect(
            color = lerp(fillColor, Color.White, 0.55f),
            topLeft = Offset((size.width - coreW) / 2f, top + 2.dp.toPx()),
            size = Size(coreW, (fillH - 4.dp.toPx()).coerceAtLeast(1f)),
            cornerRadius = CornerRadius(coreW / 2f, coreW / 2f),
          )
        }
        if (overflowFraction != null && overflowFraction > 0.005f) {
          val boostH = size.height * overflowFraction
          drawRoundRect(
            color = boostColor,
            topLeft = Offset(0f, size.height - boostH),
            size = Size(size.width, boostH),
            cornerRadius = radius,
          )
        }
      }
    }
  }
}

@Composable
private fun ThemedSliderCardContainer(
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  content: @Composable (VerticalSliderStyle) -> Unit,
) {
  val buttonStyle = LocalPlayerButtonStyle.current
  val sliderStyle = buttonStyle?.sliderStyle ?: VerticalSliderStyle.Classic
  val containerColor =
    buttonStyle?.sliderContainerColor ?: MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f)
  val contentColor = buttonStyle?.sliderContentColor ?: MaterialTheme.colorScheme.onSurface
  val fillColor = buttonStyle?.sliderFillColor ?: MaterialTheme.colorScheme.primary
  val border =
    when (sliderStyle) {
      VerticalSliderStyle.Minimal -> null
      VerticalSliderStyle.NeonGlow ->
        BorderStroke(
          1.2.dp,
          lerp(fillColor, Color.White, 0.25f).copy(alpha = 0.78f),
        )
      else -> buttonStyle?.sliderBorder ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    }

  val cardShape =
    when (sliderStyle) {
      VerticalSliderStyle.SleekPill -> RoundedCornerShape(28.dp)
      VerticalSliderStyle.Minimal -> RoundedCornerShape(16.dp)
      else -> RoundedCornerShape(20.dp)
    }

  val neonModifier =
    if (sliderStyle == VerticalSliderStyle.NeonGlow || buttonStyle?.neonEnabled == true) {
      val glowColor = if (buttonStyle?.neonEnabled == true) buttonStyle.neonColor else fillColor
      val intensity = if (buttonStyle?.neonEnabled == true) buttonStyle.neonIntensity else 0.75f
      Modifier.drawBehind {
        val radius = if (sliderStyle == VerticalSliderStyle.SleekPill) 28.dp.toPx() else 20.dp.toPx()
        val spread = 3.5.dp.toPx()
        drawRoundRect(
          color = glowColor.copy(alpha = 0.22f * intensity),
          topLeft = Offset(-spread, -spread),
          size = Size(size.width + spread * 2f, size.height + spread * 2f),
          cornerRadius = CornerRadius(radius + spread, radius + spread),
          style = Stroke(width = 3.dp.toPx()),
        )
      }
    } else {
      Modifier
    }

  Surface(
    modifier = modifier.then(neonModifier),
    shape = cardShape,
    color = if (sliderStyle == VerticalSliderStyle.Minimal) Color.Black.copy(alpha = 0.36f) else containerColor,
    contentColor = if (sliderStyle == VerticalSliderStyle.Minimal) Color.White else contentColor,
    tonalElevation = 0.dp,
    shadowElevation = 0.dp,
    border = border,
  ) {
    Column(
      modifier =
        Modifier.padding(
          horizontal = if (sliderStyle == VerticalSliderStyle.SleekPill || sliderStyle == VerticalSliderStyle.Minimal) 10.dp else 12.dp,
          vertical = 14.dp,
        ),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.smaller),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        fontFamily = FontFamily.Monospace,
        fontWeight = if (sliderStyle == VerticalSliderStyle.Minimal || sliderStyle == VerticalSliderStyle.NeonGlow) FontWeight.SemiBold else FontWeight.Medium,
        textAlign = TextAlign.Center,
      )
      content(sliderStyle)
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint =
          if (sliderStyle == VerticalSliderStyle.NeonGlow) {
            fillColor
          } else if (sliderStyle == VerticalSliderStyle.Minimal) {
            Color.White
          } else {
            contentColor
          },
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun BrightnessSlider(
  brightness: Float,
  range: ClosedFloatingPointRange<Float>,
  modifier: Modifier = Modifier,
) {
  val coercedBrightness = brightness.coerceIn(range)
  val icon =
    when (percentage(coercedBrightness, range)) {
      in 0f..0.3f -> Icons.Default.BrightnessLow
      in 0.3f..0.6f -> Icons.Default.BrightnessMedium
      in 0.6f..1f -> Icons.Default.BrightnessHigh
      else -> Icons.Default.BrightnessMedium
    }

  ThemedSliderCardContainer(
    label = (coercedBrightness * 100).toInt().toString(),
    icon = icon,
    modifier = modifier,
  ) { style ->
    VerticalSlider(
      value = coercedBrightness,
      range = range,
      styleOverride = style,
    )
  }
}

@Composable
fun VolumeSlider(
  volume: Int,
  mpvVolume: Int,
  range: ClosedRange<Int>,
  boostRange: ClosedRange<Int>?,
  modifier: Modifier = Modifier,
  displayAsPercentage: Boolean = false,
) {
  val percentage = (percentage(volume, range) * 100).roundToInt()
  val boostVolume = mpvVolume - 100
  val icon =
    when (percentage) {
      0 -> Icons.AutoMirrored.Default.VolumeOff
      in 0..30 -> Icons.AutoMirrored.Default.VolumeMute
      in 30..60 -> Icons.AutoMirrored.Default.VolumeDown
      in 60..100 -> Icons.AutoMirrored.Default.VolumeUp
      else -> Icons.AutoMirrored.Default.VolumeOff
    }

  ThemedSliderCardContainer(
    label = getVolumeSliderText(volume, mpvVolume, boostVolume, percentage, displayAsPercentage),
    icon = icon,
    modifier = modifier,
  ) { style ->
    VerticalSlider(
      value = if (displayAsPercentage) percentage else volume,
      range = if (displayAsPercentage) 0..100 else range,
      overflowValue = boostVolume,
      overflowRange = boostRange,
      styleOverride = style,
    )
  }
}

val getVolumeSliderText: @Composable (Int, Int, Int, Int, Boolean) -> String =
  { volume, mpvVolume, boostVolume, percentage, displayAsPercentage ->
    when {
      mpvVolume == 100 ->
        if (displayAsPercentage) {
          "$percentage"
        } else {
          "$volume"
        }

      mpvVolume > 100 -> {
        if (displayAsPercentage) {
          "${percentage + boostVolume}"
        } else {
          stringResource(R.string.volume_slider_absolute_value, volume + boostVolume)
        }
      }

      mpvVolume < 100 -> {
        if (displayAsPercentage) {
          "${percentage + boostVolume}"
        } else {
          stringResource(R.string.volume_slider_absolute_value, volume + boostVolume)
        }
      }

      else -> {
        if (displayAsPercentage) {
          "$percentage"
        } else {
          "$volume"
        }
      }
    }
  }
