package com.sonora.music.data

import com.sonora.music.model.Track

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Searches Apple's public iTunes music catalog.
 * Results are limited to tracks with an available promotional preview URL,
 * because the in-app player currently plays previews only.
 */
object MusicSearchRepository {
    private data class CachedResult(val savedAt: Long, val tracks: List<Track>)

    private val cache = object : LinkedHashMap<String, CachedResult>(24, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedResult>?): Boolean =
            size > MAX_CACHE_ENTRIES
    }

    suspend fun search(rawQuery: String): List<Track> = withContext(Dispatchers.IO) {
        val term = rawQuery.trim()
        require(term.length >= 2) { "Search query is too short." }
        val cacheKey = term.lowercase(Locale.ROOT)
        val now = System.currentTimeMillis()
        synchronized(cache) {
            cache[cacheKey]?.takeIf { now - it.savedAt < CACHE_TTL_MS }?.let {
                return@withContext it.tracks
            }
        }

        val encoded = URLEncoder.encode(term, "UTF-8")
        val endpoint = "https://itunes.apple.com/search?term=$encoded&media=music&entity=song&country=MA&limit=40"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "SONORA-Android/1.0")
        }

        try {
            val status = connection.responseCode
            if (status !in 200..299) {
                throw IllegalStateException(
                    when (status) {
                        429 -> "Search service is busy. Please wait a moment."
                        in 500..599 -> "Music catalog is temporarily unavailable."
                        else -> "Search request failed (HTTP $status)."
                    }
                )
            }

            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val results = JSONObject(response).optJSONArray("results") ?: return@withContext emptyList()
            val uniqueTracks = LinkedHashMap<Long, Track>()

            for (index in 0 until results.length()) {
                val item = results.optJSONObject(index) ?: continue
                val id = item.optLong("trackId")
                val title = item.optString("trackName").trim()
                val artist = item.optString("artistName").trim()
                val preview = item.optString("previewUrl").takeUnless { it.isBlank() || it == "null" }
                    ?: continue

                if (id <= 0L || title.isBlank() || artist.isBlank()) continue

                val artwork = item.optString("artworkUrl100")
                    .takeUnless { it.isBlank() || it == "null" }
                    ?.replace("100x100bb", "300x300bb")
                    .orEmpty()

                uniqueTracks.putIfAbsent(
                    id,
                    Track(
                        id = id,
                        title = title,
                        artist = artist,
                        artwork = artwork,
                        preview = preview,
                        album = item.optString("collectionName").orEmpty()
                    )
                )
            }
            uniqueTracks.values.toList().also { result ->
                synchronized(cache) { cache[cacheKey] = CachedResult(System.currentTimeMillis(), result) }
            }
        } finally {
            connection.disconnect()
        }
    }

    private const val MAX_CACHE_ENTRIES = 24
    private const val CACHE_TTL_MS = 10 * 60 * 1000L
}
