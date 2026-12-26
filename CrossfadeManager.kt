package com.musicplayerpro.v2

import androidx.media3.common.Player
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CrossfadeManager(
    private val player: Player
) {
    private var fadeJob: Job? = null

    var durationSeconds: Int = 5
        set(value) {
            field = value.coerceIn(1, 15)
        }

    fun startCrossfade(scope: CoroutineScope) {
        stopCrossfade()

        fadeJob = scope.launch(Dispatchers.Main) {
            while (isActive && player.isPlaying) {
                val duration = player.duration
                val position = player.currentPosition
                val remaining = duration - position

                if (duration > 0 &&
                    remaining <= durationSeconds * 1000L
                ) {
                    val steps = 20
                    val delayTime =
                        durationSeconds * 1000L / steps

                    for (step in 0..steps) {
                        if (!isActive) break

                        player.volume =
                            1f - (step.toFloat() / steps)

                        delay(delayTime)
                    }

                    player.volume = 1f
                    break
                }

                delay(250)
            }
        }
    }

    fun stopCrossfade() {
        fadeJob?.cancel()
        fadeJob = null

        player.volume = 1f
    }

    fun release() {
        stopCrossfade()
    }
}
