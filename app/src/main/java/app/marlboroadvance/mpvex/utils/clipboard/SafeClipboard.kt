package app.marlboroadvance.mpvex.utils.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast

object SafeClipboard {
  private const val MAX_CLIPBOARD_CHARS = 120_000
  private const val RETRY_CLIPBOARD_CHARS = 32_000

  fun copyText(
    context: Context,
    label: String,
    text: String,
    preserveTail: Boolean = false,
    toastMessage: String? = null,
  ): Boolean {
    val clipboard =
      runCatching {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
      }.getOrNull() ?: return false

    val candidates =
      listOf(
        truncate(text, MAX_CLIPBOARD_CHARS, preserveTail),
        truncate(text, RETRY_CLIPBOARD_CHARS, preserveTail),
      )

    for (candidate in candidates) {
      val succeeded =
        runCatching {
          clipboard.setPrimaryClip(ClipData.newPlainText(label, candidate))
          true
        }.getOrDefault(false)

      if (succeeded) {
        if (!toastMessage.isNullOrBlank()) {
          runCatching {
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
          }
        }
        return true
      }
    }

    runCatching {
      Toast.makeText(context, "Unable to copy oversized text to clipboard", Toast.LENGTH_SHORT).show()
    }
    return false
  }

  internal fun truncate(
    text: String,
    maxChars: Int,
    preserveTail: Boolean,
  ): String {
    if (text.length <= maxChars) return text
    val marker = "\n...[truncated]...\n"
    val budget = (maxChars - marker.length).coerceAtLeast(0)
    return if (preserveTail) {
      marker + text.takeLast(budget)
    } else {
      text.take(budget) + marker
    }
  }
}
