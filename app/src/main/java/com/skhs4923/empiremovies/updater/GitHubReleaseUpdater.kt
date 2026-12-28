package com.skhs4923.empiremovies.updater

import com.skhs4923.empiremovies.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

data class AppReleaseInfo(
    val tagName: String,
    val versionName: String,
    val apkDownloadUrl: String,
    val releaseNotes: String,
)

class GitHubReleaseUpdater(
    private val http: OkHttpClient = OkHttpClient(),
) {
    suspend fun checkForUpdate(): AppReleaseInfo? = withContext(Dispatchers.IO) {
        val url = "https://api.github.com/repos/${BuildConfig.GITHUB_REPO}/releases/latest"
        val req = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "EmpireMoviesAndroid/${BuildConfig.VERSION_NAME}")
            .build()
        runCatching {
            http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use null
                val json = JSONObject(res.body?.string() ?: return@use null)
                val tag = json.optString("tag_name").takeIf { it.isNotBlank() } ?: return@use null
                val remoteVersion = tag.removePrefix("v")
                if (!isNewer(remoteVersion, BuildConfig.VERSION_NAME)) return@use null
                val assets = json.optJSONArray("assets")
                var apkUrl = "https://github.com/${BuildConfig.GITHUB_REPO}/releases/download/$tag/EmpireMovies-$tag.apk"
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val a = assets.optJSONObject(i) ?: continue
                        val name = a.optString("name")
                        if (name.endsWith(".apk")) {
                            apkUrl = a.optString("browser_download_url", apkUrl)
                            break
                        }
                    }
                }
                AppReleaseInfo(
                    tagName = tag,
                    versionName = remoteVersion,
                    apkDownloadUrl = apkUrl,
                    releaseNotes = json.optString("body").take(500),
                )
            }
        }.getOrNull()
    }

    private fun isNewer(remote: String, current: String): Boolean {
        val r = remote.split(".").map { it.toIntOrNull() ?: 0 }
        val c = current.split(".").map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(r.size, c.size)) {
            val rv = r.getOrElse(i) { 0 }
            val cv = c.getOrElse(i) { 0 }
            if (rv != cv) return rv > cv
        }
        return false
    }
}
