@file:Suppress("ktlint:standard:no-wildcard-imports")

package app.marlboroadvance.mpvex.ui.player.controls.components.panels

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.ui.player.controls.panelCardsColors
import kotlin.math.roundToInt

@Suppress("CompositionLocalAllowlist")
val LocalOnPanelSliderDrag = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

internal fun resolvePanelContentAlignment(isPortrait: Boolean): Alignment =
    if (isPortrait) Alignment.BottomCenter else Alignment.CenterEnd

internal fun resolvePanelMaxHeightFraction(isPortrait: Boolean): Float =
    if (isPortrait) 0.48f else 1f

internal fun resolvePanelDragBounds(
    freeSpacePx: Float,
    isPortrait: Boolean,
): ClosedFloatingPointRange<Float> {
    val clamped = freeSpacePx.coerceAtLeast(0f)
    return if (isPortrait) {
        (-clamped / 2f)..(clamped / 2f)
    } else {
        (-clamped)..0f
    }
}

/**
 * A draggable panel with an optional fixed header and scrollable content.
 *
 * @param modifier Modifier for the panel
 * @param header Optional composable for the fixed header that stays constant during scroll
 * @param content The scrollable content of the panel
 */
@Composable
fun DraggablePanel(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT

    var offsetX by remember(isPortrait) { mutableFloatStateOf(0f) }
    var panelWidth by remember { mutableIntStateOf(0) }
    var isSliderDragging by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { isSliderDragging = false }
    }

    val panelAlpha by animateFloatAsState(
        targetValue = if (isSliderDragging) 0.30f else 1f,
        animationSpec = tween(140),
        label = "panel_drag_alpha",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (isPortrait) {
                    Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                } else {
                    Modifier
                }
            ),
        contentAlignment = resolvePanelContentAlignment(isPortrait)
    ) {
        val density = LocalDensity.current
        val parentWidthPx = with(density) { maxWidth.toPx() }

        val freeSpace = (parentWidthPx - panelWidth).coerceAtLeast(0f)
        val dragBounds = resolvePanelDragBounds(freeSpace, isPortrait)
        val minOffset = dragBounds.start
        val maxOffset = dragBounds.endInclusive

        // In portrait, cap panel height to 48% so the video center remains clearly visible
        val panelMaxHeight = maxHeight * resolvePanelMaxHeightFraction(isPortrait)

        val colors = panelCardsColors()
        Surface(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .onSizeChanged { panelWidth = it.width }
                .widthIn(max = 380.dp)
                .heightIn(max = panelMaxHeight)
                .graphicsLayer { alpha = panelAlpha },
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.containerColor,
            contentColor = colors.contentColor,
            tonalElevation = 0.dp,
        ) {
            Column {
                 // Drag Handle & Indicator
                 Box(
                     modifier = Modifier
                         .fillMaxWidth()
                         .height(18.dp) // Good touch target size
                         .pointerInput(maxOffset, minOffset) {
                             detectDragGestures { change, dragAmount ->
                                 change.consume()
                                 val newOffset = offsetX + dragAmount.x
                                 offsetX = newOffset.coerceIn(minOffset, maxOffset)
                             }
                         },
                     contentAlignment = Alignment.Center
                 ) {
                     Box(
                         modifier = Modifier
                             .width(32.dp)
                             .height(4.dp)
                             .background(
                                 color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                 shape = RoundedCornerShape(2.dp)
                             )
                     )
                 }

                // Fixed header (if provided) - stays constant
                if (header != null) {
                    header()
                }

                // Scrollable content
                CompositionLocalProvider(
                    LocalOnPanelSliderDrag provides { dragging -> isSliderDragging = dragging },
                ) {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState())
                    ) {
                        content()
                    }
                }
            }
        }
    }
}
