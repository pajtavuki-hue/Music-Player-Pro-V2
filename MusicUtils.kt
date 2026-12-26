package com.musicplayerpro.v2

import java.util.Locale

object MusicUtils {

    fun formatDuration(milliseconds: Long): String {
        if (milliseconds <= 0L) return "0:00"

        val totalSeconds = milliseconds / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return if (hours > 0) {
            String.format(
                Locale.getDefault(),
                "%d:%02d:%02d",
                hours,
                minutes,
                seconds
            )
        } else {
            String.format(
                Locale.getDefault(),
                "%d:%02d",
                minutes,
                seconds
            )
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"

        val megabytes = bytes / (1024.0 * 1024.0)

        return String.format(
            Locale.getDefault(),
            "%.1f MB",
            megabytes
        )
    }

    fun formatBitrate(bitsPerSecond: Int): String {
        if (bitsPerSecond <= 0) return "Unknown"

        return "${bitsPerSecond / 1000} kbps"
    }

    fun formatFrequency(hertz: Int): String {
        return if (hertz >= 1000) {
            String.format(
                Locale.getDefault(),
                "%.1f kHz",
                hertz / 1000.0
            )
        } else {
            "$hertz Hz"
        }
    }
}
