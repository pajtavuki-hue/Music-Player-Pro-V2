package com.musicplayerpro.v2

import android.media.audiofx.Equalizer
import android.media.audiofx.BassBoost
import android.media.audiofx.Virtualizer

class AudioEffectsManager {

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null

    fun initialize(audioSessionId: Int) {
        release()

        if (audioSessionId <= 0) return

        try {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
        } catch (_: Exception) {
            equalizer = null
        }

        try {
            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = true
            }
        } catch (_: Exception) {
            bassBoost = null
        }

        try {
            virtualizer = Virtualizer(0, audioSessionId).apply {
                enabled = true
            }
        } catch (_: Exception) {
            virtualizer = null
        }
    }

    fun getBandCount(): Int {
        return try {
            equalizer?.numberOfBands?.toInt() ?: 0
        } catch (_: Exception) {
            0
        }
    }

    fun getBandLevelRange(): Pair<Int, Int> {
        return try {
            val range = equalizer?.bandLevelRange
            if (range != null) {
                Pair(range[0].toInt(), range[1].toInt())
            } else {
                Pair(0, 0)
            }
        } catch (_: Exception) {
            Pair(0, 0)
        }
    }

    fun setBandLevel(band: Int, level: Int) {
        try {
            val eq = equalizer ?: return

            if (band in 0 until eq.numberOfBands.toInt()) {
                val range = eq.bandLevelRange

                eq.setBandLevel(
                    band.toShort(),
                    level.coerceIn(
                        range[0].toInt(),
                        range[1].toInt()
                    ).toShort()
                )
            }
        } catch (_: Exception) {
        }
    }

    fun getBandFrequency(band: Int): Int {
        return try {
            equalizer?.getCenterFreq(band.toShort())?.div(1000) ?: 0
        } catch (_: Exception) {
            0
        }
    }

    fun setBassBoost(strength: Int) {
        try {
            bassBoost?.setStrength(
                strength.coerceIn(0, 1000).toShort()
            )
        } catch (_: Exception) {
        }
    }

    fun setVirtualizer(strength: Int) {
        try {
            virtualizer?.setStrength(
                strength.coerceIn(0, 1000).toShort()
            )
        } catch (_: Exception) {
        }
    }

    fun setEnabled(enabled: Boolean) {
        try {
            equalizer?.enabled = enabled
            bassBoost?.enabled = enabled
            virtualizer?.enabled = enabled
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        }

        try {
            bassBoost?.release()
        } catch (_: Exception) {
        }

        try {
            virtualizer?.release()
        } catch (_: Exception) {
        }

        equalizer = null
        bassBoost = null
        virtualizer = null
    }
}
