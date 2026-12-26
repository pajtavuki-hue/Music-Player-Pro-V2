package com.musicplayerpro.v2

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.util.Log

class AudioEffectsManager {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null

    private var audioSessionId: Int = 0

    fun initialize(sessionId: Int) {
        release()

        if (sessionId == 0) return

        audioSessionId = sessionId

        try {
            equalizer = Equalizer(0, sessionId).apply {
                enabled = true
            }

            bassBoost = BassBoost(0, sessionId).apply {
                enabled = true
            }

            virtualizer = Virtualizer(0, sessionId).apply {
                enabled = true
            }

        } catch (e: Exception) {
            Log.e("AudioEffects", "Initialization failed", e)
            release()
        }
    }

    fun getBandCount(): Int {
        return try {
            equalizer?.numberOfBands?.toInt() ?: 0
        } catch (e: Exception) {
            0
        }
    }

    fun getBandLevelRange(): Pair<Int, Int> {
        val range = equalizer?.bandLevelRange
        return if (range != null) {
            Pair(range[0].toInt(), range[1].toInt())
        } else {
            Pair(0, 0)
        }
    }

    fun setBandLevel(band: Int, level: Int) {
        try {
            val eq = equalizer ?: return

            if (band in 0 until eq.numberOfBands.toInt()) {
                val range = eq.bandLevelRange

                val safeLevel = level.coerceIn(
                    range[0].toInt(),
                    range[1].toInt()
                )

                eq.setBandLevel(
                    band.toShort(),
                    safeLevel.toShort()
                )
            }
        } catch (e: Exception) {
            Log.e("AudioEffects", "Band adjustment failed", e)
        }
    }

    fun getBandFrequency(band: Int): Int {
        return try {
            (equalizer?.getCenterFreq(band.toShort()) ?: 0) / 1000
        } catch (e: Exception) {
            0
        }
    }

    fun setBassBoost(strength: Int) {
        try {
            val boost = bassBoost ?: return

            val value = strength.coerceIn(
                0,
                boost.roundedStrength.toInt().coerceAtLeast(1000)
            )

            boost.setStrength(value.toShort())
        } catch (e: Exception) {
            Log.e("AudioEffects", "Bass Boost failed", e)
        }
    }

    fun setVirtualizer(strength: Int) {
        try {
            val effect = virtualizer ?: return

            val value = strength.coerceIn(
                0,
                effect.roundedStrength.toInt().coerceAtLeast(1000)
            )

            effect.setStrength(value.toShort())
        } catch (e: Exception) {
            Log.e("AudioEffects", "Virtualizer failed", e)
        }
    }

    fun release() {
        try {
            equalizer?.release()
            bassBoost?.release()
            virtualizer?.release()
        } catch (e: Exception) {
            Log.e("AudioEffects", "Release failed", e)
        }

        equalizer = null
        bassBoost = null
        virtualizer = null
        audioSessionId = 0
    }
}
