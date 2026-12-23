package app.marlboroadvance.mpvex.ui.player.controls.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Battery2Bar
import androidx.compose.material.icons.rounded.Battery4Bar
import androidx.compose.material.icons.rounded.Battery6Bar
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.preferences.preference.collectAsState
import app.marlboroadvance.mpvex.ui.player.PlayerStatusOverlayPosition
import `is`.xyz.mpv.Utils
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Date
import kotlin.math.max
import kotlin.math.roundToInt

internal fun shouldShowStatusOverlay(
  enabled: Boolean,
  controlsShown: Boolean,
  areControlsLocked: Boolean,
  isPreviewing: Boolean = false,
): Boolean {
  val controlsShowingUnlocked = controlsShown && !areControlsLocked
  if (controlsShowingUnlocked) return true
  if (isPreviewing) return true
  return enabled
}

internal fun shouldShowVideoTimeOverlay(
  enabled: Boolean,
  controlsShown: Boolean,
  areControlsLocked: Boolean,
  isPreviewing: Boolean = false,
): Boolean = isPreviewing || (enabled && (!controlsShown || areControlsLocked))

internal fun isUsingFixedControlsSlot(
  controlsShown: Boolean,
  areControlsLocked: Boolean,
  isPreviewing: Boolean = false,
): Boolean = !isPreviewing && controlsShown && !areControlsLocked

internal fun computeOverlayVerticalMarginDp(
  availableHeightDp: Float,
  baseMarginDp: Float,
  verticalOffsetFraction: Float,
): Dp {
  val clampedOffset = verticalOffsetFraction.coerceIn(-0.10f, 0.50f)
  val maxAllowed = (availableHeightDp - 36f).coerceAtLeast(4f)
  return (baseMarginDp + availableHeightDp * clampedOffset).coerceIn(4f, maxAllowed).dp
}

internal fun computeOverlayHorizontalPaddingDp(
  availableWidthDp: Float,
  inwardInsetFraction: Float,
  baseEdgeDp: Float = 16f,
): Dp {
  val clampedInset = inwardInsetFraction.coerceIn(0f, 0.35f)
  return (baseEdgeDp + availableWidthDp * clampedInset).dp
}

internal fun resolveStatusOverlayTextAlpha(
  useFixedSlot: Boolean,
  configuredTextAlpha: Float,
): Float = if (useFixedSlot) 1.0f else configuredTextAlpha.coerceIn(0.10f, 1.0f)

internal fun resolveStatusOverlayBaseColor(
  useFixedSlot: Boolean,
  configuredTextColorArgb: Long,
): Color = if (useFixedSlot || configuredTextColorArgb == 0L) Color.White else Color(configuredTextColorArgb)

internal fun resolveFixedControlsTopMarginDp(
  measuredAnchorBottomDp: Float?,
  statusBarTopDp: Float,
  isPortrait: Boolean,
  gapDp: Float = 6f,
): Dp {
  val fallbackDp = statusBarTopDp + if (isPortrait) 108f else 68f
  val anchorDp =
    if (measuredAnchorBottomDp != null && measuredAnchorBottomDp > 0f) {
      measuredAnchorBottomDp + gapDp
    } else {
      fallbackDp
    }
  return anchorDp.coerceAtLeast(4f).dp
}

internal fun resolveFixedControlsEndPaddingDp(navEndDp: Float): Dp = (24f + navEndDp).dp

internal fun resolveFloatingQuickDockTopMarginDp(
  measuredPillBottomDp: Float?,
  measuredAnchorBottomDp: Float?,
  statusBarTopDp: Float,
  gapBelowPillDp: Float = 8f,
  fallbackPillHeightDp: Float = 28f,
): Dp {
  val pillBottom =
    if (measuredPillBottomDp != null && measuredPillBottomDp > 0f) {
      measuredPillBottomDp
    } else {
      resolveFixedControlsTopMarginDp(
        measuredAnchorBottomDp = measuredAnchorBottomDp,
        statusBarTopDp = statusBarTopDp,
        isPortrait = true,
        gapDp = 6f,
      ).value + fallbackPillHeightDp
    }
  return (pillBottom + gapBelowPillDp).coerceAtLeast(4f).dp
}

internal fun resolvePortraitPopupTopMarginDp(
  measuredPillBottomDp: Float?,
  measuredAnchorBottomDp: Float?,
  statusBarTopDp: Float,
  controlsShown: Boolean,
  gapBelowPillDp: Float = 8f,
): Dp =
  if (controlsShown) {
    resolveFloatingQuickDockTopMarginDp(
      measuredPillBottomDp = measuredPillBottomDp,
      measuredAnchorBottomDp = measuredAnchorBottomDp,
      statusBarTopDp = statusBarTopDp,
      gapBelowPillDp = gapBelowPillDp,
    )
  } else {
    (statusBarTopDp + 48f).coerceAtLeast(48f).dp
  }

internal fun formatVideoTimeProgress(
  positionSeconds: Float,
  durationSeconds: Float,
  invertDuration: Boolean = true,
): String {
  val pos = positionSeconds.roundToInt().coerceAtLeast(0)
  val dur = durationSeconds.roundToInt().coerceAtLeast(0)
  if (dur <= 0) {
    return Utils.prettyTime(pos)
  }
  return if (invertDuration) {
    val remaining = max(0, dur - pos)
    "${Utils.prettyTime(pos)} / -${Utils.prettyTime(remaining)}"
  } else {
    "${Utils.prettyTime(pos)} / ${Utils.prettyTime(dur)}"
  }
}

@Composable
fun PlayerStatusOverlay(
  positionSeconds: Float,
  durationSeconds: Float,
  invertDuration: Boolean,
  controlsShown: Boolean,
  areControlsLocked: Boolean,
  isPreviewing: Boolean,
  isPortrait: Boolean,
  showSystemStatusBar: Boolean,
  showSystemNavigationBar: Boolean,
  appearancePreferences: AppearancePreferences,
  modifier: Modifier = Modifier,
  fixedControlsAnchorBottomDp: Float? = null,
  onFixedControlsPillBottomDpChanged: (Float?) -> Unit = {},
) {
  val enabled by appearancePreferences.playerStatusOverlayEnabled.collectAsState()
  val position by appearancePreferences.playerStatusOverlayPosition.collectAsState()
  val horizontalInset by appearancePreferences.playerStatusOverlayHorizontalInset.collectAsState()
  val verticalOffset by appearancePreferences.playerStatusOverlayVerticalOffset.collectAsState()
  val textAlpha by appearancePreferences.playerStatusOverlayTextAlpha.collectAsState()
  val textColorArgb by appearancePreferences.playerStatusOverlayTextColor.collectAsState()

  val useFixedSlot =
    isUsingFixedControlsSlot(
      controlsShown = controlsShown,
      areControlsLocked = areControlsLocked,
      isPreviewing = isPreviewing,
    )
  val overlayActive =
    shouldShowStatusOverlay(
      enabled = enabled,
      controlsShown = controlsShown,
      areControlsLocked = areControlsLocked,
      isPreviewing = isPreviewing,
    )
  var latchedFixedSlot by remember { mutableStateOf(useFixedSlot) }
  if (overlayActive) {
    latchedFixedSlot = useFixedSlot
  }
  val renderFixedSlot = if (overlayActive) useFixedSlot else latchedFixedSlot
  val showLeftTime =
    shouldShowVideoTimeOverlay(
      enabled = enabled,
      controlsShown = controlsShown,
      areControlsLocked = areControlsLocked,
      isPreviewing = isPreviewing,
    )

  val context = LocalContext.current
  var batteryPct by remember { mutableIntStateOf(100) }
  var isCharging by remember { mutableStateOf(false) }

  DisposableEffect(context) {
    val updateFromIntent: (Intent?) -> Unit = { intent ->
      if (intent != null) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (level >= 0) {
          batteryPct = ((level * 100f) / scale).roundToInt().coerceIn(0, 100)
        }
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        isCharging =
          status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
      }
    }
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    updateFromIntent(context.registerReceiver(null, filter))
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(
          ctx: Context?,
          intent: Intent?,
        ) {
          updateFromIntent(intent)
        }
      }
    context.registerReceiver(receiver, filter)
    onDispose {
      runCatching { context.unregisterReceiver(receiver) }
    }
  }

  var clockText by remember(context) {
    mutableStateOf(DateFormat.getTimeFormat(context).format(Date()))
  }
  LaunchedEffect(context) {
    val formatter = DateFormat.getTimeFormat(context)
    while (isActive) {
      clockText = formatter.format(Date())
      delay(15_000L)
    }
  }

  val clampedAlpha = resolveStatusOverlayTextAlpha(useFixedSlot = renderFixedSlot, configuredTextAlpha = textAlpha)
  val baseTextColor = resolveStatusOverlayBaseColor(useFixedSlot = renderFixedSlot, configuredTextColorArgb = textColorArgb)
  val contentColor = baseTextColor.copy(alpha = baseTextColor.alpha * clampedAlpha)
  val textShadow =
    remember(clampedAlpha) {
      Shadow(
        color = Color.Black.copy(alpha = 0.85f * clampedAlpha),
        offset = Offset(0f, 1.5f),
        blurRadius = 4f,
      )
    }
  val textStyle =
    MaterialTheme.typography.labelMedium.copy(
      fontFamily = FontFamily.Monospace,
      fontWeight = FontWeight.SemiBold,
      shadow = textShadow,
    )

  val isBatteryLow = batteryPct <= 15 && !isCharging
  val batteryIcon =
    when {
      isCharging -> Icons.Rounded.BatteryChargingFull
      batteryPct >= 90 -> Icons.Rounded.BatteryFull
      batteryPct >= 60 -> Icons.Rounded.Battery6Bar
      batteryPct >= 35 -> Icons.Rounded.Battery4Bar
      batteryPct > 15 -> Icons.Rounded.Battery2Bar
      else -> Icons.Rounded.BatteryAlert
    }
  val batteryTint =
    when {
      isBatteryLow -> Color(0xFFFF6B6B).copy(alpha = clampedAlpha)
      isCharging -> Color(0xFF7CF7A6).copy(alpha = clampedAlpha)
      else -> contentColor.copy(alpha = contentColor.alpha * 0.94f)
    }

  val timeText = formatVideoTimeProgress(positionSeconds, durationSeconds, invertDuration = invertDuration)
  val statusBarTop =
    if (showSystemStatusBar || !controlsShown || areControlsLocked) {
      WindowInsets.statusBars.asPaddingValues().calculateTopPadding().value
    } else {
      0f
    }
  val navInsets = WindowInsets.navigationBars.asPaddingValues()
  val navStart = if (showSystemNavigationBar) navInsets.calculateLeftPadding(LayoutDirection.Ltr).value else 0f
  val navEnd = if (showSystemNavigationBar) navInsets.calculateRightPadding(LayoutDirection.Ltr).value else 0f
  val navBottom = if (showSystemNavigationBar) navInsets.calculateBottomPadding().value else 0f

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
  ) {
    val availableWidthDp = maxWidth.value
    val availableHeightDp = maxHeight.value

    // Permanent fixed slot directly beneath measured top bar (Portrait) or top-right buttons (Landscape),
    // aligned flush with Spacing.large (24.dp) so it never protrudes past the buttons.
    val fixedTopMarginDp =
      resolveFixedControlsTopMarginDp(
        measuredAnchorBottomDp = fixedControlsAnchorBottomDp,
        statusBarTopDp = statusBarTop,
        isPortrait = isPortrait,
        gapDp = 6f,
      )
    val fixedEndPaddingDp = resolveFixedControlsEndPaddingDp(navEnd)
    val density = LocalDensity.current
    var fixedPillHeightDp by remember { mutableStateOf<Float?>(null) }
    val fixedPillBottomDp =
      if (useFixedSlot && fixedPillHeightDp != null) {
        fixedTopMarginDp.value + fixedPillHeightDp!!
      } else {
        null
      }
    LaunchedEffect(fixedPillBottomDp) {
      onFixedControlsPillBottomDpChanged(fixedPillBottomDp)
    }

    val baseTopMarginDp = statusBarTop + 14f
    val baseBottomMarginDp = navBottom + 16f
    val dynamicVerticalMargin =
      computeOverlayVerticalMarginDp(
        availableHeightDp = availableHeightDp,
        baseMarginDp = if (position == PlayerStatusOverlayPosition.Top) baseTopMarginDp else baseBottomMarginDp,
        verticalOffsetFraction = verticalOffset,
      )
    val leftPadding = computeOverlayHorizontalPaddingDp(availableWidthDp, horizontalInset, 16f + navStart)
    val rightPadding = computeOverlayHorizontalPaddingDp(availableWidthDp, horizontalInset, 16f + navEnd)

    AnimatedVisibility(
      visible = showLeftTime,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier =
        Modifier
          .align(
            if (position == PlayerStatusOverlayPosition.Top) {
              Alignment.TopStart
            } else {
              Alignment.BottomStart
            },
          )
          .padding(
            start = leftPadding,
            top = if (position == PlayerStatusOverlayPosition.Top) dynamicVerticalMargin else 0.dp,
            bottom = if (position == PlayerStatusOverlayPosition.Bottom) dynamicVerticalMargin else 0.dp,
          )
          .testTag("player_status_overlay_left_time"),
    ) {
      Text(
        text = timeText,
        style = textStyle,
        color = contentColor,
      )
    }

    AnimatedVisibility(
      visible = overlayActive,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier =
        Modifier
          .align(
            when {
              renderFixedSlot -> Alignment.TopEnd
              position == PlayerStatusOverlayPosition.Top -> Alignment.TopEnd
              else -> Alignment.BottomEnd
            },
          )
          .padding(
            end = if (renderFixedSlot) fixedEndPaddingDp else rightPadding,
            top =
              when {
                renderFixedSlot -> fixedTopMarginDp
                position == PlayerStatusOverlayPosition.Top -> dynamicVerticalMargin
                else -> 0.dp
              },
            bottom =
              if (!renderFixedSlot && position == PlayerStatusOverlayPosition.Bottom) {
                dynamicVerticalMargin
              } else {
                0.dp
              },
          )
          .testTag("player_status_overlay"),
    ) {
      val contentRow: @Composable (Modifier) -> Unit = { rowModifier ->
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = rowModifier,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = null,
              tint = contentColor.copy(alpha = contentColor.alpha * 0.92f),
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = clockText,
              style = textStyle,
              color = contentColor,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = batteryIcon,
              contentDescription = null,
              tint = batteryTint,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "$batteryPct%",
              style = textStyle,
              color = if (isBatteryLow) batteryTint else contentColor,
            )
          }
        }
      }

      if (renderFixedSlot) {
        Surface(
          shape = CircleShape,
          color = Color(0xFF141820).copy(alpha = 0.72f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
          shadowElevation = 0.dp,
          tonalElevation = 0.dp,
          modifier =
            Modifier
              .onGloballyPositioned { coords ->
                if (coords.size.height > 0) {
                  val heightDp = with(density) { coords.size.height.toDp().value }
                  if (heightDp > 0f && fixedPillHeightDp != heightDp) {
                    fixedPillHeightDp = heightDp
                  }
                }
              }
              .testTag("player_status_overlay_pill"),
        ) {
          contentRow(Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
        }
      } else {
        contentRow(Modifier)
      }
    }
  }
}
