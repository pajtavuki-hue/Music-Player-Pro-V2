package com.musicplayerpro.v2

object MusicSearch {

    fun filter(
        tracks: List<MusicTrack>,
        query: String
    ): List<MusicTrack> {

        val searchText = query.trim()

        if (searchText.isEmpty()) {
            return tracks
        }

        return tracks.filter { track ->
            track.title.contains(searchText, ignoreCase = true) ||
            track.artist.contains(searchText, ignoreCase = true) ||
            track.album.contains(searchText, ignoreCase = true)
        }
    }
}
