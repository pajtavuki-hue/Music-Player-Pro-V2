package com.musicplayerpro.v2

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class MusicPlaylist(
    val id: String,
    val name: String,
    val trackIds: List<Long> = emptyList()
)

object PlaylistManager {

    private const val PREFS = "music_playlists"
    private const val KEY = "playlists"

    private fun getPrefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getPlaylists(context: Context): List<MusicPlaylist> {
        val raw = getPrefs(context).getString(KEY, "[]") ?: "[]"

        return try {
            val array = JSONArray(raw)

            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val ids = item.optJSONArray("trackIds") ?: JSONArray()

                MusicPlaylist(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    trackIds = (0 until ids.length()).map {
                        ids.getLong(it)
                    }
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun create(
        context: Context,
        name: String
    ): MusicPlaylist? {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return null

        val playlists = getPlaylists(context).toMutableList()

        val playlist = MusicPlaylist(
            id = System.currentTimeMillis().toString(),
            name = cleanName
        )

        playlists.add(playlist)
        save(context, playlists)

        return playlist
    }

    fun rename(
        context: Context,
        playlistId: String,
        newName: String
    ) {
        val cleanName = newName.trim()
        if (cleanName.isBlank()) return

        val updated = getPlaylists(context).map {
            if (it.id == playlistId) it.copy(name = cleanName) else it
        }

        save(context, updated)
    }

    fun delete(context: Context, playlistId: String) {
        save(
            context,
            getPlaylists(context).filterNot { it.id == playlistId }
        )
    }

    fun addTrack(
        context: Context,
        playlistId: String,
        trackId: Long
    ) {
        val updated = getPlaylists(context).map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(
                    trackIds = (playlist.trackIds + trackId).distinct()
                )
            } else playlist
        }

        save(context, updated)
    }

    fun removeTrack(
        context: Context,
        playlistId: String,
        trackId: Long
    ) {
        val updated = getPlaylists(context).map { playlist ->
            if (playlist.id == playlistId) {
                playlist.copy(
                    trackIds = playlist.trackIds.filterNot { it == trackId }
                )
            } else playlist
        }

        save(context, updated)
    }

    private fun save(
        context: Context,
        playlists: List<MusicPlaylist>
    ) {
        val array = JSONArray()

        playlists.forEach { playlist ->
            val ids = JSONArray()

            playlist.trackIds.forEach { ids.put(it) }

            array.put(
                JSONObject().apply {
                    put("id", playlist.id)
                    put("name", playlist.name)
                    put("trackIds", ids)
                }
            )
        }

        getPrefs(context).edit()
            .putString(KEY, array.toString())
            .apply()
    }
}
