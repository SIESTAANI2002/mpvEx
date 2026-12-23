package app.marlboroadvance.mpvex.domain.smartlibrary

import app.marlboroadvance.mpvex.database.entities.PlaybackStateEntity
import app.marlboroadvance.mpvex.domain.smartlibrary.model.NetworkStreamItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryCategory
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryEntry
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySortOption
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartMediaType
import app.marlboroadvance.mpvex.preferences.MediaLayoutMode
import app.marlboroadvance.mpvex.preferences.SmartLibraryPreferences
import app.marlboroadvance.mpvex.preferences.preference.Preference
import app.marlboroadvance.mpvex.preferences.preference.PreferenceStore
import app.marlboroadvance.mpvex.preferences.preference.getEnum
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartLibraryClassifierTest {

  private fun input(
    id: Long,
    displayName: String,
    path: String,
    durationMs: Long = 5_400_000L,
    dateAdded: Long = 1_700_000_000L,
    dateModified: Long = dateAdded,
    bucketDisplayName: String = "",
    resolution: String = "1080p",
  ): SmartMediaInput = SmartMediaInput(
    id = id,
    title = displayName.substringBeforeLast('.'),
    displayName = displayName,
    path = path,
    durationMs = durationMs,
    durationFormatted = if (durationMs > 0L) "${durationMs / 60_000L}m" else "0s",
    dateAddedSeconds = dateAdded,
    dateModifiedSeconds = dateModified,
    bucketDisplayName = bucketDisplayName,
    resolution = resolution,
    video = null,
  )

  private fun playback(
    title: String,
    lastPositionSec: Int,
    timeRemainingSec: Int,
    hasBeenWatched: Boolean = false,
  ): PlaybackStateEntity = PlaybackStateEntity(
    mediaTitle = title,
    lastPosition = lastPositionSec,
    playbackSpeed = 1.0,
    sid = -1,
    subDelay = 0,
    subSpeed = 1.0,
    aid = -1,
    audioDelay = 0,
    timeRemaining = timeRemainingSec,
    hasBeenWatched = hasBeenWatched,
  )

  @Test
  fun `classifies movies, tv shows, anime, anime movies, and casual videos locally`() {
    val inputs = listOf(
      input(
        id = 1L,
        displayName = "Inception.2010.1080p.BluRay.x264.mkv",
        path = "/storage/emulated/0/Movies/Inception.2010.1080p.BluRay.x264.mkv",
        durationMs = 8_880_000L,
      ),
      input(
        id = 2L,
        displayName = "Severance.S01E01.Good.News.About.Hell.1080p.WEB-DL.mkv",
        path = "/storage/emulated/0/TV Shows/Severance/Season 1/Severance.S01E01.Good.News.About.Hell.1080p.WEB-DL.mkv",
        durationMs = 3_420_000L,
      ),
      input(
        id = 3L,
        displayName = "[SubsPlease] Frieren - 08 (1080p) [ABC123].mkv",
        path = "/storage/emulated/0/Download/[SubsPlease] Frieren - 08 (1080p) [ABC123].mkv",
        durationMs = 1_440_000L,
      ),
      input(
        id = 4L,
        displayName = "01.mkv",
        path = "/storage/emulated/0/Anime/Vinland Saga/Season 2/01.mkv",
        durationMs = 1_440_000L,
      ),
      input(
        id = 5L,
        displayName = "Spirited Away (2001) [Anime].mkv",
        path = "/storage/emulated/0/Anime/Movies/Spirited Away (2001) [Anime].mkv",
        durationMs = 7_500_000L,
      ),
      input(
        id = 6L,
        displayName = "VID_20250512_183045.mp4",
        path = "/storage/emulated/0/DCIM/Camera/VID_20250512_183045.mp4",
        durationMs = 45_000L,
      ),
    )

    val snapshot = SmartLibraryClassifier.buildSnapshotFromInputs(
      inputs = inputs,
      playbackSnapshots = emptyMap(),
      streamHistory = emptyList(),
    )

    val movies = snapshot.entriesForCategory(SmartLibraryCategory.MOVIES)
    val tv = snapshot.entriesForCategory(SmartLibraryCategory.TV_SHOWS)
    val anime = snapshot.entriesForCategory(SmartLibraryCategory.ANIME)
    val all = snapshot.entriesForCategory(SmartLibraryCategory.ALL)

    assertEquals(1, movies.size)
    assertEquals("Inception", movies.first().title)
    assertEquals(2010, movies.first().year)

    assertEquals(1, tv.size)
    assertTrue(tv.first() is SmartLibraryEntry.SeriesEntry)
    assertEquals("Severance", tv.first().title)

    assertEquals(3, anime.size)
    assertTrue(anime.any { it.title == "Frieren" && it is SmartLibraryEntry.SeriesEntry })
    assertTrue(anime.any { it.title == "Vinland Saga" && it is SmartLibraryEntry.SeriesEntry })
    val spirited = anime.first { it.title == "Spirited Away" }
    assertTrue(spirited is SmartLibraryEntry.StandaloneEntry)
    assertEquals(2001, spirited.year)

    // Unclassified camera clip stays visible in All, hidden from specific typed tabs
    assertEquals(6, all.size)
    val casualClip = all.first { it.mediaType == SmartMediaType.VIDEO }
    assertEquals("VID 20250512 183045", casualClip.title)
  }

  @Test
  fun `deduplicates identical paths and groups multi-season series with accurate resume episode`() {
    val ep1Name = "The.Last.of.Us.S01E01.mkv"
    val ep2Name = "The.Last.of.Us.S01E02.mkv"
    val ep3Name = "The.Last.of.Us.S02E01.mkv"

    val inputs = listOf(
      input(
        id = 10L,
        displayName = ep1Name,
        path = "/storage/emulated/0/TV/The Last of Us/Season 1/$ep1Name",
        durationMs = 3_600_000L,
        dateAdded = 100L,
      ),
      // Duplicate path entry should be collapsed
      input(
        id = 10L,
        displayName = ep1Name,
        path = "/storage/emulated/0/TV/The Last of Us/Season 1/$ep1Name",
        durationMs = 3_600_000L,
        dateAdded = 100L,
      ),
      input(
        id = 11L,
        displayName = ep2Name,
        path = "/storage/emulated/0/TV/The Last of Us/Season 1/$ep2Name",
        durationMs = 3_300_000L,
        dateAdded = 200L,
      ),
      input(
        id = 12L,
        displayName = ep3Name,
        path = "/storage/emulated/0/TV/The Last of Us/Season 2/$ep3Name",
        durationMs = 3_000_000L,
        dateAdded = 300L,
      ),
    )

    val playbackMap = mapOf(
      ep1Name to VideoPlaybackSnapshot(
        playbackState = playback(ep1Name, lastPositionSec = 3550, timeRemainingSec = 50, hasBeenWatched = true),
        lastPlayedTimestamp = 5_000L,
      ),
      ep2Name to VideoPlaybackSnapshot(
        playbackState = playback(ep2Name, lastPositionSec = 1100, timeRemainingSec = 2200, hasBeenWatched = false),
        lastPlayedTimestamp = 6_000L,
      ),
    )

    val snapshot = SmartLibraryClassifier.buildSnapshotFromInputs(
      inputs = inputs,
      playbackSnapshots = playbackMap,
      streamHistory = emptyList(),
    )

    assertEquals(3, snapshot.totalVideoCount)
    assertEquals(1, snapshot.allEntries.size)

    val series = snapshot.allEntries.first() as SmartLibraryEntry.SeriesEntry
    assertEquals("The Last of Us", series.title)
    assertEquals(2, series.seasonCount)
    assertEquals(3, series.episodeCount)
    assertEquals(1, series.watchedCount)
    assertEquals("S01 · E02", series.resumeEpisode.episodeLabel)
    assertFalse(series.isWatched)
    assertEquals(series, snapshot.seriesById[series.seriesId])

    // When ep2 becomes watched, resume should advance to S02E01
    val advancedPlayback = playbackMap + (
      ep2Name to VideoPlaybackSnapshot(
        playbackState = playback(ep2Name, lastPositionSec = 3280, timeRemainingSec = 20, hasBeenWatched = true),
        lastPlayedTimestamp = 7_000L,
      )
    )
    val updatedSnapshot = SmartLibraryClassifier.buildSnapshotFromInputs(
      inputs = inputs,
      playbackSnapshots = advancedPlayback,
      streamHistory = emptyList(),
    )
    val updatedSeries = updatedSnapshot.allEntries.first() as SmartLibraryEntry.SeriesEntry
    assertEquals("S02 · E01", updatedSeries.resumeEpisode.episodeLabel)
    assertEquals(2, updatedSeries.watchedCount)
  }

  @Test
  fun `filters continue watching cleanly and ranks top 10 recently added in hero carousel`() {
    val movieActive = "Dune.Part.Two.2024.1080p.WEB-DL.mkv"
    val movieWatched = "Interstellar.2014.1080p.BluRay.mkv"
    val movieJustStarted = "Blade.Runner.2049.2017.1080p.BluRay.mkv"
    val epResumable = "[Erai-raws] Solo Leveling - 04 [1080p].mkv"
    val movieBriefTap = "Inception.2010.1080p.BluRay.mkv"

    val inputs = listOf(
      input(1L, movieActive, "/Movies/$movieActive", durationMs = 9_960_000L, dateAdded = 100L),
      input(2L, movieWatched, "/Movies/$movieWatched", durationMs = 10_000_000L, dateAdded = 400L),
      input(3L, movieJustStarted, "/Movies/$movieJustStarted", durationMs = 9_800_000L, dateAdded = 300L),
      input(4L, epResumable, "/Anime/$epResumable", durationMs = 1_440_000L, dateAdded = 200L),
      input(5L, "Oppenheimer.2023.BluRay.mkv", "/Movies/Oppenheimer.2023.BluRay.mkv", durationMs = 10_800_000L, dateAdded = 500L),
      input(6L, "Arrival.2016.BluRay.mkv", "/Movies/Arrival.2016.BluRay.mkv", durationMs = 6_960_000L, dateAdded = 600L),
      input(7L, "VID_20260101_120000.mp4", "/DCIM/Camera/VID_20260101_120000.mp4", durationMs = 30_000L, dateAdded = 700L),
      input(8L, "Heat.1995.BluRay.mkv", "/Movies/Heat.1995.BluRay.mkv", durationMs = 10_200_000L, dateAdded = 800L),
      input(9L, "Tenet.2020.BluRay.mkv", "/Movies/Tenet.2020.BluRay.mkv", durationMs = 9_000_000L, dateAdded = 900L),
      input(10L, "Memento.2000.BluRay.mkv", "/Movies/Memento.2000.BluRay.mkv", durationMs = 6_780_000L, dateAdded = 1_000L),
      input(11L, "Dunkirk.2017.BluRay.mkv", "/Movies/Dunkirk.2017.BluRay.mkv", durationMs = 6_360_000L, dateAdded = 1_100L),
      input(12L, "Prestige.2006.BluRay.mkv", "/Movies/Prestige.2006.BluRay.mkv", durationMs = 7_800_000L, dateAdded = 1_200L),
      input(13L, movieBriefTap, "/Movies/$movieBriefTap", durationMs = 8_880_000L, dateAdded = 50L),
    )

    val snapshots = mapOf(
      movieActive to VideoPlaybackSnapshot(playback(movieActive, lastPositionSec = 3000, timeRemainingSec = 6960), lastPlayedTimestamp = 9_000L),
      movieWatched to VideoPlaybackSnapshot(playback(movieWatched, lastPositionSec = 9900, timeRemainingSec = 100, hasBeenWatched = true), lastPlayedTimestamp = 12_000L),
      movieJustStarted to VideoPlaybackSnapshot(playback(movieJustStarted, lastPositionSec = 20, timeRemainingSec = 9780), lastPlayedTimestamp = 8_000L),
      movieBriefTap to VideoPlaybackSnapshot(playback(movieBriefTap, lastPositionSec = 3, timeRemainingSec = 8877), lastPlayedTimestamp = 7_000L),
      epResumable to VideoPlaybackSnapshot(playback(epResumable, lastPositionSec = 600, timeRemainingSec = 840), lastPlayedTimestamp = 11_000L),
    )

    val snapshot = SmartLibraryClassifier.buildSnapshotFromInputs(
      inputs = inputs,
      playbackSnapshots = snapshots,
      streamHistory = emptyList(),
    )

    // epResumable (newest), movieActive, and movieJustStarted (20s >= 5s) qualify;
    // movieWatched (completed) and movieBriefTap (3s < 5s) are excluded.
    assertEquals(3, snapshot.continueWatching.size)
    assertEquals("Solo Leveling", snapshot.continueWatching[0].title)
    assertNotNull(snapshot.continueWatching[0].seriesId)
    assertEquals("S01 · E04", snapshot.continueWatching[0].subtitleLabel)
    assertEquals("Dune Part Two", snapshot.continueWatching[1].title)
    assertNull(snapshot.continueWatching[1].seriesId)
    assertEquals("Blade Runner 2049", snapshot.continueWatching[2].title)
    assertNull(snapshot.continueWatching[2].seriesId)

    // Hero carousel holds up to 10 most recently added items in descending date order
    assertEquals(10, snapshot.heroItems.size)
    assertEquals("Prestige", snapshot.heroItems[0].title)
    assertEquals("Dunkirk", snapshot.heroItems[1].title)
    assertEquals("Blade Runner 2049", snapshot.heroItems[9].title)
    assertFalse(snapshot.heroItems[0].isResume)
  }

  @Test
  fun `all seven sort options handle present and missing year or duration without errors`() {
    val entries = listOf(
      SmartLibraryEntry.StandaloneEntry(
        stableKey = "a",
        title = "Zebra Clip",
        mediaType = SmartMediaType.VIDEO,
        year = null,
        durationMs = 0L,
        dateAddedSeconds = 500L,
        dateModifiedSeconds = 500L,
        progressPercentage = null,
        timeRemainingSeconds = null,
        isWatched = false,
        lastPlayedTimestamp = null,
      ),
      SmartLibraryEntry.StandaloneEntry(
        stableKey = "b",
        title = "Alpha Classic",
        mediaType = SmartMediaType.MOVIE,
        year = 1994,
        durationMs = 8_520_000L,
        dateAddedSeconds = 100L,
        dateModifiedSeconds = 100L,
        progressPercentage = null,
        timeRemainingSeconds = null,
        isWatched = false,
        lastPlayedTimestamp = null,
      ),
      SmartLibraryEntry.StandaloneEntry(
        stableKey = "c",
        title = "Middle Feature",
        mediaType = SmartMediaType.MOVIE,
        year = 2024,
        durationMs = 5_400_000L,
        dateAddedSeconds = 300L,
        dateModifiedSeconds = 300L,
        progressPercentage = null,
        timeRemainingSeconds = null,
        isWatched = false,
        lastPlayedTimestamp = null,
      ),
    )

    assertEquals(
      listOf("Zebra Clip", "Middle Feature", "Alpha Classic"),
      SmartLibraryClassifier.sortEntries(entries, SmartLibrarySortOption.RECENTLY_ADDED).map { it.title },
    )
    assertEquals(
      listOf("Alpha Classic", "Middle Feature", "Zebra Clip"),
      SmartLibraryClassifier.sortEntries(entries, SmartLibrarySortOption.TITLE_ASC).map { it.title },
    )
    assertEquals(
      listOf("Zebra Clip", "Middle Feature", "Alpha Classic"),
      SmartLibraryClassifier.sortEntries(entries, SmartLibrarySortOption.TITLE_DESC).map { it.title },
    )
    assertEquals(
      listOf("Middle Feature", "Alpha Classic", "Zebra Clip"),
      SmartLibraryClassifier.sortEntries(entries, SmartLibrarySortOption.YEAR_NEWEST).map { it.title },
    )
    assertEquals(
      listOf("Alpha Classic", "Middle Feature", "Zebra Clip"),
      SmartLibraryClassifier.sortEntries(entries, SmartLibrarySortOption.YEAR_OLDEST).map { it.title },
    )
    assertEquals(
      listOf("Alpha Classic", "Middle Feature", "Zebra Clip"),
      SmartLibraryClassifier.sortEntries(entries, SmartLibrarySortOption.DURATION_LONGEST).map { it.title },
    )
    assertEquals(
      listOf("Middle Feature", "Alpha Classic", "Zebra Clip"),
      SmartLibraryClassifier.sortEntries(entries, SmartLibrarySortOption.DURATION_SHORTEST).map { it.title },
    )
  }

  @Test
  fun `search matches movies, series, episode titles, anime, videos, and streams`() {
    val inputs = listOf(
      input(1L, "Star.Wars.Rogue.One.2016.1080p.mkv", "/Movies/Star.Wars.Rogue.One.2016.1080p.mkv"),
      input(2L, "Andor.S01E03.Reckoning.mkv", "/TV Shows/Andor/Season 1/Andor.S01E03.Reckoning.mkv", durationMs = 2_400_000L),
      input(3L, "[SubsPlease] Starlight - 02.mkv", "/Anime/[SubsPlease] Starlight - 02.mkv", durationMs = 1_440_000L),
      input(4L, "VID_2025_stargazing.mp4", "/DCIM/Camera/VID_2025_stargazing.mp4", durationMs = 60_000L),
    )
    val streams = listOf(
      NetworkStreamItem(
        title = "Star Radio Stream",
        url = "https://media.example.com/star-live.m3u8",
        timestamp = 1_000L,
        hostLabel = "media.example.com",
      ),
    )

    val snapshot = SmartLibraryClassifier.buildSnapshotFromInputs(
      inputs = inputs,
      playbackSnapshots = emptyMap(),
      streamHistory = streams,
    )

    val starResults = SmartLibraryClassifier.search(snapshot, "star")
    assertEquals(1, starResults.movies.size)
    assertEquals(1, starResults.anime.size)
    assertEquals(1, starResults.videos.size)
    assertEquals(1, starResults.streams.size)
    assertEquals(0, starResults.series.size)

    // Matching by episode title ("Reckoning") finds the TV series
    val episodeTitleResults = SmartLibraryClassifier.search(snapshot, "reckoning")
    assertEquals(1, episodeTitleResults.series.size)
    assertEquals("Andor", episodeTitleResults.series.first().title)

    // Clearing/blank query returns empty search results cleanly
    val cleared = SmartLibraryClassifier.search(snapshot, "   ")
    assertTrue(cleared.isEmpty)
    assertEquals("", cleared.query)
  }

  @Test
  fun `smart library preferences remain independent from home browser layout preferences`() {
    val store = InMemoryPreferenceStore()
    val smartPrefs = SmartLibraryPreferences(store)
    val homeLayoutPref = store.getEnum("media_layout_mode", MediaLayoutMode.LIST)

    assertEquals(MediaLayoutMode.GRID, smartPrefs.layoutMode.get())
    assertEquals(SmartLibrarySortOption.RECENTLY_ADDED, smartPrefs.sortOption.get())
    assertEquals(MediaLayoutMode.LIST, homeLayoutPref.get())

    smartPrefs.layoutMode.set(MediaLayoutMode.LIST)
    smartPrefs.sortOption.set(SmartLibrarySortOption.YEAR_NEWEST)

    assertEquals(MediaLayoutMode.LIST, smartPrefs.layoutMode.get())
    assertEquals(SmartLibrarySortOption.YEAR_NEWEST, smartPrefs.sortOption.get())

    // Changing home layout mode back to GRID must not alter Smart Library preferences
    homeLayoutPref.set(MediaLayoutMode.GRID)
    assertEquals(MediaLayoutMode.LIST, smartPrefs.layoutMode.get())
    assertEquals(SmartLibrarySortOption.YEAR_NEWEST, smartPrefs.sortOption.get())
  }

  private class InMemoryPreferenceStore : PreferenceStore {
    private val map = mutableMapOf<String, Any?>()

    override fun getString(key: String, defaultValue: String): Preference<String> = InMemoryPref(key, defaultValue)

    override fun getLong(key: String, defaultValue: Long): Preference<Long> = InMemoryPref(key, defaultValue)

    override fun getInt(key: String, defaultValue: Int): Preference<Int> = InMemoryPref(key, defaultValue)

    override fun getFloat(key: String, defaultValue: Float): Preference<Float> = InMemoryPref(key, defaultValue)

    override fun getBoolean(key: String, defaultValue: Boolean): Preference<Boolean> = InMemoryPref(key, defaultValue)

    override fun getStringSet(key: String, defaultValue: Set<String>): Preference<Set<String>> =
      InMemoryPref(key, defaultValue)

    override fun <T> getObject(
      key: String,
      defaultValue: T,
      serializer: (T) -> String,
      deserializer: (String) -> T,
    ): Preference<T> =
      object : Preference<T> {
        private val state = MutableStateFlow(get())

        override fun key(): String = key

        override fun get(): T {
          val raw = map[key] as? String ?: return defaultValue
          return deserializer(raw)
        }

        override fun set(value: T) {
          map[key] = serializer(value)
          state.value = value
        }

        override fun isSet(): Boolean = map.containsKey(key)

        override fun delete() {
          map.remove(key)
          state.value = defaultValue
        }

        override fun defaultValue(): T = defaultValue

        override fun changes(): Flow<T> = state

        override fun stateIn(scope: CoroutineScope): StateFlow<T> = state
      }

    override fun getAll(): Map<String, *> = map.toMap()

    private inner class InMemoryPref<T>(
      private val key: String,
      private val defaultValue: T,
    ) : Preference<T> {
      private val state = MutableStateFlow(defaultValue)

      override fun key(): String = key

      @Suppress("UNCHECKED_CAST")
      override fun get(): T = (map[key] as? T) ?: defaultValue

      override fun set(value: T) {
        map[key] = value
        state.value = value
      }

      override fun isSet(): Boolean = map.containsKey(key)

      override fun delete() {
        map.remove(key)
        state.value = defaultValue
      }

      override fun defaultValue(): T = defaultValue

      override fun changes(): Flow<T> = state

      override fun stateIn(scope: CoroutineScope): StateFlow<T> = state
    }
  }
}
