package com.musicplayerpro.v2

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

object RadioPlaybackHelper {

    fun createMediaItem(station: RadioStation): MediaItem {

        val metadata = MediaMetadata.Builder()
            .setTitle(station.name)
            .setArtist(station.country)
            .setArtworkUri(
                station.logoUrl
                    .takeIf { it.isNotBlank() }
                    ?.let { Uri.parse(it) }
            )
            .build()

        return MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(station.streamUrl)
            .setMediaMetadata(metadata)
            .build()
    }
}
