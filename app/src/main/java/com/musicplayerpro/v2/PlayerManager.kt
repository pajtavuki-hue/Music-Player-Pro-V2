package com.musicplayerpro.v2

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class PlayerManager(context: Context) {

    private val controllerFuture: ListenableFuture<MediaController> =
        MediaController.Builder(
            context.applicationContext,
            SessionToken(
                context.applicationContext,
                ComponentName(
                    context.applicationContext,
                    PlaybackService::class.java
                )
            )
        ).buildAsync()

    fun playTrack(track: MusicTrack) {
        controllerFuture.addListener({
            try {
                val controller = controllerFuture.get()

                val mediaItem = MediaItem.fromUri(track.uri)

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

                val mediaItem = MediaItem.fromUri(streamUrl)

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
