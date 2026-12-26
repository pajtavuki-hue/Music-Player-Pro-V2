package com.musicplayerpro.v2

import android.content.Context
import android.media.AudioManager

object VolumeManager {

    fun getVolume(context: Context): Int {
        val audioManager =
            context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    }

    fun getMaxVolume(context: Context): Int {
        val audioManager =
            context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        return audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    }

    fun setVolume(context: Context, volume: Int) {
        val audioManager =
            context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

        audioManager.setStreamVolume(
            AudioManager.STREAM_MUSIC,
            volume.coerceIn(0, maxVolume),
            0
        )
    }
}
