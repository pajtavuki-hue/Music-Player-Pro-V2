package com.musicplayerpro.v2

import android.os.CountDownTimer

class SleepTimer(
    private val onFinish: () -> Unit
) {

    private var timer: CountDownTimer? = null

    fun start(minutes: Int) {
        cancel()

        if (minutes <= 0) return

        val duration = minutes * 60_000L

        timer = object : CountDownTimer(duration, 1000L) {

            override fun onTick(millisUntilFinished: Long) {
                // Remaining time can be displayed in the UI.
            }

            override fun onFinish() {
                timer = null
                onFinish.invoke()
            }
        }.start()
    }

    fun cancel() {
        timer?.cancel()
        timer = null
    }

    fun isActive(): Boolean {
        return timer != null
    }
}
