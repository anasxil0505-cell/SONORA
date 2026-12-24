package com.sonora.music.data

import com.sonora.music.model.Track

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Persists the user's saved tracks locally on this device. */
class FavoritesStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("sonora_library", Context.MODE_PRIVATE)

    fun load(): List<Track> {
        val raw = preferences.getString(KEY_FAVORITES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val track = Track(
                        id = item.optLong("id"),
                        title = item.optString("title"),
                        artist = item.optString("artist"),
                        artwork = item.optString("artwork"),
                        preview = item.optString("preview"),
                        album = item.optString("album")
                    )
                    if (track.id > 0 && track.title.isNotBlank() && track.preview.isNotBlank()) {
                        add(track)
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun save(tracks: List<Track>) {
        val array = JSONArray()
        tracks.distinctBy { it.id }.forEach { track ->
            array.put(
                JSONObject().apply {
                    put("id", track.id)
                    put("title", track.title)
                    put("artist", track.artist)
                    put("artwork", track.artwork)
                    put("preview", track.preview)
                    put("album", track.album)
                }
            )
        }
        preferences.edit().putString(KEY_FAVORITES, array.toString()).apply()
    }

    companion object {
        private const val KEY_FAVORITES = "favorite_tracks_v1"
    }
}
