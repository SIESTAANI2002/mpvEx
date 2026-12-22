package app.marlboroadvance.mpvex.ui.player.controls.components.sheets

import android.content.res.Configuration.ORIENTATION_LANDSCAPE
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.R
import app.marlboroadvance.mpvex.preferences.AppearancePreferences
import app.marlboroadvance.mpvex.presentation.components.PlayerSheet
import app.marlboroadvance.mpvex.ui.player.controls.components.PlayerButtonStyleEditorContent
import app.marlboroadvance.mpvex.ui.preferences.ControlRegion
import app.marlboroadvance.mpvex.ui.preferences.ControlRegionEditorContent
import app.marlboroadvance.mpvex.ui.preferences.regionPreference
import app.marlboroadvance.mpvex.ui.theme.spacing
import org.koin.compose.koinInject

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerCustomizerSheet(
  onDismissRequest: () -> Unit,
  modifier: Modifier = Modifier,
  onOverlaySliderPreviewChange: (Boolean) -> Unit = {},
) {
  val appearancePreferences = koinInject<AppearancePreferences>()
  val configuration = LocalConfiguration.current
  val isLandscape = configuration.orientation == ORIENTATION_LANDSCAPE
  val sheetMaxHeight = (configuration.screenHeightDp * if (isLandscape) 0.92f else 0.58f).dp
  val sheetMaxWidth =
    if (isLandscape) {
      (configuration.screenWidthDp * 0.90f).coerceAtMost(680f).dp
    } else {
      440.dp
    }

  var selectedTab by remember { mutableIntStateOf(0) }
  var isSliderDragging by remember { mutableStateOf(false) }
  DisposableEffect(Unit) {
    onDispose {
      onOverlaySliderPreviewChange(false)
    }
  }
  var selectedRegion by remember(isLandscape) {
    mutableStateOf(
      if (isLandscape) ControlRegion.TOP_RIGHT else ControlRegion.PORTRAIT_BOTTOM,
    )
  }

  PlayerSheet(
    onDismissRequest = onDismissRequest,
    modifier = modifier,
    customMaxWidth = sheetMaxWidth,
    customMaxHeight = sheetMaxHeight,
    backdropAlpha = 0.06f,
    surfaceAlpha = if (isSliderDragging) 0.30f else 1f,
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .heightIn(max = sheetMaxHeight)
          .padding(
            horizontal = MaterialTheme.spacing.medium,
            vertical = if (isLandscape) 4.dp else MaterialTheme.spacing.small,
          ),
      verticalArrangement = Arrangement.spacedBy(if (isLandscape) 2.dp else MaterialTheme.spacing.extraSmall),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(R.string.player_customizer_title),
          style = if (isLandscape) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = {
              if (selectedTab == 0) {
                appearancePreferences.resetButtonStyle()
              } else {
                regionPreference(appearancePreferences, selectedRegion).delete()
              }
            },
          ) {
            Icon(
              imageVector = Icons.Outlined.Restore,
              contentDescription =
                stringResource(
                  if (selectedTab == 0) {
                    R.string.player_button_reset_style
                  } else {
                    R.string.player_button_reset_layout
                  },
                ),
            )
          }
          IconButton(onClick = onDismissRequest) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = stringResource(R.string.generic_cancel),
            )
          }
        }
      }

      PrimaryTabRow(selectedTabIndex = selectedTab) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text(stringResource(R.string.player_customizer_tab_style)) },
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text(stringResource(R.string.player_customizer_tab_layout)) },
        )
      }

      if (selectedTab == 0) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .weight(1f, fill = false)
              .verticalScroll(rememberScrollState())
              .padding(
                top = if (isLandscape) 4.dp else MaterialTheme.spacing.small,
                bottom = MaterialTheme.spacing.small,
              ),
        ) {
          PlayerButtonStyleEditorContent(
            appearancePreferences = appearancePreferences,
            showLivePreview = false,
            onSliderDragChange = { dragging -> isSliderDragging = dragging },
            onOverlaySliderDragChange = { dragging ->
              isSliderDragging = dragging
              onOverlaySliderPreviewChange(dragging)
            },
          )
        }
      } else {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .weight(1f, fill = false),
          verticalArrangement = Arrangement.spacedBy(if (isLandscape) 2.dp else MaterialTheme.spacing.extraSmall),
        ) {
          val regionChips: @Composable () -> Unit = {
            ControlRegionChip(
              region = ControlRegion.TOP_RIGHT,
              label = stringResource(R.string.pref_layout_top_right_short),
              selected = selectedRegion == ControlRegion.TOP_RIGHT,
              onSelect = { selectedRegion = ControlRegion.TOP_RIGHT },
            )
            ControlRegionChip(
              region = ControlRegion.BOTTOM_LEFT,
              label = stringResource(R.string.pref_layout_bottom_left_short),
              selected = selectedRegion == ControlRegion.BOTTOM_LEFT,
              onSelect = { selectedRegion = ControlRegion.BOTTOM_LEFT },
            )
            ControlRegionChip(
              region = ControlRegion.BOTTOM_RIGHT,
              label = stringResource(R.string.pref_layout_bottom_right_short),
              selected = selectedRegion == ControlRegion.BOTTOM_RIGHT,
              onSelect = { selectedRegion = ControlRegion.BOTTOM_RIGHT },
            )
            ControlRegionChip(
              region = ControlRegion.PORTRAIT_BOTTOM,
              label = stringResource(R.string.pref_layout_portrait_bottom_short),
              selected = selectedRegion == ControlRegion.PORTRAIT_BOTTOM,
              onSelect = { selectedRegion = ControlRegion.PORTRAIT_BOTTOM },
            )
          }

          if (isLandscape) {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .padding(top = 2.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              regionChips()
            }
          } else {
            FlowRow(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .padding(top = MaterialTheme.spacing.extraSmall),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              regionChips()
            }
          }

          Box(
            modifier =
              Modifier
                .fillMaxWidth()
                .weight(1f),
          ) {
            ControlRegionEditorContent(
              region = selectedRegion,
              appearancePreferences = appearancePreferences,
              compact = true,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ControlRegionChip(
  region: ControlRegion,
  label: String,
  selected: Boolean,
  onSelect: () -> Unit,
) {
  FilterChip(
    selected = selected,
    onClick = onSelect,
    label = { Text(label) },
  )
}
