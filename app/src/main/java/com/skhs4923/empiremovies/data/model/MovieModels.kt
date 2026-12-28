package com.skhs4923.empiremovies.data.model

enum class ContentSource(val id: String) {
    ARCHIVE("archive"),
    WIKIMEDIA("wikimedia"),
    YOUTUBE("youtube"),
    SAMPLE("sample"),
    LOCAL("local"),
    JELLYFIN("jellyfin"),
}

enum class AvailabilityType(val label: String) {
    WATCH_FREE("Watch Free"),
}

data class PlayableStream(
    val id: String,
    val label: String,
    val url: String,
    val format: String,
    val height: Int? = null,
    val sizeBytes: Long? = null,
    val durationSec: Long? = null,
    val mirrorRank: Int = 10,
)

data class SubtitleTrack(
    val id: String,
    val label: String,
    val lang: String,
    val url: String,
    val format: String,
)

data class MovieItem(
    val id: String,
    val source: ContentSource,
    val sourceId: String,
    val availability: AvailabilityType,
    val title: String,
    val year: Int? = null,
    val decade: String? = null,
    val runtimeSec: Long? = null,
    val rating: Double? = null,
    val genres: List<String> = emptyList(),
    val overview: String = "",
    val posterUrl: String? = null,
    val license: String? = null,
    val youtubeTrailerKey: String? = null,
    val directStreamUrl: String? = null,
)

data class MovieDetails(
    val item: MovieItem,
    val director: String? = null,
    val streams: List<PlayableStream> = emptyList(),
    val subtitles: List<SubtitleTrack> = emptyList(),
    val externalUrl: String? = null,
)

data class ContinueWatchingEntry(
    val movieId: String,
    val title: String,
    val year: Int? = null,
    val posterUrl: String? = null,
    val source: String = "archive",
    val availability: String = "watch_free",
    val positionSec: Long = 0,
    val durationSec: Long = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)

data class DiscoverSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val items: List<MovieItem>,
)

// Clean future-mode interfaces (post-MVP)
interface LocalVideoLibrary {
    suspend fun scanDeviceVideos(): List<MovieItem>
}

data class JellyfinServerConfig(
    val baseUrl: String,
    val userId: String? = null,
    val accessToken: String? = null,
)
