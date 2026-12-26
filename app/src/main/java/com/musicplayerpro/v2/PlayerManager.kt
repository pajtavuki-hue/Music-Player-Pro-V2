package com.musicplayerpro.v2

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class PlayerManager(context: Context) {

    private val appContext = context.applicationContext

    private val sessionToken = SessionToken(
        appContext,
        ComponentName(
            appContext,
            PlaybackService::class.java
        )
    )

    private val controllerFuture:
        ListenableFuture<MediaController> =
        MediaController.Builder(
            appContext,
            sessionToken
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
                    .setUri(track.uri)
                    .setMediaMetadata(metadata)
                    .build()

                controller.setMediaItem(mediaItem)
                controller.prepare()
                controller.play()

            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun pause() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().pause()
            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun resume() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().play()
            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun next() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().seekToNext()
            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun previous() {
        controllerFuture.addListener({
            try {
                controllerFuture.get().seekToPrevious()
            } catch (exception: Exception) {
                exception.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun release() {
        MediaController.releaseFuture(controllerFuture)
    }
}
