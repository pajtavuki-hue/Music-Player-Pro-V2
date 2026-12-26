package com.musicplayerpro.v2

import android.content.Context
import org.json.JSONArray

object RecentlyPlayedManager {

    private const val PREFS = "recently_played"
    private const val KEY_TRACKS = "track_ids"
    private const val MAX_TRACKS = 30

    fun add(context: Context, trackId: Long) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        val tracks = getIds(context).toMutableList()

        tracks.remove(trackId)
        tracks.add(0, trackId)

        val limitedTracks = tracks.take(MAX_TRACKS)
        val json = JSONArray()

        limitedTracks.forEach {
            json.put(it)
        }

        prefs.edit()
            .putString(KEY_TRACKS, json.toString())
            .apply()
    }

    fun getIds(context: Context): List<Long> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val jsonString = prefs.getString(KEY_TRACKS, "[]") ?: "[]"

        return try {
            val json = JSONArray(jsonString)
            (0 until json.length()).mapNotNull { index ->
                json.optLong(index).takeIf { it > 0L }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_TRACKS)
            .apply()
    }
}
