package com.musicplayerpro.v2

enum class MusicSort {
    TITLE,
    ARTIST,
    ALBUM,
    DURATION
}

object MusicSorter {

    fun sort(
        tracks: List<MusicTrack>,
        sortBy: MusicSort,
        ascending: Boolean = true
    ): List<MusicTrack> {

        val sorted = when (sortBy) {
            MusicSort.TITLE ->
                tracks.sortedBy { it.title.lowercase() }

            MusicSort.ARTIST ->
                tracks.sortedBy { it.artist.lowercase() }

            MusicSort.ALBUM ->
                tracks.sortedBy { it.album.lowercase() }

            MusicSort.DURATION ->
                tracks.sortedBy { it.duration }
        }

        return if (ascending) sorted else sorted.reversed()
    }
}
