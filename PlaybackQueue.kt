package com.musicplayerpro.v2

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

object PlaybackQueue {

    fun createMediaItems(tracks: List<MusicTrack>): List<MediaItem> {
        return tracks.map { track ->

            val metadata = MediaMetadata.Builder()
                .setTitle(track.title)
                .setArtist(track.artist)
                .setAlbumTitle(track.album)
                .build()

            MediaItem.Builder()
                .setMediaId(track.id.toString())
                .setUri(track.uri)
                .setMediaMetadata(metadata)
                .build()
        }
    }

    fun findTrackIndex(
        tracks: List<MusicTrack>,
        trackId: Long
    ): Int {
        return tracks.indexOfFirst { it.id == trackId }
    }
}
