package com.musicplayerpro.v2

import android.os.CountDownTimer

class SleepTimerManager(
    private val onTimerFinished: () -> Unit
) {
    private var timer: CountDownTimer? = null
    private var remainingMillis: Long = 0L

    val isActive: Boolean
        get() = timer != null

    fun start(minutes: Int) {
        cancel()

        if (minutes <= 0) return

        remainingMillis = minutes * 60_000L

        timer = object : CountDownTimer(remainingMillis, 1000L) {

            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
            }

            override fun onFinish() {
                timer = null
                remainingMillis = 0L
                onTimerFinished()
            }
        }.start()
    }

    fun cancel() {
        timer?.cancel()
        timer = null
        remainingMillis = 0L
    }

    fun getRemainingMillis(): Long {
        return remainingMillis
    }
}
