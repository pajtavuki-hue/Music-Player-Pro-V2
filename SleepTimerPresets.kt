package com.musicplayerpro.v2

data class SleepTimerPreset(
    val label: String,
    val minutes: Int
)

object SleepTimerPresets {

    val presets = listOf(
        SleepTimerPreset("5 min", 5),
        SleepTimerPreset("10 min", 10),
        SleepTimerPreset("15 min", 15),
        SleepTimerPreset("20 min", 20),
        SleepTimerPreset("30 min", 30),
        SleepTimerPreset("45 min", 45),
        SleepTimerPreset("60 min", 60),
        SleepTimerPreset("90 min", 90),
        SleepTimerPreset("120 min", 120)
    )
}
