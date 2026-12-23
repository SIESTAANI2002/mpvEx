package app.marlboroadvance.mpvex.domain.smartlibrary.model

import androidx.compose.runtime.Immutable
import app.marlboroadvance.mpvex.domain.media.model.Video

enum class SmartLibraryCategory(val label: String) {
  ALL("All"),
  MOVIES("Movies"),
  TV_SHOWS("TV Shows"),
  ANIME("Anime"),
}

enum class SmartMediaType(val badgeLabel: String) {
  MOVIE("Movie"),
  TV_SHOW("TV Show"),
  ANIME("Anime"),
  VIDEO("Video"),
}

enum class SmartLibrarySortOption(val label: String) {
  RECENTLY_ADDED("Recently added"),
  TITLE_ASC("Title A–Z"),
  TITLE_DESC("Title Z–A"),
  YEAR_NEWEST("Release year (newest)"),
  YEAR_OLDEST("Release year (oldest)"),
  DURATION_LONGEST("Duration (longest)"),
  DURATION_SHORTEST("Duration (shortest)"),
}

@Immutable
data class SmartEpisode(
  val video: Video? = null,
  val displayTitle: String,
  val episodeTitle: String,
  val seasonNumber: Int,
  val episodeNumber: Int?,
  val episodeLabel: String?,
  val year: Int?,
  val displayName: String = video?.displayName.orEmpty(),
  val durationFormatted: String = video?.durationFormatted.orEmpty(),
  val resolution: String = video?.resolution.orEmpty(),
  val path: String = video?.path.orEmpty(),
  val progressPercentage: Float?,
  val timeRemainingSeconds: Long?,
  val isWatched: Boolean,
  val lastPlayedTimestamp: Long?,
)

@Immutable
data class SmartSeason(
  val seasonNumber: Int,
  val label: String,
  val episodes: List<SmartEpisode>,
)

@Immutable
sealed interface SmartLibraryEntry {
  val stableKey: String
  val title: String
  val mediaType: SmartMediaType
  val year: Int?
  val durationMs: Long
  val dateAddedSeconds: Long
  val dateModifiedSeconds: Long
  val primaryVideo: Video?
  val progressPercentage: Float?
  val timeRemainingSeconds: Long?
  val isWatched: Boolean

  @Immutable
  data class StandaloneEntry(
    override val stableKey: String,
    override val title: String,
    override val mediaType: SmartMediaType,
    override val year: Int?,
    override val durationMs: Long,
    override val dateAddedSeconds: Long,
    override val dateModifiedSeconds: Long,
    override val primaryVideo: Video? = null,
    val displayName: String = primaryVideo?.displayName.orEmpty(),
    val bucketDisplayName: String = primaryVideo?.bucketDisplayName.orEmpty(),
    val durationFormatted: String = primaryVideo?.durationFormatted.orEmpty(),
    val resolution: String = primaryVideo?.resolution.orEmpty(),
    override val progressPercentage: Float?,
    override val timeRemainingSeconds: Long?,
    override val isWatched: Boolean,
    val lastPlayedTimestamp: Long?,
  ) : SmartLibraryEntry

  @Immutable
  data class SeriesEntry(
    val seriesId: String,
    override val stableKey: String,
    override val title: String,
    override val mediaType: SmartMediaType,
    override val year: Int?,
    override val durationMs: Long,
    override val dateAddedSeconds: Long,
    override val dateModifiedSeconds: Long,
    override val primaryVideo: Video? = null,
    override val progressPercentage: Float?,
    override val timeRemainingSeconds: Long?,
    override val isWatched: Boolean,
    val seasons: List<SmartSeason>,
    val episodes: List<SmartEpisode>,
    val episodeCount: Int,
    val seasonCount: Int,
    val watchedCount: Int,
    val resumeEpisode: SmartEpisode,
    val latestPlayedTimestamp: Long?,
  ) : SmartLibraryEntry
}

@Immutable
data class ContinueWatchingItem(
  val stableKey: String,
  val video: Video? = null,
  val path: String = video?.path.orEmpty(),
  val title: String,
  val mediaType: SmartMediaType,
  val subtitleLabel: String?,
  val progressPercentage: Float,
  val timeRemainingSeconds: Long,
  val lastPlayedTimestamp: Long,
  val seriesId: String?,
)

@Immutable
data class SmartHeroItem(
  val stableKey: String,
  val title: String,
  val mediaType: SmartMediaType,
  val metadataLabel: String?,
  val isResume: Boolean,
  val targetEntry: SmartLibraryEntry,
  val targetVideo: Video? = null,
)

@Immutable
data class NetworkStreamItem(
  val title: String,
  val url: String,
  val timestamp: Long,
  val hostLabel: String,
)

@Immutable
data class SmartLibrarySnapshot(
  val allEntries: List<SmartLibraryEntry> = emptyList(),
  val seriesById: Map<String, SmartLibraryEntry.SeriesEntry> = emptyMap(),
  val continueWatching: List<ContinueWatchingItem> = emptyList(),
  val recentAll: List<SmartLibraryEntry> = emptyList(),
  val recentMovies: List<SmartLibraryEntry> = emptyList(),
  val recentTvShows: List<SmartLibraryEntry> = emptyList(),
  val recentAnime: List<SmartLibraryEntry> = emptyList(),
  val heroItems: List<SmartHeroItem> = emptyList(),
  val streamHistory: List<NetworkStreamItem> = emptyList(),
  val totalVideoCount: Int = 0,
) {
  fun entriesForCategory(category: SmartLibraryCategory): List<SmartLibraryEntry> =
    when (category) {
      SmartLibraryCategory.ALL -> allEntries
      SmartLibraryCategory.MOVIES -> allEntries.filter { it.mediaType == SmartMediaType.MOVIE }
      SmartLibraryCategory.TV_SHOWS -> allEntries.filter { it.mediaType == SmartMediaType.TV_SHOW }
      SmartLibraryCategory.ANIME -> allEntries.filter { it.mediaType == SmartMediaType.ANIME }
    }

  fun recentForCategory(category: SmartLibraryCategory): List<SmartLibraryEntry> =
    when (category) {
      SmartLibraryCategory.ALL -> recentAll
      SmartLibraryCategory.MOVIES -> recentMovies
      SmartLibraryCategory.TV_SHOWS -> recentTvShows
      SmartLibraryCategory.ANIME -> recentAnime
    }
}

@Immutable
data class SmartLibrarySearchResults(
  val query: String,
  val movies: List<SmartLibraryEntry> = emptyList(),
  val series: List<SmartLibraryEntry.SeriesEntry> = emptyList(),
  val anime: List<SmartLibraryEntry> = emptyList(),
  val videos: List<SmartLibraryEntry> = emptyList(),
  val streams: List<NetworkStreamItem> = emptyList(),
) {
  val isEmpty: Boolean
    get() =
      movies.isEmpty() &&
        series.isEmpty() &&
        anime.isEmpty() &&
        videos.isEmpty() &&
        streams.isEmpty()

  val totalCount: Int
    get() = movies.size + series.size + anime.size + videos.size + streams.size
}
