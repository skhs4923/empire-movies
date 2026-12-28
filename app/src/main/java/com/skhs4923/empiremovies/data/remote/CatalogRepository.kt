package com.skhs4923.empiremovies.data.remote

import com.skhs4923.empiremovies.data.model.AvailabilityType
import com.skhs4923.empiremovies.data.model.ContentSource
import com.skhs4923.empiremovies.data.model.DiscoverSection
import com.skhs4923.empiremovies.data.model.MovieDetails
import com.skhs4923.empiremovies.data.model.MovieItem
import com.skhs4923.empiremovies.data.model.PlayableStream
import com.skhs4923.empiremovies.data.model.SubtitleTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class CatalogRepository(
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    val curatedPublicDomain: List<MovieItem> = listOf(
        MovieItem(
            id = "archive:Night.Of.The.Living.Dead_1080p",
            source = ContentSource.ARCHIVE,
            sourceId = "Night.Of.The.Living.Dead_1080p",
            availability = AvailabilityType.WATCH_FREE,
            title = "Night of the Living Dead",
            year = 1968,
            decade = "1960s",
            runtimeSec = 5760,
            rating = 7.8,
            genres = listOf("Horror", "Classic"),
            overview = "Strangers trapped in a rural Pennsylvania farmhouse fight to survive as the dead return to life.",
            posterUrl = "https://archive.org/services/img/Night.Of.The.Living.Dead_1080p",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:house_on_haunted_hill_ipod",
            source = ContentSource.ARCHIVE,
            sourceId = "house_on_haunted_hill_ipod",
            availability = AvailabilityType.WATCH_FREE,
            title = "House on Haunted Hill",
            year = 1959,
            decade = "1950s",
            runtimeSec = 4500,
            rating = 6.8,
            genres = listOf("Horror", "Mystery"),
            overview = "An eccentric millionaire offers five guests $10,000 each to survive one night inside a haunted mansion.",
            posterUrl = "https://archive.org/services/img/house_on_haunted_hill_ipod",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:his_girl_friday",
            source = ContentSource.ARCHIVE,
            sourceId = "his_girl_friday",
            availability = AvailabilityType.WATCH_FREE,
            title = "His Girl Friday",
            year = 1940,
            decade = "1940s",
            runtimeSec = 5520,
            rating = 7.9,
            genres = listOf("Comedy", "Romance"),
            overview = "A fast-talking newspaper editor tries every trick to keep his star reporter and ex-wife from quitting.",
            posterUrl = "https://archive.org/services/img/his_girl_friday",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:CarnivalofSouls",
            source = ContentSource.ARCHIVE,
            sourceId = "CarnivalofSouls",
            availability = AvailabilityType.WATCH_FREE,
            title = "Carnival of Souls",
            year = 1962,
            decade = "1960s",
            runtimeSec = 4680,
            rating = 7.1,
            genres = listOf("Horror", "Classic"),
            overview = "After surviving a car accident, a church organist is haunted by eerie visions at an abandoned pavilion.",
            posterUrl = "https://archive.org/services/img/CarnivalofSouls",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:The_General_Buster_Keaton",
            source = ContentSource.ARCHIVE,
            sourceId = "The_General_Buster_Keaton",
            availability = AvailabilityType.WATCH_FREE,
            title = "The General",
            year = 1926,
            decade = "1920s",
            runtimeSec = 4560,
            rating = 8.1,
            genres = listOf("Silent", "Comedy", "Action"),
            overview = "Buster Keaton's silent railway masterpiece about recovering a stolen locomotive.",
            posterUrl = "https://archive.org/services/img/The_General_Buster_Keaton",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:doa_1949",
            source = ContentSource.ARCHIVE,
            sourceId = "doa_1949",
            availability = AvailabilityType.WATCH_FREE,
            title = "D.O.A.",
            year = 1949,
            decade = "1940s",
            runtimeSec = 4980,
            rating = 7.2,
            genres = listOf("Noir", "Mystery"),
            overview = "An accountant reports his own murder after being poisoned with only hours left to find the killer.",
            posterUrl = "https://archive.org/services/img/doa_1949",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:detour_1945",
            source = ContentSource.ARCHIVE,
            sourceId = "detour_1945",
            availability = AvailabilityType.WATCH_FREE,
            title = "Detour",
            year = 1945,
            decade = "1940s",
            runtimeSec = 4080,
            rating = 7.3,
            genres = listOf("Noir", "Thriller"),
            overview = "A hitchhiking pianist's trip to Hollywood spirals into a stark nightmare of fate.",
            posterUrl = "https://archive.org/services/img/detour_1945",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:Metropolis1927EnglishVersion",
            source = ContentSource.ARCHIVE,
            sourceId = "Metropolis1927EnglishVersion",
            availability = AvailabilityType.WATCH_FREE,
            title = "Metropolis",
            year = 1927,
            decade = "1920s",
            runtimeSec = 8880,
            rating = 8.3,
            genres = listOf("Sci-Fi", "Silent"),
            overview = "Fritz Lang's monumental dystopian vision of a futuristic city divided between planners and workers.",
            posterUrl = "https://archive.org/services/img/Metropolis1927EnglishVersion",
            license = "Public Domain",
        ),
        MovieItem(
            id = "archive:nosferatu_1922",
            source = ContentSource.ARCHIVE,
            sourceId = "nosferatu_1922",
            availability = AvailabilityType.WATCH_FREE,
            title = "Nosferatu",
            year = 1922,
            decade = "1920s",
            runtimeSec = 4860,
            rating = 7.9,
            genres = listOf("Silent", "Horror"),
            overview = "F.W. Murnau's landmark German Expressionist vampire film.",
            posterUrl = "https://archive.org/services/img/nosferatu_1922",
            license = "Public Domain",
        ),
        MovieItem(
            id = "sample:big-buck-bunny",
            source = ContentSource.SAMPLE,
            sourceId = "big-buck-bunny",
            availability = AvailabilityType.WATCH_FREE,
            title = "Big Buck Bunny",
            year = 2008,
            decade = "2000s",
            runtimeSec = 596,
            rating = 6.4,
            genres = listOf("Animation", "Comedy"),
            overview = "Blender Foundation's CC-licensed animated short film.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Big_buck_bunny_poster_big.jpg/640px-Big_buck_bunny_poster_big.jpg",
            license = "CC BY 3.0",
            directStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
        ),
        MovieItem(
            id = "sample:sintel",
            source = ContentSource.SAMPLE,
            sourceId = "sintel",
            availability = AvailabilityType.WATCH_FREE,
            title = "Sintel",
            year = 2010,
            decade = "2010s",
            runtimeSec = 888,
            rating = 7.5,
            genres = listOf("Animation", "Fantasy"),
            overview = "A young woman searches across harsh lands for a baby dragon she rescued.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Sintel_poster.jpg/640px-Sintel_poster.jpg",
            license = "CC BY 3.0",
            directStreamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
        ),
    )

    suspend fun loadDiscoverSections(): List<DiscoverSection> = withContext(Dispatchers.IO) {
        val sections = mutableListOf(
            DiscoverSection(
                id = "watch-free",
                title = "Watch Free Now",
                subtitle = "Public-domain & Creative Commons classics — zero DRM",
                items = curatedPublicDomain,
            )
        )
        runCatching { searchArchive("collection:(sci_fi_horror)", 10) }
            .getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                sections.add(DiscoverSection("scifi-horror", "Classic Sci-Fi & Horror", "Internet Archive picks", it))
            }
        runCatching { searchArchive("collection:(film_noir)", 10) }
            .getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                sections.add(DiscoverSection("noir", "Film Noir Vault", "Shadows & mysteries", it))
            }
        runCatching { searchArchive("collection:(silent_films)", 10) }
            .getOrNull()?.takeIf { it.isNotEmpty() }?.let {
                sections.add(DiscoverSection("silent", "Silent Cinema", "Early film masterpieces", it))
            }
        sections
    }

    suspend fun searchArchive(query: String, rows: Int = 18): List<MovieItem> = withContext(Dispatchers.IO) {
        val safeQuery = if (query.contains("collection:")) {
            "mediatype:(movies) AND $query"
        } else {
            val stop = setOf("the", "and", "for", "with", "from", "of", "in", "on", "at", "to", "a", "an")
            val clean = query.replace(Regex("[\":()\\[\\]\\\\]"), " ").replace(Regex("\\s+"), " ").trim()
            val tokens = clean.lowercase().split(" ").filter { it.isNotBlank() && it !in stop }.take(6)
            val titleClause = if (tokens.isNotEmpty()) {
                val andExpr = tokens.joinToString(" AND ") { "title:($it)" }
                "AND (title:(\"$clean\") OR ($andExpr))"
            } else {
                "AND title:(\"$clean\")"
            }
            "mediatype:(movies) AND collection:(feature_films OR sci_fi_horror OR film_noir OR silent_films OR animationandcartoons) $titleClause"
        }
        val encoded = URLEncoder.encode(safeQuery, "UTF-8")
        val url = "https://archive.org/advancedsearch.php?q=$encoded&fl[]=identifier&fl[]=title&fl[]=description&fl[]=year&fl[]=subject&sort[]=downloads+desc&rows=$rows&output=json"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "EmpireMoviesAndroid/1.0")
            .build()
        http.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return@withContext emptyList()
            val body = res.body?.string() ?: return@withContext emptyList()
            val docs = JSONObject(body).optJSONObject("response")?.optJSONArray("docs") ?: return@withContext emptyList()
            val list = mutableListOf<MovieItem>()
            for (i in 0 until docs.length()) {
                val d = docs.optJSONObject(i) ?: continue
                val id = d.optString("identifier").takeIf { it.isNotBlank() } ?: continue
                val titleRaw = d.opt("title")
                val title = when (titleRaw) {
                    is org.json.JSONArray -> titleRaw.optString(0)
                    else -> d.optString("title")
                }.takeIf { it.isNotBlank() } ?: continue
                val year = d.optString("year").take(4).toIntOrNull()
                val desc = d.optString("description").replace(Regex("<[^>]+>"), " ").trim().take(400)
                list.add(
                    MovieItem(
                        id = "archive:$id",
                        source = ContentSource.ARCHIVE,
                        sourceId = id,
                        availability = AvailabilityType.WATCH_FREE,
                        title = title.take(140),
                        year = year,
                        decade = year?.let { "${(it / 10) * 10}s" },
                        genres = listOf("Classic", "Public Domain"),
                        overview = desc.ifBlank { "Public domain film hosted on the Internet Archive." },
                        posterUrl = "https://archive.org/services/img/$id",
                        license = "Public Domain",
                    )
                )
            }
            list
        }
    }

    suspend fun resolveMovieDetails(item: MovieItem): MovieDetails = withContext(Dispatchers.IO) {
        if (item.directStreamUrl != null) {
            return@withContext MovieDetails(
                item = item,
                director = "Blender Institute",
                streams = listOf(
                    PlayableStream(
                        id = "primary",
                        label = "HD MP4",
                        url = item.directStreamUrl,
                        format = "mp4",
                        height = 720,
                        mirrorRank = 1,
                    )
                ),
                externalUrl = "https://studio.blender.org/films/",
            )
        }

        if (item.source == ContentSource.ARCHIVE) {
            val url = "https://archive.org/metadata/${URLEncoder.encode(item.sourceId, "UTF-8")}"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "EmpireMoviesAndroid/1.0")
                .build()
            http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw IllegalStateException("Archive metadata unavailable (${res.code})")
                val root = JSONObject(res.body?.string() ?: "{}")
                val meta = root.optJSONObject("metadata")
                val files = root.optJSONArray("files")
                val streams = mutableListOf<PlayableStream>()
                val subs = mutableListOf<SubtitleTrack>()

                if (files != null) {
                    for (i in 0 until files.length()) {
                        val f = files.optJSONObject(i) ?: continue
                        val name = f.optString("name")
                        if (name.isBlank() || f.optString("source") == "metadata") continue
                        val lower = name.lowercase()
                        val size = f.optString("size").toLongOrNull()
                        val height = f.optString("height").toIntOrNull()
                        val encodedName = name.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
                        val downloadUrl = "https://archive.org/download/${item.sourceId}/$encodedName"
                        when {
                            lower.endsWith(".mp4") || lower.endsWith(".m4v") -> {
                                if (size != null && size < 2_000_000L) continue
                                val isH264 = f.optString("format").lowercase().contains("h.264")
                                streams.add(
                                    PlayableStream(
                                        id = "mp4-$i",
                                        label = height?.let { "${it}p MP4" } ?: "MP4 Mirror ${streams.size + 1}",
                                        url = downloadUrl,
                                        format = "mp4",
                                        height = height,
                                        sizeBytes = size,
                                        mirrorRank = if (isH264) 10 else 25,
                                    )
                                )
                            }
                            lower.endsWith(".webm") -> {
                                streams.add(
                                    PlayableStream(
                                        id = "webm-$i",
                                        label = height?.let { "${it}p WebM" } ?: "WebM Mirror",
                                        url = downloadUrl,
                                        format = "webm",
                                        height = height,
                                        sizeBytes = size,
                                        mirrorRank = 40,
                                    )
                                )
                            }
                            lower.endsWith(".vtt") || lower.endsWith(".srt") -> {
                                val fmt = if (lower.endsWith(".vtt")) "vtt" else "srt"
                                subs.add(
                                    SubtitleTrack(
                                        id = "sub-$i",
                                        label = "Subtitle (${fmt.uppercase()})",
                                        lang = "en",
                                        url = downloadUrl,
                                        format = fmt,
                                    )
                                )
                            }
                        }
                    }
                }

                val sortedStreams = streams.sortedWith(
                    compareBy<PlayableStream> { it.mirrorRank }.thenByDescending { it.height ?: 0 }
                )
                return@withContext MovieDetails(
                    item = item,
                    director = meta?.optString("creator")?.takeIf { it.isNotBlank() },
                    streams = sortedStreams.take(8),
                    subtitles = subs,
                    externalUrl = "https://archive.org/details/${item.sourceId}",
                )
            }
        }

        MovieDetails(item = item)
    }
}
