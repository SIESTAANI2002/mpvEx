package app.marlboroadvance.mpvex.ui.player.controls.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import app.marlboroadvance.mpvex.R
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class HsvColor(
  val hue: Float,
  val saturation: Float,
  val value: Float,
)

fun colorToHsv(color: Color): HsvColor {
  val r = color.red.coerceIn(0f, 1f)
  val g = color.green.coerceIn(0f, 1f)
  val b = color.blue.coerceIn(0f, 1f)
  val max = maxOf(r, g, b)
  val min = minOf(r, g, b)
  val delta = max - min

  val hue =
    when {
      delta <= 1e-5f -> 0f
      max == r -> 60f * (((g - b) / delta) % 6f)
      max == g -> 60f * (((b - r) / delta) + 2f)
      else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }

  val sat = if (max <= 1e-5f) 0f else delta / max
  return HsvColor(
    hue = hue.coerceIn(0f, 360f),
    saturation = sat.coerceIn(0f, 1f),
    value = max.coerceIn(0f, 1f),
  )
}

fun hsvToComposeColor(
  hue: Float,
  saturation: Float,
  value: Float,
): Color =
  Color.hsv(
    hue = hue.coerceIn(0f, 360f),
    saturation = saturation.coerceIn(0f, 1f),
    value = value.coerceIn(0f, 1f),
  )

fun composeAestheticColor(
  hue: Float,
  wheelSaturation: Float,
  brightness: Float,
  minimalistSoftness: Float,
  warmth: Float,
): Color {
  val effectiveSat = (wheelSaturation * (1f - minimalistSoftness * 0.72f)).coerceIn(0f, 1f)
  val liftedValue =
    (brightness + minimalistSoftness * (1f - brightness) * 0.25f).coerceIn(0.06f, 1f)
  val base = hsvToComposeColor(hue = hue, saturation = effectiveSat, value = liftedValue)
  return when {
    warmth > 0.01f -> lerp(base, Color(0xFFFFD8A8), (warmth * 0.28f).coerceIn(0f, 0.28f))
    warmth < -0.01f -> lerp(base, Color(0xFFA8D5FF), (-warmth * 0.28f).coerceIn(0f, 0.28f))
    else -> base
  }
}

fun Color.toHexRgb(): String {
  val argb = toArgb()
  return String.format("#%06X", 0xFFFFFF and argb)
}

private data class AestheticTonePreset(
  val label: String,
  val saturationScale: Float?,
  val brightness: Float,
  val softness: Float,
  val warmth: Float,
  val fixedSaturation: Float? = null,
)

private val aestheticTonePresets =
  listOf(
    AestheticTonePreset("Vibrant", null, 0.96f, 0.0f, 0.0f),
    AestheticTonePreset("Pastel", 0.52f, 0.95f, 0.55f, 0.12f),
    AestheticTonePreset("Muted Nordic", 0.45f, 0.72f, 0.65f, -0.25f),
    AestheticTonePreset("Warm Linen", 0.40f, 0.88f, 0.60f, 0.45f),
    AestheticTonePreset("Deep Ink", 0.55f, 0.26f, 0.35f, -0.15f),
    AestheticTonePreset("Monochrome", null, 0.88f, 1.0f, 0.0f, fixedSaturation = 0f),
  )

@Composable
fun ColorPickerTriggerRow(
  title: String,
  selectedArgb: Long,
  defaultPreviewColor: Color,
  testTag: String,
  onClick: () -> Unit,
  onResetToTheme: () -> Unit,
) {
  val displayColor = if (selectedArgb == 0L) defaultPreviewColor else Color(selectedArgb)
  val statusLabel =
    if (selectedArgb == 0L) {
      stringResource(R.string.player_color_theme_auto)
    } else {
      displayColor.toHexRgb()
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(displayColor)
            .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        if (selectedArgb == 0L) {
          Icon(
            imageVector = Icons.Default.Palette,
            contentDescription = null,
            tint =
              if (displayColor.red * 0.299f + displayColor.green * 0.587f + displayColor.blue * 0.114f > 0.6f) {
                Color.Black
              } else {
                Color.White
              },
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = statusLabel,
          style = MaterialTheme.typography.labelMedium,
          fontFamily = if (selectedArgb == 0L) FontFamily.Default else FontFamily.Monospace,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (selectedArgb != 0L) {
        TextButton(onClick = onResetToTheme) {
          Text(
            text = stringResource(R.string.player_color_wheel_use_theme),
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }

      Icon(
        imageVector = Icons.Default.ColorLens,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

@Composable
fun PlayerColorWheelDialog(
  title: String,
  initialArgb: Long,
  themeFallbackColor: Color,
  onDismiss: () -> Unit,
  onSelectColor: (Long) -> Unit,
  onPreviewColor: (Long) -> Unit = {},
  onAdjustingChange: (Boolean) -> Unit = {},
) {
  val originalArgb = remember(title) { initialArgb }
  val startingColor = if (originalArgb == 0L) themeFallbackColor else Color(originalArgb)
  val initialHsv = remember(originalArgb, title) { colorToHsv(startingColor) }

  var hue by remember(originalArgb, title) { mutableFloatStateOf(initialHsv.hue) }
  var wheelSaturation by remember(originalArgb, title) { mutableFloatStateOf(initialHsv.saturation) }
  var brightness by remember(originalArgb, title) { mutableFloatStateOf(initialHsv.value.coerceAtLeast(0.20f)) }
  var minimalistSoftness by remember(originalArgb, title) { mutableFloatStateOf(0f) }
  var warmth by remember(originalArgb, title) { mutableFloatStateOf(0f) }
  var hasPreviewed by remember(originalArgb, title) { mutableStateOf(false) }

  var isWheelDragging by remember { mutableStateOf(false) }
  var isSliderDragging by remember { mutableStateOf(false) }
  val isAdjusting = isWheelDragging || isSliderDragging

  val dialogAlpha by animateFloatAsState(
    targetValue = if (isAdjusting) 0.30f else 1f,
    animationSpec = tween(durationMillis = 120),
    label = "color_wheel_dialog_alpha",
  )
  val windowDimAmount by animateFloatAsState(
    targetValue = if (isAdjusting) 0f else 0.32f,
    animationSpec = tween(durationMillis = 120),
    label = "color_wheel_window_dim",
  )

  LaunchedEffect(isAdjusting) {
    onAdjustingChange(isAdjusting)
  }
  DisposableEffect(Unit) {
    onDispose {
      onAdjustingChange(false)
    }
  }

  val previewColor =
    composeAestheticColor(
      hue = hue,
      wheelSaturation = wheelSaturation,
      brightness = brightness,
      minimalistSoftness = minimalistSoftness,
      warmth = warmth,
    )

  fun emitPreview(
    nextHue: Float = hue,
    nextSat: Float = wheelSaturation,
    nextBrightness: Float = brightness,
    nextSoftness: Float = minimalistSoftness,
    nextWarmth: Float = warmth,
  ) {
    hasPreviewed = true
    val color =
      composeAestheticColor(
        hue = nextHue,
        wheelSaturation = nextSat,
        brightness = nextBrightness,
        minimalistSoftness = nextSoftness,
        warmth = nextWarmth,
      )
    onPreviewColor(color.toArgb().toLong() and 0xFFFFFFFFL)
  }

  val cancelAndRevert: () -> Unit = {
    if (hasPreviewed) {
      onPreviewColor(originalArgb)
    }
    onAdjustingChange(false)
    onDismiss()
  }

  Dialog(
    onDismissRequest = cancelAndRevert,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    val dialogView = LocalView.current
    SideEffect {
      (dialogView.parent as? DialogWindowProvider)?.window?.setDimAmount(windowDimAmount)
    }

    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 6.dp,
      modifier =
        Modifier
          .padding(horizontal = 20.dp, vertical = 16.dp)
          .widthIn(max = 360.dp)
          .fillMaxWidth()
          .heightIn(max = 620.dp)
          .graphicsLayer { alpha = dialogAlpha }
          .testTag("color_wheel_dialog_surface"),
    ) {
      Column(
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.player_color_wheel_title, title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier =
                Modifier
                  .size(24.dp)
                  .clip(CircleShape)
                  .background(previewColor)
                  .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
            )
            Text(
              text = previewColor.toHexRgb(),
              style = MaterialTheme.typography.labelLarge,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .weight(1f, fill = false)
              .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          HsvColorWheel(
            hue = hue,
            saturation = wheelSaturation,
            brightness = brightness,
            onColorChanged = { newHue, newSat ->
              hue = newHue
              wheelSaturation = newSat
              emitPreview(nextHue = newHue, nextSat = newSat)
            },
            onDragStateChange = { dragging -> isWheelDragging = dragging },
            modifier = Modifier.size(204.dp),
          )

          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = stringResource(R.string.player_color_wheel_brightness),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = "${(brightness * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Slider(
              value = brightness,
              onValueChange = { value ->
                isSliderDragging = true
                brightness = value
                emitPreview(nextBrightness = value)
              },
              onValueChangeFinished = { isSliderDragging = false },
              valueRange = 0.08f..1.0f,
              modifier = Modifier.testTag("color_wheel_brightness_slider"),
            )
          }

          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = stringResource(R.string.player_color_wheel_softness),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = "${(minimalistSoftness * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Slider(
              value = minimalistSoftness,
              onValueChange = { value ->
                isSliderDragging = true
                minimalistSoftness = value
                emitPreview(nextSoftness = value)
              },
              onValueChangeFinished = { isSliderDragging = false },
              valueRange = 0f..1f,
              modifier = Modifier.testTag("color_wheel_softness_slider"),
            )
          }

          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = stringResource(R.string.player_color_wheel_warmth),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text =
                  when {
                    warmth > 0.08f -> "+${(warmth * 100f).roundToInt()}"
                    warmth < -0.08f -> "${(warmth * 100f).roundToInt()}"
                    else -> "Neutral"
                  },
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Slider(
              value = warmth,
              onValueChange = { value ->
                isSliderDragging = true
                warmth = value
                emitPreview(nextWarmth = value)
              },
              onValueChangeFinished = { isSliderDragging = false },
              valueRange = -1f..1f,
              modifier = Modifier.testTag("color_wheel_warmth_slider"),
            )
          }

          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(R.string.player_color_wheel_tones),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              aestheticTonePresets.forEach { tone ->
                FilterChip(
                  selected = false,
                  onClick = {
                    val nextSat =
                      tone.fixedSaturation
                        ?: tone.saturationScale?.let { (wheelSaturation.coerceAtLeast(0.45f) * it).coerceIn(0f, 1f) }
                        ?: wheelSaturation
                    wheelSaturation = nextSat
                    brightness = tone.brightness
                    minimalistSoftness = tone.softness
                    warmth = tone.warmth
                    emitPreview(
                      nextSat = nextSat,
                      nextBrightness = tone.brightness,
                      nextSoftness = tone.softness,
                      nextWarmth = tone.warmth,
                    )
                  },
                  label = { Text(tone.label) },
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
              onClick = {
                onSelectColor(0L)
                onAdjustingChange(false)
                onDismiss()
              },
              modifier = Modifier.testTag("color_wheel_use_theme"),
            ) {
              Text(stringResource(R.string.player_color_wheel_use_theme))
            }
            Spacer(modifier = Modifier.width(4.dp))
            TextButton(
              onClick = cancelAndRevert,
              modifier = Modifier.testTag("color_wheel_cancel"),
            ) {
              Text(stringResource(R.string.generic_cancel))
            }
          }
          TextButton(
            onClick = {
              val argbLong = previewColor.toArgb().toLong() and 0xFFFFFFFFL
              onSelectColor(argbLong)
              onAdjustingChange(false)
              onDismiss()
            },
            modifier = Modifier.testTag("color_wheel_apply"),
          ) {
            Text(stringResource(R.string.player_color_wheel_apply))
          }
        }
      }
    }
  }
}

@Composable
private fun HsvColorWheel(
  hue: Float,
  saturation: Float,
  brightness: Float,
  onColorChanged: (Float, Float) -> Unit,
  onDragStateChange: (Boolean) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val hueColors =
    remember(brightness) {
      listOf(
        hsvToComposeColor(0f, 1f, brightness),
        hsvToComposeColor(60f, 1f, brightness),
        hsvToComposeColor(120f, 1f, brightness),
        hsvToComposeColor(180f, 1f, brightness),
        hsvToComposeColor(240f, 1f, brightness),
        hsvToComposeColor(300f, 1f, brightness),
        hsvToComposeColor(360f, 1f, brightness),
      )
    }

  fun updateFromOffset(
    offset: Offset,
    width: Int,
    height: Int,
  ) {
    val cx = width / 2f
    val cy = height / 2f
    val radius = minOf(cx, cy).coerceAtLeast(1f)
    val dx = offset.x - cx
    val dy = offset.y - cy
    val dist = hypot(dx, dy).coerceAtMost(radius)
    val angleRad = atan2(dy.toDouble(), dx.toDouble())
    val angleDeg = ((Math.toDegrees(angleRad) + 360.0) % 360.0).toFloat()
    val sat = (dist / radius).coerceIn(0f, 1f)
    onColorChanged(angleDeg, sat)
  }

  Canvas(
    modifier =
      modifier
        .clip(CircleShape)
        .pointerInput(Unit) {
          detectTapGestures { offset ->
            updateFromOffset(offset, size.width, size.height)
          }
        }.pointerInput(Unit) {
          detectDragGestures(
            onDragStart = { startOffset ->
              onDragStateChange(true)
              updateFromOffset(startOffset, size.width, size.height)
            },
            onDragEnd = { onDragStateChange(false) },
            onDragCancel = { onDragStateChange(false) },
            onDrag = { change, _ ->
              change.consume()
              updateFromOffset(change.position, size.width, size.height)
            },
          )
        },
  ) {
    val radius = size.minDimension / 2f
    val center = Offset(size.width / 2f, size.height / 2f)

    drawCircle(
      brush = Brush.sweepGradient(colors = hueColors, center = center),
      radius = radius,
      center = center,
    )
    drawCircle(
      brush =
        Brush.radialGradient(
          colors = listOf(Color(brightness, brightness, brightness), Color.Transparent),
          center = center,
          radius = radius,
        ),
      radius = radius,
      center = center,
    )

    val rad = hue * (PI / 180.0)
    val markerDist = saturation * radius
    val markerCenter =
      Offset(
        x = center.x + (cos(rad) * markerDist).toFloat(),
        y = center.y + (sin(rad) * markerDist).toFloat(),
      )
    val selectedColor = hsvToComposeColor(hue, saturation, brightness)
    drawCircle(
      color = Color.White,
      radius = 10.dp.toPx(),
      center = markerCenter,
      style = Stroke(width = 3.dp.toPx()),
    )
    drawCircle(
      color = Color.Black.copy(alpha = 0.55f),
      radius = 11.5.dp.toPx(),
      center = markerCenter,
      style = Stroke(width = 1.dp.toPx()),
    )
    drawCircle(
      color = selectedColor,
      radius = 7.dp.toPx(),
      center = markerCenter,
    )
  }
}
