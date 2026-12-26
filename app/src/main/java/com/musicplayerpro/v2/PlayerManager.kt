package com.musicplayerpro.v2

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import android.content.ComponentName
import android.content.Context
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class PlayerManager(context: Context) {

    private val appContext = context.applicationContext

    private val controllerFuture: ListenableFuture<MediaController> =
        MediaController.Builder(
            appContext,
            SessionToken(
                appContext,
                ComponentName(appContext, PlaybackService::class.java)
            )
        ).buildAsync()

    fun playTrack(track: MusicTrack) {
        controllerFuture.addListener({
            try {
                val controller = controllerFuture.get()

                val metadata = MediaMetadata.Builder()
                    .setTitle(track.title)
                    .setArtist(track.artist)
                    .setAlbumTitle(track.album)
                    .build()

                val mediaItem = MediaItem.Builder()
                    .setMediaId(track.id.toString())
                    .setUri(track.contentUri)
                    .setMediaMetadata(metadata)
                    .build()

                controller.setMediaItem(mediaItem)
                controller.prepare()
                controller.play()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun playRadio(streamUrl: String, stationName: String) {
        controllerFuture.addListener({
            try {
                val controller = controllerFuture.get()

                val mediaItem = MediaItem.Builder()
                    .setUri(streamUrl)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(stationName)
                            .setArtist("Radio")
                            .build()
                    )
                    .build()

                controller.setMediaItem(mediaItem)
                controller.prepare()
                controller.play()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun pause() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().pause()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun resume() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().play()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun next() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().seekToNext()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun previous() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().seekToPrevious()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun release() {
        MediaController.releaseFuture(controllerFuture)
    }
}
