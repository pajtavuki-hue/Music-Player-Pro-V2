package com.musicplayerpro.v2

import android.content.Context

object LastPlayedManager {

    private const val PREFS = "last_played"
    private const val KEY_TRACK_ID = "track_id"
    private const val KEY_POSITION = "position"
    private const val KEY_TITLE = "title"
    private const val KEY_ARTIST = "artist"

    fun save(
        context: Context,
        track: MusicTrack,
        position: Long
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_TRACK_ID, track.id)
            .putLong(KEY_POSITION, position.coerceAtLeast(0L))
            .putString(KEY_TITLE, track.title)
            .putString(KEY_ARTIST, track.artist)
            .apply()
    }

    fun getTrackId(context: Context): Long {
        return prefs(context).getLong(KEY_TRACK_ID, -1L)
    }

    fun getPosition(context: Context): Long {
        return prefs(context).getLong(KEY_POSITION, 0L)
    }

    fun getTitle(context: Context): String {
        return prefs(context).getString(KEY_TITLE, "") ?: ""
    }

    fun getArtist(context: Context): String {
        return prefs(context).getString(KEY_ARTIST, "") ?: ""
    }

    fun clear(context: Context) {
        prefs(context).edit().clear().apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
