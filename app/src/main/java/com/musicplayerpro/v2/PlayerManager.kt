package com.musicplayerpro.v2

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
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

    private fun withController(action: (MediaController) -> Unit) {
        controllerFuture.addListener({
            try {
                action(controllerFuture.get())
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun onConnected(callback: () -> Unit) {
        controllerFuture.addListener({
            try {
                controllerFuture.get()
                callback()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, MoreExecutors.directExecutor())
    }

    fun playTrack(track: MusicTrack) {
        playTrack(track, listOf(track))
    }

    fun playTrack(track: MusicTrack, tracks: List<MusicTrack>) {
        withController { controller ->

            val mediaItems = tracks.map { musicTrack ->
                MediaItem.Builder()
                    .setMediaId(musicTrack.id.toString())
                    .setUri(musicTrack.uri)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(musicTrack.title)
                            .setArtist(musicTrack.artist)
                            .setAlbumTitle(musicTrack.album)
                            .build()
                    )
                    .build()
            }

            val selectedIndex = tracks.indexOfFirst {
                it.id == track.id
            }.coerceAtLeast(0)

            controller.setMediaItems(
                mediaItems,
                selectedIndex,
                0L
            )

            controller.prepare()
            controller.play()
        }
    }

    fun playRadio(streamUrl: String, stationName: String) {
        withController { controller ->

            val mediaItem = MediaItem.Builder()
                .setUri(streamUrl)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(stationName)
                        .setArtist("Internet Radio")
                        .build()
                )
                .build()

            controller.setMediaItem(mediaItem)
            controller.prepare()
            controller.play()
        }
    }

    fun pause() {
        withController { it.pause() }
    }

    fun resume() {
        withController { it.play() }
    }

    fun togglePlayPause() {
        withController { controller ->
            if (controller.isPlaying) {
                controller.pause()
            } else {
                controller.play()
            }
        }
    }

    fun isPlaying(): Boolean {
        return try {
            controllerFuture.isDone &&
                !controllerFuture.isCancelled &&
                controllerFuture.get().isPlaying
        } catch (e: Exception) {
            false
        }
    }

    fun getCurrentMediaItem(): MediaItem? {
        return try {
            if (controllerFuture.isDone &&
                !controllerFuture.isCancelled
            ) {
                controllerFuture.get().currentMediaItem
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun getCurrentPosition(): Long {
        return try {
            if (controllerFuture.isDone &&
                !controllerFuture.isCancelled
            ) {
                controllerFuture.get().currentPosition
            } else {
                0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    fun getDuration(): Long {
        return try {
            if (controllerFuture.isDone &&
                !controllerFuture.isCancelled
            ) {
                controllerFuture.get().duration
            } else {
                0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    fun seekTo(position: Long) {
        withController {
            it.seekTo(position.coerceAtLeast(0L))
        }
    }

    fun next() {
        withController {
            if (it.hasNextMediaItem()) {
                it.seekToNext()
            }
        }
    }

    fun previous() {
        withController {
            if (it.hasPreviousMediaItem()) {
                it.seekToPrevious()
            } else {
                it.seekTo(0L)
            }
        }
    }

    fun setShuffle(enabled: Boolean) {
        withController {
            it.shuffleModeEnabled = enabled
        }
    }

    fun setRepeatMode(mode: Int) {
        withController {
            it.repeatMode = when (mode) {
                1 -> Player.REPEAT_MODE_ONE
                2 -> Player.REPEAT_MODE_ALL
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun release() {
        MediaController.releaseFuture(controllerFuture)
    }
}
