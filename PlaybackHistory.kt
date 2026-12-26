package com.musicplayerpro.v2

import android.content.Context
import org.json.JSONArray

object PlaybackHistory {

    private const val PREFS = "playback_history"
    private const val KEY_HISTORY = "history"
    private const val MAX_HISTORY = 100

    fun add(context: Context, track: MusicTrack) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        val history = getIds(context).toMutableList()

        history.remove(track.id)
        history.add(0, track.id)

        val json = JSONArray()
        history.take(MAX_HISTORY).forEach { json.put(it) }

        prefs.edit()
            .putString(KEY_HISTORY, json.toString())
            .apply()
    }

    fun getIds(context: Context): List<Long> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        return try {
            val json = JSONArray(prefs.getString(KEY_HISTORY, "[]") ?: "[]")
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
            .remove(KEY_HISTORY)
            .apply()
    }
}
