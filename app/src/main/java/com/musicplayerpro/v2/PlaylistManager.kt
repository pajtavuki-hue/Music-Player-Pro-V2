package com.musicplayerpro.v2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class MusicPlaylist(
    val id: String,
    val name: String,
    val trackIds: List<Long>
)

class PlaylistManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "music_player_playlists",
        Context.MODE_PRIVATE
    )

    private fun loadJson(): JSONArray {
        return try {
            JSONArray(
                preferences.getString("playlists", "[]")
            )
        } catch (e: Exception) {
            JSONArray()
        }
    }

    private fun saveJson(array: JSONArray) {
        preferences.edit()
            .putString("playlists", array.toString())
            .apply()
    }

    fun getPlaylists(): List<MusicPlaylist> {
        val array = loadJson()

        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val tracks = item.optJSONArray("tracks")
                    ?: JSONArray()

                val ids = buildList {
                    for (j in 0 until tracks.length()) {
                        add(tracks.optLong(j))
                    }
                }

                add(
                    MusicPlaylist(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        trackIds = ids
                    )
                )
            }
        }
    }

    fun createPlaylist(name: String): String {
        if (name.isBlank()) return ""

        val array = loadJson()
        val id = System.currentTimeMillis().toString()

        val playlist = JSONObject().apply {
            put("id", id)
            put("name", name.trim())
            put("tracks", JSONArray())
        }

        array.put(playlist)
        saveJson(array)

        return id
    }

    fun addTrack(playlistId: String, trackId: Long) {
        updatePlaylist(playlistId) { playlist ->
            val tracks = playlist.optJSONArray("tracks")
                ?: JSONArray()

            val exists = (0 until tracks.length())
                .any { tracks.optLong(it) == trackId }

            if (!exists) tracks.put(trackId)

            playlist.put("tracks", tracks)
        }
    }

    fun removeTrack(playlistId: String, trackId: Long) {
        updatePlaylist(playlistId) { playlist ->
            val oldTracks = playlist.optJSONArray("tracks")
                ?: JSONArray()

            val newTracks = JSONArray()

            for (i in 0 until oldTracks.length()) {
                val id = oldTracks.optLong(i)
                if (id != trackId) newTracks.put(id)
            }

            playlist.put("tracks", newTracks)
        }
    }

    fun renamePlaylist(playlistId: String, newName: String) {
        if (newName.isBlank()) return

        updatePlaylist(playlistId) { playlist ->
            playlist.put("name", newName.trim())
        }
    }

    fun deletePlaylist(playlistId: String) {
        val oldArray = loadJson()
        val newArray = JSONArray()

        for (i in 0 until oldArray.length()) {
            val item = oldArray.getJSONObject(i)

            if (item.optString("id") != playlistId) {
                newArray.put(item)
            }
        }

        saveJson(newArray)
    }

    private fun updatePlaylist(
        playlistId: String,
        update: (JSONObject) -> Unit
    ) {
        val array = loadJson()

        for (i in 0 until array.length()) {
            val playlist = array.getJSONObject(i)

            if (playlist.optString("id") == playlistId) {
                update(playlist)
                break
            }
        }

        saveJson(array)
    }
}
