package app.marlboroadvance.mpvex.domain.smartlibrary

import app.marlboroadvance.mpvex.database.entities.PlaybackStateEntity
import app.marlboroadvance.mpvex.domain.media.model.Video
import app.marlboroadvance.mpvex.domain.smartlibrary.model.ContinueWatchingItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.NetworkStreamItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartEpisode
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartHeroItem
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibraryEntry
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySearchResults
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySnapshot
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartLibrarySortOption
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartMediaType
import app.marlboroadvance.mpvex.domain.smartlibrary.model.SmartSeason
import java.io.File
import java.util.Locale

data class VideoPlaybackSnapshot(
  val playbackState: PlaybackStateEntity? = null,
  val lastPlayedTimestamp: Long? = null,
)

data class SmartMediaInput(
  val id: Long,
  val title: String,
  val displayName: String,
  val path: String,
  val durationMs: Long,
  val durationFormatted: String = "",
  val dateAddedSeconds: Long = 0L,
  val dateModifiedSeconds: Long = 0L,
  val bucketDisplayName: String = "",
  val resolution: String = "",
  val video: Video? = null,
)

internal data class ParsedMediaInfo(
  val cleanTitle: String,
  val seriesTitle: String,
  val episodeTitle: String,
  val mediaType: SmartMediaType,
  val isEpisodic: Boolean,
  val seasonNumber: Int,
  val episodeNumber: Int?,
  val year: Int?,
)

object SmartLibraryClassifier {
  private val sxxExxRegex = Regex("""(?i)\bS(\d{1,2})[\s._-]*E(\d{1,4})\b""")
  private val xFormatRegex = Regex("""(?i)\b(\d{1,2})x(\d{2,3})\b""")
  private val seasonEpRegex = Regex("""(?i)\b(?:season|series)[\s._-]*(\d{1,2})[\s._-]*(?:ep(?:isode)?\.?[\s._-]*(\d{1,4}))?\b""")
  private val epWordRegex = Regex("""(?i)\b(?:episode|ep)[\s._-]*(\d{1,4})\b""")
  private val animeDashEpRegex = Regex("""(?i)(?:\s-\s|_-\s*)(\d{1,4})(?:v\d)?(?=\s|$|[\[(])""")
  private val trailingNumberRegex = Regex("""^(.*?)(?:\s+)(\d{2,3})(?:\s*)$""")
  private val folderSeasonRegex = Regex("""(?i)^(?:season|series|s)[\s._-]*(\d{1,2})$""")

  private val bracketTagRegex = Regex("""\[[^\]]*]""")
  private val parensResolutionOrTagRegex =
    Regex("""(?i)\((?:1080p|720p|2160p|480p|4k|x264|x265|hevc|h\.?264|h\.?265|aac|flac|opus|web-?dl|webrip|bluray|bdrip|dvdrip|10bit|dual[\s._-]*audio|sub|dub|multi)[^)]*\)""")
  private val yearParenRegex = Regex("""\b(19[2-9]\d|20[0-3]\d)\b""")
  private val noiseTokensRegex =
    Regex(
      """(?i)\b(?:2160p|1080p|720p|480p|360p|4k|8k|uhd|fhd|hd|x264|x265|h\.?264|h\.?265|hevc|av1|vp9|aac|ac3|eac3|dts|flac|opus|10bit|8bit|hdr|hdr10|dv|dolby[\s._-]*vision|web-?dl|webrip|bluray|blu-ray|bdrip|brrip|dvdrip|hdrip|remux|proper|repack|extended|directors[\s._-]*cut|uncut|dual[\s._-]*audio|multi[\s._-]*audio|subbed|dubbed)\b.*$""",
    )

  private val fansubHintRegex =
    Regex("""(?i)\[(?:subsplease|horriblesubs|erai-raws|ember|judas|asw|yameii|tsundere-raws|moozzi2|mtbb|vcb-studio|commie|deadfish|doki|fff|gg|golumpa|hakata|kametsu|kaylith|koten|leon|neko|ohys-raws|puya|reinforce|ryuu|sally|setsugen|tene|yui|zero-raws)[^\]]*]""")
  private val animeKeywordRegex =
    Regex("""(?i)\b(?:anime|donghua|ova|oad|ona|bdmv|fansub|crunchyroll|funimation|dual[\s._-]*audio|subbed|ncop|nced)\b""")
  private val tvFolderRegex = Regex("""(?i)\b(?:tv|tv[\s._-]*shows|series|shows|episodes|seasons|kdrama|drama)\b""")
  private val movieFolderRegex = Regex("""(?i)\b(?:movies|movie|films|film|cinema|bollywood|hollywood)\b""")
  private val movieTagRegex =
    Regex("""(?i)\b(?:web-?dl|webrip|bluray|blu-ray|bdrip|brrip|dvdrip|hdrip|remux|imax|yify|yts)\b""")
  private val casualVideoRegex =
    Regex("""(?i)^(?:vid[_-]|pxl[_-]|img[_-]|screen[\s_-]*record|whatsapp|snapchat|telegram|instagram|tiktok|rec[_-]|dcim|camera|clip)""")
  private val casualPathRegex =
    Regex("""(?i)(?:/dcim/|/camera/|/whatsapp|/screen[\s_-]*recordings?|/status/)""")

  fun buildSnapshot(
    videos: List<Video>,
    playbackSnapshots: Map<String, VideoPlaybackSnapshot>,
    streamHistory: List<NetworkStreamItem>,
    watchedThresholdPercent: Int = 95,
  ): SmartLibrarySnapshot {
    val inputs = videos.map { video ->
      SmartMediaInput(
        id = video.id,
        title = video.title,
        displayName = video.displayName,
        path = video.path,
        durationMs = video.duration,
        durationFormatted = video.durationFormatted,
        dateAddedSeconds = video.dateAdded,
        dateModifiedSeconds = video.dateModified,
        bucketDisplayName = video.bucketDisplayName,
        resolution = video.resolution,
        video = video,
      )
    }
    return buildSnapshotFromInputs(
      inputs = inputs,
      playbackSnapshots = playbackSnapshots,
      streamHistory = streamHistory,
      watchedThresholdPercent = watchedThresholdPercent,
    )
  }

  fun buildSnapshotFromInputs(
    inputs: List<SmartMediaInput>,
    playbackSnapshots: Map<String, VideoPlaybackSnapshot>,
    streamHistory: List<NetworkStreamItem>,
    watchedThresholdPercent: Int = 95,
  ): SmartLibrarySnapshot {
    if (inputs.isEmpty() && streamHistory.isEmpty()) {
      return SmartLibrarySnapshot(streamHistory = streamHistory)
    }

    val deduplicatedInputs = deduplicateInputs(inputs)
    val parsedPairs = deduplicatedInputs.map { input -> input to parseMediaInfo(input) }

    // Detect multi-file series clusters even if individual filenames only have subtle numbering
    val episodeGroups = mutableMapOf<String, MutableList<Pair<SmartMediaInput, ParsedMediaInfo>>>()
    val standaloneItems = mutableListOf<SmartLibraryEntry.StandaloneEntry>()
    val continueWatchingCandidates = mutableListOf<ContinueWatchingItem>()

    val thresholdFraction = (watchedThresholdPercent.coerceIn(50, 100)) / 100f

    parsedPairs.forEach { (input, parsed) ->
      val playback = playbackSnapshots[input.displayName] ?: playbackSnapshots[input.title]
      val progressInfo = computeProgress(input, playback?.playbackState, thresholdFraction)

      if (parsed.isEpisodic || parsed.mediaType == SmartMediaType.TV_SHOW || (parsed.mediaType == SmartMediaType.ANIME && !isExplicitAnimeMovie(input, parsed))) {
        val groupKey = buildSeriesGroupKey(parsed.seriesTitle)
        episodeGroups.getOrPut(groupKey) { mutableListOf() }.add(input to parsed)
      } else {
        val entry = SmartLibraryEntry.StandaloneEntry(
          stableKey = "standalone_${input.path.hashCode()}_${input.id}",
          title = parsed.cleanTitle.ifBlank { input.title },
          mediaType = parsed.mediaType,
          year = parsed.year,
          durationMs = input.durationMs,
          dateAddedSeconds = input.dateAddedSeconds,
          dateModifiedSeconds = input.dateModifiedSeconds,
          primaryVideo = input.video,
          displayName = input.displayName,
          bucketDisplayName = input.bucketDisplayName,
          durationFormatted = input.durationFormatted,
          resolution = input.resolution,
          progressPercentage = progressInfo.progressPercentage,
          timeRemainingSeconds = progressInfo.timeRemainingSeconds,
          isWatched = progressInfo.isWatched,
          lastPlayedTimestamp = playback?.lastPlayedTimestamp,
        )
        standaloneItems += entry

        if (progressInfo.isResumable && progressInfo.progressPercentage != null && progressInfo.timeRemainingSeconds != null) {
          continueWatchingCandidates += ContinueWatchingItem(
            stableKey = "cw_${input.path.hashCode()}",
            video = input.video,
            path = input.path,
            title = entry.title,
            mediaType = entry.mediaType,
            subtitleLabel = parsed.year?.toString(),
            progressPercentage = progressInfo.progressPercentage,
            timeRemainingSeconds = progressInfo.timeRemainingSeconds,
            lastPlayedTimestamp = playback?.lastPlayedTimestamp ?: input.dateModifiedSeconds * 1000L,
            seriesId = null,
          )
        }
      }
    }

    val seriesEntries = mutableListOf<SmartLibraryEntry.SeriesEntry>()
    val seriesById = mutableMapOf<String, SmartLibraryEntry.SeriesEntry>()

    episodeGroups.forEach { (groupKey, members) ->
      // Resolve unified media type (Anime wins if any episode has Anime signals)
      val resolvedType = if (members.any { it.second.mediaType == SmartMediaType.ANIME }) {
        SmartMediaType.ANIME
      } else {
        SmartMediaType.TV_SHOW
      }

      val canonicalTitle = members
        .map { it.second.seriesTitle }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .maxByOrNull { it.value }
        ?.key
        ?: members.first().first.title

      val seriesId = "${resolvedType.name.lowercase(Locale.ROOT)}_$groupKey"

      val episodes = members.map { (input, parsed) ->
        val playback = playbackSnapshots[input.displayName] ?: playbackSnapshots[input.title]
        val progressInfo = computeProgress(input, playback?.playbackState, thresholdFraction)
        val epLabel = formatEpisodeLabel(parsed.seasonNumber, parsed.episodeNumber)

        if (progressInfo.isResumable && progressInfo.progressPercentage != null && progressInfo.timeRemainingSeconds != null) {
          continueWatchingCandidates += ContinueWatchingItem(
            stableKey = "cw_${input.path.hashCode()}",
            video = input.video,
            path = input.path,
            title = canonicalTitle,
            mediaType = resolvedType,
            subtitleLabel = epLabel,
            progressPercentage = progressInfo.progressPercentage,
            timeRemainingSeconds = progressInfo.timeRemainingSeconds,
            lastPlayedTimestamp = playback?.lastPlayedTimestamp ?: input.dateModifiedSeconds * 1000L,
            seriesId = seriesId,
          )
        }

        SmartEpisode(
          video = input.video,
          displayTitle = parsed.episodeTitle.ifBlank { input.title },
          episodeTitle = parsed.episodeTitle.ifBlank { epLabel ?: input.title },
          seasonNumber = parsed.seasonNumber,
          episodeNumber = parsed.episodeNumber,
          episodeLabel = epLabel,
          year = parsed.year,
          displayName = input.displayName,
          durationFormatted = input.durationFormatted,
          resolution = input.resolution,
          path = input.path,
          progressPercentage = progressInfo.progressPercentage,
          timeRemainingSeconds = progressInfo.timeRemainingSeconds,
          isWatched = progressInfo.isWatched,
          lastPlayedTimestamp = playback?.lastPlayedTimestamp,
        )
      }.sortedWith(
        compareBy<SmartEpisode>(
          { it.seasonNumber },
          { it.episodeNumber ?: Int.MAX_VALUE },
          { it.displayTitle.lowercase(Locale.ROOT) },
          { it.path },
        ),
      )

      val seasons = episodes
        .groupBy { it.seasonNumber }
        .toSortedMap()
        .map { (seasonNumber, seasonEpisodes) ->
          SmartSeason(
            seasonNumber = seasonNumber,
            label = if (seasonNumber > 0) "Season $seasonNumber" else "Specials",
            episodes = seasonEpisodes,
          )
        }

      val resumeEpisode =
        episodes
          .filter { it.lastPlayedTimestamp != null || it.progressPercentage != null }
          .maxByOrNull { it.lastPlayedTimestamp ?: 0L }
          ?.let { latestPlayed ->
            if (latestPlayed.isWatched) {
              val idx = episodes.indexOf(latestPlayed)
              episodes.getOrNull(idx + 1) ?: episodes.firstOrNull { !it.isWatched } ?: latestPlayed
            } else {
              latestPlayed
            }
          }
          ?: episodes.firstOrNull { !it.isWatched }
          ?: episodes.first()

      val watchedCount = episodes.count { it.isWatched }
      val allWatched = watchedCount == episodes.size && episodes.isNotEmpty()
      val inProgressFraction =
        resumeEpisode.progressPercentage
          ?: if (watchedCount in 1 until episodes.size) {
            (watchedCount.toFloat() / episodes.size.toFloat()).coerceIn(0.01f, 0.99f)
          } else {
            null
          }

      val seriesYear = episodes.mapNotNull { it.year }.minOrNull()
      val totalDurationMs = members.sumOf { it.first.durationMs.coerceAtLeast(0L) }
      val latestAdded = members.maxOf { it.first.dateAddedSeconds }
      val latestModified = members.maxOf { it.first.dateModifiedSeconds }
      val latestPlayed = episodes.mapNotNull { it.lastPlayedTimestamp }.maxOrNull()

      val seriesEntry = SmartLibraryEntry.SeriesEntry(
        seriesId = seriesId,
        stableKey = "series_$seriesId",
        title = canonicalTitle,
        mediaType = resolvedType,
        year = seriesYear,
        durationMs = totalDurationMs,
        dateAddedSeconds = latestAdded,
        dateModifiedSeconds = latestModified,
        primaryVideo = resumeEpisode.video,
        progressPercentage = inProgressFraction,
        timeRemainingSeconds = resumeEpisode.timeRemainingSeconds,
        isWatched = allWatched,
        seasons = seasons,
        episodes = episodes,
        episodeCount = episodes.size,
        seasonCount = seasons.size,
        watchedCount = watchedCount,
        resumeEpisode = resumeEpisode,
        latestPlayedTimestamp = latestPlayed,
      )
      seriesEntries += seriesEntry
      seriesById[seriesId] = seriesEntry
    }

    val allEntries = sortEntries(standaloneItems + seriesEntries, SmartLibrarySortOption.RECENTLY_ADDED)

    val sortedContinueWatching = continueWatchingCandidates
      .sortedByDescending { it.lastPlayedTimestamp }
      .distinctBy { it.path.ifBlank { it.stableKey } }
      .take(15)

    val recentAll = allEntries.take(12)
    val recentMovies = allEntries.filter { it.mediaType == SmartMediaType.MOVIE }.take(12)
    val recentTvShows = allEntries.filter { it.mediaType == SmartMediaType.TV_SHOW }.take(12)
    val recentAnime = allEntries.filter { it.mediaType == SmartMediaType.ANIME }.take(12)

    val heroItems = buildHeroItems(allEntries)

    return SmartLibrarySnapshot(
      allEntries = allEntries,
      seriesById = seriesById,
      continueWatching = sortedContinueWatching,
      recentAll = recentAll,
      recentMovies = recentMovies,
      recentTvShows = recentTvShows,
      recentAnime = recentAnime,
      heroItems = heroItems,
      streamHistory = streamHistory.sortedByDescending { it.timestamp }.take(10),
      totalVideoCount = deduplicatedInputs.size,
    )
  }

  fun sortEntries(
    entries: List<SmartLibraryEntry>,
    sortOption: SmartLibrarySortOption,
  ): List<SmartLibraryEntry> {
    if (entries.size <= 1) return entries
    val baseTitleOrder = compareBy<SmartLibraryEntry>(
      { it.title.lowercase(Locale.ROOT) },
      { it.stableKey },
    )

    val comparator: Comparator<SmartLibraryEntry> =
      when (sortOption) {
        SmartLibrarySortOption.RECENTLY_ADDED ->
          compareByDescending<SmartLibraryEntry> {
            maxOf(it.dateAddedSeconds, it.dateModifiedSeconds)
          }.then(baseTitleOrder)

        SmartLibrarySortOption.TITLE_ASC -> baseTitleOrder

        SmartLibrarySortOption.TITLE_DESC ->
          compareByDescending<SmartLibraryEntry> { it.title.lowercase(Locale.ROOT) }
            .thenBy { it.stableKey }

        SmartLibrarySortOption.YEAR_NEWEST ->
          Comparator { a, b ->
            when {
              a.year != null && b.year != null -> {
                val cmp = b.year!!.compareTo(a.year!!)
                if (cmp != 0) cmp else baseTitleOrder.compare(a, b)
              }
              a.year != null -> -1
              b.year != null -> 1
              else -> baseTitleOrder.compare(a, b)
            }
          }

        SmartLibrarySortOption.YEAR_OLDEST ->
          Comparator { a, b ->
            when {
              a.year != null && b.year != null -> {
                val cmp = a.year!!.compareTo(b.year!!)
                if (cmp != 0) cmp else baseTitleOrder.compare(a, b)
              }
              a.year != null -> -1
              b.year != null -> 1
              else -> baseTitleOrder.compare(a, b)
            }
          }

        SmartLibrarySortOption.DURATION_LONGEST ->
          Comparator { a, b ->
            val aValid = a.durationMs > 0L
            val bValid = b.durationMs > 0L
            when {
              aValid && bValid -> {
                val cmp = b.durationMs.compareTo(a.durationMs)
                if (cmp != 0) cmp else baseTitleOrder.compare(a, b)
              }
              aValid -> -1
              bValid -> 1
              else -> baseTitleOrder.compare(a, b)
            }
          }

        SmartLibrarySortOption.DURATION_SHORTEST ->
          Comparator { a, b ->
            val aValid = a.durationMs > 0L
            val bValid = b.durationMs > 0L
            when {
              aValid && bValid -> {
                val cmp = a.durationMs.compareTo(b.durationMs)
                if (cmp != 0) cmp else baseTitleOrder.compare(a, b)
              }
              aValid -> -1
              bValid -> 1
              else -> baseTitleOrder.compare(a, b)
            }
          }
      }

    return entries.sortedWith(comparator)
  }

  fun search(
    snapshot: SmartLibrarySnapshot,
    rawQuery: String,
  ): SmartLibrarySearchResults {
    val query = rawQuery.trim()
    if (query.isEmpty()) return SmartLibrarySearchResults(query = "")
    val tokens = query.lowercase(Locale.ROOT).split(Regex("""\s+""")).filter { it.isNotEmpty() }

    fun matchesText(vararg fields: String?): Boolean {
      val combined = fields.filterNotNull().joinToString(" ").lowercase(Locale.ROOT)
      return tokens.all { combined.contains(it) }
    }

    val movies = mutableListOf<SmartLibraryEntry>()
    val series = mutableListOf<SmartLibraryEntry.SeriesEntry>()
    val anime = mutableListOf<SmartLibraryEntry>()
    val videos = mutableListOf<SmartLibraryEntry>()

    snapshot.allEntries.forEach { entry ->
      val episodeMatch = if (entry is SmartLibraryEntry.SeriesEntry) {
        entry.episodes.any { ep ->
          matchesText(ep.displayTitle, ep.episodeTitle, ep.episodeLabel, ep.displayName, ep.path)
        }
      } else {
        false
      }

      val matched = when (entry) {
        is SmartLibraryEntry.StandaloneEntry ->
          matchesText(
            entry.title,
            entry.year?.toString(),
            entry.displayName,
            entry.bucketDisplayName,
          )
        is SmartLibraryEntry.SeriesEntry ->
          matchesText(
            entry.title,
            entry.year?.toString(),
            entry.primaryVideo?.displayName,
            entry.primaryVideo?.bucketDisplayName,
          ) || episodeMatch
      }

      if (matched) {
        when (entry.mediaType) {
          SmartMediaType.MOVIE -> movies += entry
          SmartMediaType.TV_SHOW -> if (entry is SmartLibraryEntry.SeriesEntry) series += entry
          SmartMediaType.ANIME -> anime += entry
          SmartMediaType.VIDEO -> videos += entry
        }
      }
    }

    val matchedStreams = snapshot.streamHistory.filter { stream ->
      matchesText(stream.title, stream.url, stream.hostLabel)
    }

    return SmartLibrarySearchResults(
      query = query,
      movies = movies,
      series = series,
      anime = anime,
      videos = videos,
      streams = matchedStreams,
    )
  }

  internal fun parseMediaInfo(input: SmartMediaInput): ParsedMediaInfo {
    val rawName = input.displayName.substringBeforeLast('.').ifBlank { input.title }
    val normalizedPath = input.path.replace('\\', '/')
    val parentFile = runCatching { File(normalizedPath).parentFile }.getOrNull()
    val parentName = parentFile?.name.orEmpty().ifBlank { input.bucketDisplayName }
    val grandParentName = parentFile?.parentFile?.name.orEmpty()

    val parentSeasonMatch = folderSeasonRegex.find(parentName)
    val folderSeasonNumber = parentSeasonMatch?.groupValues?.getOrNull(1)?.toIntOrNull()
    val seriesFolderName = if (folderSeasonNumber != null && grandParentName.isNotBlank()) {
      grandParentName
    } else {
      parentName
    }

    val isAnimePath = animeKeywordRegex.containsMatchIn(normalizedPath)
    val hasFansubTag = fansubHintRegex.containsMatchIn(rawName) || bracketTagRegex.findAll(rawName).any { match ->
      val inside = match.value.drop(1).dropLast(1)
      inside.isNotBlank() && !yearParenRegex.matches(inside) && inside.none { it == 'x' } &&
        !inside.contains("1080") && !inside.contains("720") && !inside.contains("2160")
    }

    val sxxExx = sxxExxRegex.find(rawName)
    val xFmt = if (sxxExx == null) xFormatRegex.find(rawName) else null
    val seasonEp = if (sxxExx == null && xFmt == null) seasonEpRegex.find(rawName) else null
    val epWord = if (sxxExx == null && xFmt == null && seasonEp == null) epWordRegex.find(rawName) else null
    val dashEp = if (sxxExx == null && xFmt == null && seasonEp == null && epWord == null) {
      animeDashEpRegex.find(rawName)
    } else {
      null
    }

    var seasonNumber = folderSeasonNumber ?: 1
    var episodeNumber: Int? = null
    var episodeMatchRange: IntRange? = null

    when {
      sxxExx != null -> {
        seasonNumber = sxxExx.groupValues[1].toIntOrNull() ?: seasonNumber
        episodeNumber = sxxExx.groupValues[2].toIntOrNull()
        episodeMatchRange = sxxExx.range
      }
      xFmt != null -> {
        seasonNumber = xFmt.groupValues[1].toIntOrNull() ?: seasonNumber
        episodeNumber = xFmt.groupValues[2].toIntOrNull()
        episodeMatchRange = xFmt.range
      }
      seasonEp != null -> {
        seasonNumber = seasonEp.groupValues[1].toIntOrNull() ?: seasonNumber
        episodeNumber = seasonEp.groupValues[2].toIntOrNull()
        episodeMatchRange = seasonEp.range
      }
      epWord != null -> {
        episodeNumber = epWord.groupValues[1].toIntOrNull()
        episodeMatchRange = epWord.range
      }
      dashEp != null -> {
        episodeNumber = dashEp.groupValues[1].toIntOrNull()
        episodeMatchRange = dashEp.range
      }
    }

    val year = extractYear(rawName) ?: extractYear(seriesFolderName)

    // Clean display title before stripping episode token
    val fullCleaned = cleanTitleText(rawName)
    val beforeEpisodeRaw = if (episodeMatchRange != null) {
      rawName.substring(0, episodeMatchRange.first)
    } else {
      rawName
    }
    var cleanSeries = cleanTitleText(beforeEpisodeRaw)
    if (cleanSeries.isBlank() && seriesFolderName.isNotBlank() && !isGenericMediaFolder(seriesFolderName)) {
      cleanSeries = cleanTitleText(seriesFolderName)
    }
    if (cleanSeries.isBlank()) {
      cleanSeries = fullCleaned.ifBlank { input.title }
    }

    val isTvPath = tvFolderRegex.containsMatchIn(normalizedPath) || folderSeasonNumber != null
    val isMoviePath = movieFolderRegex.containsMatchIn(normalizedPath)
    val isCasual = casualVideoRegex.containsMatchIn(rawName) || casualPathRegex.containsMatchIn(normalizedPath)
    val isAnime = isAnimePath || hasFansubTag || (dashEp != null && !isTvPath && animeKeywordRegex.containsMatchIn(rawName))

    // Handle bare numeric filenames inside Anime/TV/Season folders (e.g. "01.mkv", "Title 05.mkv")
    if (episodeNumber == null && (folderSeasonNumber != null || isAnimePath || isTvPath)) {
      val bareNum = rawName.trim().toIntOrNull()
      if (bareNum != null && bareNum in 1..999) {
        episodeNumber = bareNum
        if (seriesFolderName.isNotBlank() && !isGenericMediaFolder(seriesFolderName)) {
          cleanSeries = cleanTitleText(seriesFolderName)
        }
      } else {
        trailingNumberRegex.find(cleanSeries)?.let { m ->
          val epCandidate = m.groupValues[2].toIntOrNull()
          if (epCandidate != null && epCandidate in 1..999 && extractYear(m.groupValues[2]) == null) {
            episodeNumber = epCandidate
            cleanSeries = m.groupValues[1].trim()
          }
        }
      }
    }

    val isEpisodic =
      sxxExx != null ||
        xFmt != null ||
        epWord != null ||
        dashEp != null ||
        (seasonEp != null && episodeNumber != null) ||
        folderSeasonNumber != null ||
        ((isTvPath || isAnimePath) && episodeNumber != null)

    val mediaType = when {
      isAnime -> SmartMediaType.ANIME
      isEpisodic || isTvPath -> SmartMediaType.TV_SHOW
      isCasual -> SmartMediaType.VIDEO
      isMoviePath || (year != null && !isEpisodic) || movieTagRegex.containsMatchIn(rawName) -> SmartMediaType.MOVIE
      input.durationMs >= 40L * 60L * 1000L -> SmartMediaType.MOVIE
      else -> SmartMediaType.VIDEO
    }

    val epTitle = if (episodeMatchRange != null) {
      val afterEp = rawName.substring((episodeMatchRange.last + 1).coerceAtMost(rawName.length))
      val cleanedAfter = cleanTitleText(afterEp)
      if (cleanedAfter.isNotBlank()) cleanedAfter else formatEpisodeLabel(seasonNumber, episodeNumber).orEmpty()
    } else if (episodeNumber != null && cleanSeries.isNotBlank() && fullCleaned.equals(cleanSeries, ignoreCase = true)) {
      formatEpisodeLabel(seasonNumber, episodeNumber).orEmpty()
    } else {
      fullCleaned
    }

    return ParsedMediaInfo(
      cleanTitle = fullCleaned.ifBlank { cleanSeries },
      seriesTitle = cleanSeries,
      episodeTitle = epTitle,
      mediaType = mediaType,
      isEpisodic = isEpisodic,
      seasonNumber = seasonNumber.coerceAtLeast(1),
      episodeNumber = episodeNumber,
      year = year,
    )
  }

  private fun isExplicitAnimeMovie(input: SmartMediaInput, parsed: ParsedMediaInfo): Boolean {
    if (parsed.isEpisodic) return false
    val path = input.path.lowercase(Locale.ROOT)
    return movieFolderRegex.containsMatchIn(path) ||
      (parsed.year != null && input.durationMs >= 45L * 60L * 1000L)
  }

  private fun buildHeroItems(allEntries: List<SmartLibraryEntry>): List<SmartHeroItem> {
    if (allEntries.isEmpty()) return emptyList()
    // Top 10 most recently added items power the auto-animating Hero Carousel
    val recentTopTen = allEntries
      .sortedWith(
        compareByDescending<SmartLibraryEntry> { maxOf(it.dateAddedSeconds, it.dateModifiedSeconds) }
          .thenBy { it.stableKey },
      )
      .take(10)

    return recentTopTen.map { entry ->
      val isResume = entry.progressPercentage != null && !entry.isWatched
      val metadataLabel = when (entry) {
        is SmartLibraryEntry.SeriesEntry -> {
          val parts = mutableListOf<String>()
          entry.year?.let { parts += it.toString() }
          if (entry.seasonCount > 1) {
            parts += "${entry.seasonCount} Seasons"
          }
          parts += "${entry.episodeCount} ${if (entry.episodeCount == 1) "Episode" else "Episodes"}"
          parts.joinToString(" · ")
        }
        is SmartLibraryEntry.StandaloneEntry -> {
          val parts = mutableListOf<String>()
          entry.year?.let { parts += it.toString() }
          if (entry.durationFormatted.isNotBlank() && entry.durationFormatted != "0s" && entry.durationFormatted != "--") {
            parts += entry.durationFormatted
          }
          if (entry.resolution.isNotBlank() && entry.resolution != "--") {
            parts += entry.resolution
          }
          parts.joinToString(" · ").ifBlank { null }
        }
      }
      val targetVideo = when (entry) {
        is SmartLibraryEntry.SeriesEntry -> entry.resumeEpisode.video
        is SmartLibraryEntry.StandaloneEntry -> entry.primaryVideo
      }
      SmartHeroItem(
        stableKey = "hero_${entry.stableKey}",
        title = entry.title,
        mediaType = entry.mediaType,
        metadataLabel = metadataLabel,
        isResume = isResume,
        targetEntry = entry,
        targetVideo = targetVideo,
      )
    }
  }

  private fun deduplicateInputs(inputs: List<SmartMediaInput>): List<SmartMediaInput> {
    val seenPaths = HashSet<String>(inputs.size)
    return inputs.filter { input ->
      val key = input.path.ifBlank { "${input.id}_${input.displayName}" }
      seenPaths.add(key)
    }
  }

  private data class ProgressResult(
    val progressPercentage: Float?,
    val timeRemainingSeconds: Long?,
    val isWatched: Boolean,
    val isResumable: Boolean,
  )

  private fun computeProgress(
    input: SmartMediaInput,
    playbackState: PlaybackStateEntity?,
    watchedThresholdFraction: Float,
  ): ProgressResult {
    if (playbackState == null) {
      return ProgressResult(null, null, isWatched = false, isResumable = false)
    }

    val durationSec = (input.durationMs / 1000L).takeIf { it > 0L }
      ?: (playbackState.lastPosition + playbackState.timeRemaining).toLong().takeIf { it > 0L }

    if (durationSec == null || durationSec <= 0L) {
      return ProgressResult(
        progressPercentage = null,
        timeRemainingSeconds = playbackState.timeRemaining.toLong().takeIf { it > 0L },
        isWatched = playbackState.hasBeenWatched,
        isResumable = !playbackState.hasBeenWatched && playbackState.lastPosition >= 5,
      )
    }

    val remaining = playbackState.timeRemaining.toLong().coerceIn(0L, durationSec)
    val watched = (durationSec - remaining).coerceAtLeast(playbackState.lastPosition.toLong()).coerceIn(0L, durationSec)
    val ratio = (watched.toFloat() / durationSec.toFloat()).coerceIn(0f, 1f)
    val isWatched = playbackState.hasBeenWatched || ratio >= watchedThresholdFraction
    val hasStartedFiveSeconds = watched >= 5L || ratio >= 0.01f
    val isPartial = hasStartedFiveSeconds && ratio < 0.99f && !isWatched && remaining > 5L

    return ProgressResult(
      progressPercentage = if (isPartial) ratio else null,
      timeRemainingSeconds = if (isPartial) remaining else null,
      isWatched = isWatched,
      isResumable = isPartial,
    )
  }

  private fun buildSeriesGroupKey(seriesTitle: String): String =
    seriesTitle
      .lowercase(Locale.ROOT)
      .replace(Regex("""[^a-z0-9]+"""), "_")
      .trim('_')
      .ifBlank { "series" }

  private fun extractYear(input: String): Int? {
    val candidate = yearParenRegex.findAll(input)
      .mapNotNull { it.groupValues[1].toIntOrNull() }
      .lastOrNull()
    return candidate?.takeIf { it in 1920..2030 }
  }

  private fun cleanTitleText(input: String): String {
    var cleaned = input
    cleaned = bracketTagRegex.replace(cleaned, " ")
    cleaned = parensResolutionOrTagRegex.replace(cleaned, " ")
    cleaned = noiseTokensRegex.replace(cleaned, " ")
    cleaned = cleaned.replace('.', ' ').replace('_', ' ')
    cleaned = cleaned.replace(Regex("""\(\s*(?:19[2-9]\d|20[0-3]\d)\s*\)"""), " ")
    cleaned = cleaned.replace(Regex("""\s+(?:19[2-9]\d|20[0-3]\d)\s*$"""), " ")
    cleaned = cleaned.replace(Regex("""\s+-\s*$"""), " ")
    cleaned = cleaned.replace(Regex("""^[\s\-–—:]+|[\s\-–—:]+$"""), "")
    cleaned = cleaned.replace(Regex("""\s{2,}"""), " ").trim()
    return cleaned
  }

  private fun isGenericMediaFolder(folderName: String): Boolean {
    val normalized = folderName.lowercase(Locale.ROOT).trim()
    return normalized in setOf(
      "download",
      "downloads",
      "movies",
      "movie",
      "tv",
      "tv shows",
      "series",
      "anime",
      "video",
      "videos",
      "dcim",
      "camera",
      "0",
      "emulated",
    )
  }

  private fun formatEpisodeLabel(seasonNumber: Int, episodeNumber: Int?): String? =
    when {
      episodeNumber != null && seasonNumber > 0 ->
        String.format(Locale.US, "S%02d · E%02d", seasonNumber, episodeNumber)
      episodeNumber != null ->
        String.format(Locale.US, "Ep %02d", episodeNumber)
      else -> null
    }
}
