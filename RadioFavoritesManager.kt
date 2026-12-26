package com.musicplayerpro.v2

import android.content.Context

object RadioFavoritesManager {

    private const val PREFS = "radio_favorites"
    private const val KEY_STATIONS = "favorite_station_ids"

    fun add(context: Context, stationId: String) {
        val favorites = getIds(context).toMutableSet()
        favorites.add(stationId)
        save(context, favorites)
    }

    fun remove(context: Context, stationId: String) {
        val favorites = getIds(context).toMutableSet()
        favorites.remove(stationId)
        save(context, favorites)
    }

    fun isFavorite(context: Context, stationId: String): Boolean {
        return stationId in getIds(context)
    }

    fun getIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_STATIONS, emptySet())
            ?.toSet() ?: emptySet()
    }

    private fun save(context: Context, favorites: Set<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_STATIONS, favorites)
            .apply()
    }
}
