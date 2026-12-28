package com.skhs4923.empiremovies.sync

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.skhs4923.empiremovies.data.model.ContinueWatchingEntry
import com.skhs4923.empiremovies.data.model.MovieItem
import kotlinx.coroutines.tasks.await

class FirebaseLibrarySync {
    private val auth: FirebaseAuth? = runCatching { FirebaseAuth.getInstance() }.getOrNull()
    private val db: FirebaseFirestore? = runCatching { FirebaseFirestore.getInstance() }.getOrNull()

    val isSignedIn: Boolean
        get() = auth?.currentUser != null

    val userEmail: String?
        get() = auth?.currentUser?.email

    private fun safeDocId(movieId: String): String =
        movieId.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(120)

    suspend fun saveContinueWatching(item: MovieItem, positionSec: Long, durationSec: Long) {
        val uid = auth?.currentUser?.uid ?: return
        val firestore = db ?: return
        if (positionSec < 5) return
        val payload = hashMapOf(
            "movieId" to item.id,
            "title" to item.title.take(160),
            "year" to item.year,
            "posterUrl" to item.posterUrl,
            "source" to item.source.id,
            "availability" to if (item.availability.name == "WATCH_FREE") "watch_free" else "trailer_ott",
            "positionSec" to positionSec,
            "durationSec" to durationSec.coerceAtLeast(0),
            "updatedAt" to System.currentTimeMillis(),
        )
        runCatching {
            firestore.collection("users").document(uid)
                .collection("continueWatching").document(safeDocId(item.id))
                .set(payload, SetOptions.merge())
                .await()
        }
    }

    suspend fun addToWatchlist(item: MovieItem) {
        val uid = auth?.currentUser?.uid ?: return
        val firestore = db ?: return
        val payload = hashMapOf(
            "movieId" to item.id,
            "title" to item.title.take(160),
            "year" to item.year,
            "posterUrl" to item.posterUrl,
            "source" to item.source.id,
            "availability" to if (item.availability.name == "WATCH_FREE") "watch_free" else "trailer_ott",
            "genres" to item.genres.take(4),
            "addedAt" to System.currentTimeMillis(),
        )
        runCatching {
            firestore.collection("users").document(uid)
                .collection("watchlist").document(safeDocId(item.id))
                .set(payload, SetOptions.merge())
                .await()
        }
    }

    suspend fun fetchContinueWatching(): List<ContinueWatchingEntry> {
        val uid = auth?.currentUser?.uid ?: return emptyList()
        val firestore = db ?: return emptyList()
        return runCatching {
            val snap = firestore.collection("users").document(uid)
                .collection("continueWatching")
                .get()
                .await()
            snap.documents.mapNotNull { doc ->
                val movieId = doc.getString("movieId") ?: return@mapNotNull null
                val title = doc.getString("title") ?: return@mapNotNull null
                ContinueWatchingEntry(
                    movieId = movieId,
                    title = title,
                    year = doc.getLong("year")?.toInt(),
                    posterUrl = doc.getString("posterUrl"),
                    source = doc.getString("source") ?: "archive",
                    availability = doc.getString("availability") ?: "watch_free",
                    positionSec = doc.getLong("positionSec") ?: 0L,
                    durationSec = doc.getLong("durationSec") ?: 0L,
                    updatedAt = doc.getLong("updatedAt") ?: 0L,
                )
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }
}
