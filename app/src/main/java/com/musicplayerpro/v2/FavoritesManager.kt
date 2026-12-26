package com.musicplayerpro.v2

import android.content.Context

object FavoritesManager {

    private const val PREFS = "music_player_favorites"
    private const val TRACKS = "favorite_tracks"
    private const val RADIO = "favorite_radio"

    private fun getPrefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun add(context: Context, trackId: String) {
        val favorites = getTrackIds(context).toMutableSet()
        favorites.add(trackId)

        getPrefs(context).edit()
            .putStringSet(TRACKS, favorites)
            .apply()
    }

    fun remove(context: Context, trackId: String) {
        val favorites = getTrackIds(context).toMutableSet()
        favorites.remove(trackId)

        getPrefs(context).edit()
            .putStringSet(TRACKS, favorites)
            .apply()
    }

    fun isFavorite(context: Context, trackId: String): Boolean {
        return trackId in getTrackIds(context)
    }

    fun getTrackIds(context: Context): Set<String> {
        return getPrefs(context)
            .getStringSet(TRACKS, emptySet())
            ?.toSet() ?: emptySet()
    }

    fun addRadio(context: Context, stationId: String) {
        val favorites = getRadioIds(context).toMutableSet()
        favorites.add(stationId)

        getPrefs(context).edit()
            .putStringSet(RADIO, favorites)
            .apply()
    }

    fun removeRadio(context: Context, stationId: String) {
        val favorites = getRadioIds(context).toMutableSet()
        favorites.remove(stationId)

        getPrefs(context).edit()
            .putStringSet(RADIO, favorites)
            .apply()
    }

    fun isRadioFavorite(context: Context, stationId: String): Boolean {
        return stationId in getRadioIds(context)
    }

    fun getRadioIds(context: Context): Set<String> {
        return getPrefs(context)
            .getStringSet(RADIO, emptySet())
            ?.toSet() ?: emptySet()
    }
}
