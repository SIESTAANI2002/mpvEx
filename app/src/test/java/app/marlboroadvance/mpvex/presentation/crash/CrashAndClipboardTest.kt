package app.marlboroadvance.mpvex.presentation.crash

import app.marlboroadvance.mpvex.utils.clipboard.SafeClipboard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashAndClipboardTest {
  @Test
  fun `TransactionTooLargeException does not trigger false database crash indicator`() {
    val stackTrace =
      """
      java.lang.RuntimeException: android.os.TransactionTooLargeException: data parcel size 1548292 bytes
          at android.content.ClipboardManager.setPrimaryClip(ClipboardManager.java:180)
          at app.marlboroadvance.mpvex.ui.preferences.AboutScreen.Content(AboutScreen.kt:190)
      """.trimIndent()

    assertFalse(CrashActivity.isDatabaseCrash(stackTrace))
  }

  @Test
  fun `SQLite and Room exceptions are flagged as database crashes`() {
    val sqliteTrace =
      """
      android.database.sqlite.SQLiteDatabaseCorruptException: database disk image is malformed
          at androidx.room.RoomSQLiteQuery.execute(RoomSQLiteQuery.kt:55)
      """.trimIndent()

    assertTrue(CrashActivity.isDatabaseCrash(sqliteTrace))
  }

  @Test
  fun `SafeClipboard truncate respects cap and preserveTail`() {
    val text = "HEAD-" + "x".repeat(500) + "-TAIL"
    val truncatedHead = SafeClipboard.truncate(text, maxChars = 100, preserveTail = false)
    val truncatedTail = SafeClipboard.truncate(text, maxChars = 100, preserveTail = true)

    assertTrue(truncatedHead.length <= 100)
    assertTrue(truncatedHead.startsWith("HEAD-"))
    assertTrue(truncatedTail.length <= 100)
    assertTrue(truncatedTail.endsWith("-TAIL"))
    assertEquals("short", SafeClipboard.truncate("short", maxChars = 100, preserveTail = true))
  }
}
