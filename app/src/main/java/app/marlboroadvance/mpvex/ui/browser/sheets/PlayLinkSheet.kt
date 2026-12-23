package app.marlboroadvance.mpvex.ui.browser.sheets

import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.withFrameNanos
import androidx.core.net.toUri
import app.marlboroadvance.mpvex.utils.history.RecentlyPlayedOps
import app.marlboroadvance.mpvex.utils.media.MediaUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val DEMO_STREAM_URL =
  "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4"

@Composable
fun PlayLinkSheet(
  isOpen: Boolean,
  onDismiss: () -> Unit,
  onPlayLink: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!isOpen) return

  val context = LocalContext.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val coroutineScope = rememberCoroutineScope()
  val focusRequester = remember { FocusRequester() }

  var linkInputUrl by remember { mutableStateOf("") }
  var isLinkInputUrlValid by remember { mutableStateOf(true) }
  var showHistory by remember { mutableStateOf(false) }
  var streamHistory by remember { mutableStateOf<List<String>>(emptyList()) }

  LaunchedEffect(isOpen) {
    if (isOpen) {
      linkInputUrl = ""
      isLinkInputUrlValid = true
      showHistory = false
      launch {
        withFrameNanos {}
        delay(80L)
        runCatching {
          focusRequester.requestFocus()
          keyboardController?.show()
        }
      }
      streamHistory = withContext(Dispatchers.IO) {
        runCatching {
          RecentlyPlayedOps.getRecentlyPlayed(limit = 50)
            .map { it.filePath }
            .filter { MediaUtils.isURLValid(it) && isNetworkProtocol(it) }
            .distinct()
            .take(8)
        }.getOrDefault(emptyList())
      }
    }
  }

  val handleConfirm: () -> Unit = {
    val url = linkInputUrl.trim()
    if (url.isNotBlank() && MediaUtils.isURLValid(url)) {
      coroutineScope.launch {
        val uri = url.toUri()
        val name = uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { url } ?: url
        RecentlyPlayedOps.addRecentlyPlayed(
          filePath = url,
          fileName = name,
          launchSource = "play_link",
        )
      }
      onPlayLink(url)
      onDismiss()
    }
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      modifier = modifier.fillMaxWidth(),
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surfaceContainerHigh,
      tonalElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "Play Network Stream",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          IconButton(
            onClick = { showHistory = !showHistory },
            modifier = Modifier.testTag("stream_dialog_history_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.History,
              contentDescription = "Stream history",
              tint = if (showHistory) {
                MaterialTheme.colorScheme.primary
              } else {
                MaterialTheme.colorScheme.secondary
              },
            )
          }
        }

        Text(
          text = "Enter a video stream URL (HTTP/HTTPS, HLS, RTMP, etc.) to stream directly in the player.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedTextField(
            value = linkInputUrl,
            onValueChange = { newValue ->
              linkInputUrl = newValue
              isLinkInputUrlValid = newValue.isBlank() || MediaUtils.isURLValid(newValue.trim())
            },
            modifier = Modifier
              .fillMaxWidth()
              .focusRequester(focusRequester)
              .testTag("stream_dialog_url_input"),
            shape = RoundedCornerShape(14.dp),
            placeholder = {
              Text(
                text = "https://example.com/video.mp4",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
              )
            },
            singleLine = false,
            maxLines = 3,
            isError = linkInputUrl.isNotBlank() && !isLinkInputUrlValid,
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Uri,
              imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
              onDone = { handleConfirm() },
            ),
            trailingIcon = {
              IconButton(
                onClick = {
                  val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                  val pasted = clipboard?.primaryClip
                    ?.takeIf { it.itemCount > 0 }
                    ?.getItemAt(0)
                    ?.text
                    ?.toString()
                    ?.trim()
                    .orEmpty()
                  if (pasted.isNotEmpty()) {
                    linkInputUrl = pasted
                    isLinkInputUrlValid = MediaUtils.isURLValid(pasted)
                  } else {
                    Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                  }
                },
                modifier = Modifier.testTag("stream_dialog_paste_button"),
              ) {
                Icon(
                  imageVector = Icons.Filled.ContentPaste,
                  contentDescription = "Paste URL from clipboard",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
          )

          if (linkInputUrl.isNotBlank() && !isLinkInputUrlValid) {
            Text(
              text = "Invalid stream URL protocol",
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
            )
          }
        }

        AnimatedVisibility(visible = showHistory) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
          ) {
            if (streamHistory.isEmpty()) {
              Text(
                text = "No recent stream URLs yet",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp),
              )
            } else {
              LazyColumn(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(max = 160.dp),
              ) {
                items(
                  items = streamHistory,
                  key = { it },
                ) { historyUrl ->
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .minimumInteractiveComponentSize()
                      .clickable {
                        linkInputUrl = historyUrl
                        isLinkInputUrlValid = true
                        showHistory = false
                      }
                      .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.Link,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp),
                    )
                    Text(
                      text = historyUrl,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f),
                    )
                    Icon(
                      imageVector = Icons.Filled.PlayArrow,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  if (historyUrl != streamHistory.last()) {
                    HorizontalDivider(
                      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    )
                  }
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .minimumInteractiveComponentSize()
            .clickable {
              linkInputUrl = DEMO_STREAM_URL
              isLinkInputUrlValid = true
            }
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .testTag("stream_dialog_load_demo_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.PlayCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "Load Demo",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("stream_dialog_cancel_button"),
          ) {
            Text(
              text = "Cancel",
              fontWeight = FontWeight.Medium,
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = handleConfirm,
            enabled = linkInputUrl.isNotBlank() && isLinkInputUrlValid,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.testTag("stream_dialog_play_button"),
          ) {
            Text(
              text = "Play",
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }
    }
  }
}

private fun isNetworkProtocol(url: String): Boolean =
  url.startsWith("http://", ignoreCase = true) ||
    url.startsWith("https://", ignoreCase = true) ||
    url.startsWith("rtmp://", ignoreCase = true) ||
    url.startsWith("rtsp://", ignoreCase = true) ||
    url.startsWith("udp://", ignoreCase = true)

