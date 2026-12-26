package com.musicplayerpro.v2

object MusicCollections {

    fun getArtists(tracks: List<MusicTrack>): List<String> {
        return tracks
            .map { it.artist }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }

    fun getAlbums(tracks: List<MusicTrack>): List<String> {
        return tracks
            .map { it.album }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }

    fun getTracksByArtist(
        tracks: List<MusicTrack>,
        artist: String
    ): List<MusicTrack> {
        return tracks.filter {
            it.artist.equals(artist, ignoreCase = true)
        }
    }

    fun getTracksByAlbum(
        tracks: List<MusicTrack>,
        album: String
    ): List<MusicTrack> {
        return tracks.filter {
            it.album.equals(album, ignoreCase = true)
        }
    }
}
