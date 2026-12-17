package app.marlboroadvance.mpvex.ui.player.controls

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.marlboroadvance.mpvex.preferences.PlayerButton
import app.marlboroadvance.mpvex.preferences.PlayerButtonIcons
import app.marlboroadvance.mpvex.ui.player.Panels
import app.marlboroadvance.mpvex.ui.player.PlayerActivity
import app.marlboroadvance.mpvex.ui.player.PlayerViewModel
import app.marlboroadvance.mpvex.ui.player.Sheets
import app.marlboroadvance.mpvex.ui.player.VideoAspect
import app.marlboroadvance.mpvex.ui.player.controls.components.ControlsButton
import app.marlboroadvance.mpvex.ui.player.controls.components.ControlsGroup
import app.marlboroadvance.mpvex.ui.player.controls.components.playerButtonNeonGlow
import app.marlboroadvance.mpvex.ui.player.controls.components.rememberPlayerButtonStyle
import app.marlboroadvance.mpvex.ui.theme.spacing
import dev.vivvvek.seeker.Segment

@Composable
fun TopPlayerControlsPortrait(
  mediaTitle: String?,
  hideBackground: Boolean,
  onBackPress: () -> Unit,
  onOpenSheet: (Sheets) -> Unit,
  viewModel: PlayerViewModel,
) {
  val playlistModeEnabled = viewModel.hasPlaylistSupport()
  val clickEvent = LocalPlayerButtonsClickEvent.current
  val buttonStyle = rememberPlayerButtonStyle()

  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ControlsGroup {
        ControlsButton(
          icon = PlayerButtonIcons.backArrow(buttonStyle.iconStyle),
          onClick = onBackPress,
        )

        Box(
          modifier =
            Modifier
              .playerButtonNeonGlow(buttonStyle)
              .clip(buttonStyle.shape)
              .clickable(
                enabled = playlistModeEnabled,
                onClick = {
                  clickEvent()
                  onOpenSheet(Sheets.Playlist)
                },
              ),
        ) {
          Surface(
            shape = buttonStyle.shape,
            color = buttonStyle.containerColor,
            contentColor = buttonStyle.contentColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = buttonStyle.border,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
              modifier =
                Modifier.padding(
                  horizontal = MaterialTheme.spacing.medium,
                  vertical = MaterialTheme.spacing.small,
                ),
            ) {
              viewModel.getPlaylistInfo()?.let { playlistInfo ->
                Text(
                  text = playlistInfo,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Visible,
                  fontFamily = FontFamily.Monospace,
                  color = buttonStyle.accentColor,
                )
                Text(
                  text = Typography.bullet.toString(),
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 1,
                  color = buttonStyle.contentColor,
                  overflow = TextOverflow.Clip,
                )
              }
              Text(
                text = mediaTitle ?: "",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
                color = buttonStyle.contentColor,
                modifier = Modifier.weight(1f, fill = false),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun BottomPlayerControlsPortrait(
  buttons: List<PlayerButton>,
  chapters: List<Segment>,
  currentChapter: Int?,
  isSpeedNonOne: Boolean,
  currentZoom: Float,
  aspect: VideoAspect,
  mediaTitle: String?,
  hideBackground: Boolean,
  decoder: app.marlboroadvance.mpvex.ui.player.Decoder,
  playbackSpeed: Float,
  onBackPress: () -> Unit,
  onOpenSheet: (Sheets) -> Unit,
  onOpenPanel: (Panels) -> Unit,
  viewModel: PlayerViewModel,
  activity: PlayerActivity,
  customSkipDuration: Int = 10,
) {
  val listState = rememberLazyListState()
  val spacing = MaterialTheme.spacing
  val buttonStyle = rememberPlayerButtonStyle()
  val glowPad = if (buttonStyle.neonEnabled) 6.dp else 2.dp

  LazyRow(
    state = listState,
    modifier = Modifier
      .fillMaxWidth()
      .padding(bottom = spacing.large),
    contentPadding = PaddingValues(horizontal = glowPad, vertical = glowPad),
    horizontalArrangement = Arrangement.spacedBy(spacing.extraSmall, Alignment.CenterHorizontally),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    items(
      items = buttons,
      key = { it.name },
    ) { button ->
      RenderPlayerButton(
        button = button,
        chapters = chapters,
        currentChapter = currentChapter,
        isPortrait = true,
        isSpeedNonOne = isSpeedNonOne,
        currentZoom = currentZoom,
        aspect = aspect,
        mediaTitle = mediaTitle,
        hideBackground = hideBackground,
        onBackPress = onBackPress,
        onOpenSheet = onOpenSheet,
        onOpenPanel = onOpenPanel,
        viewModel = viewModel,
        activity = activity,
        decoder = decoder,
        playbackSpeed = playbackSpeed,
        buttonSize = 48.dp,
        customSkipDuration = customSkipDuration,
      )
    }
  }
}

