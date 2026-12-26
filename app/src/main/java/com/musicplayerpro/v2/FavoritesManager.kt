package com.musicplayerpro.v2

import android.content.Context

class FavoritesManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "music_player_favorites",
        Context.MODE_PRIVATE
    )

    // LOCAL MUSIC FAVORITES

    fun addTrack(track: MusicTrack) {
        val favorites = getTrackIds().toMutableSet()
        favorites.add(track.id.toString())

        preferences.edit()
            .putStringSet("tracks", favorites)
            .apply()
    }

    fun removeTrack(track: MusicTrack) {
        val favorites = getTrackIds().toMutableSet()
        favorites.remove(track.id.toString())

        preferences.edit()
            .putStringSet("tracks", favorites)
            .apply()
    }

    fun isTrackFavorite(track: MusicTrack): Boolean {
        return getTrackIds().contains(track.id.toString())
    }

    fun getTrackIds(): Set<String> {
        return preferences.getStringSet(
            "tracks",
            emptySet()
        )?.toSet() ?: emptySet()
    }

    // RADIO FAVORITES

    fun addRadio(station: RadioStation) {
        val favorites = getRadioIds().toMutableSet()
        favorites.add(station.id)

        preferences.edit()
            .putStringSet("radio", favorites)
            .apply()
    }

    fun removeRadio(station: RadioStation) {
        val favorites = getRadioIds().toMutableSet()
        favorites.remove(station.id)

        preferences.edit()
            .putStringSet("radio", favorites)
            .apply()
    }

    fun isRadioFavorite(station: RadioStation): Boolean {
        return getRadioIds().contains(station.id)
    }

    fun getRadioIds(): Set<String> {
        return preferences.getStringSet(
            "radio",
            emptySet()
        )?.toSet() ?: emptySet()
    }
}
