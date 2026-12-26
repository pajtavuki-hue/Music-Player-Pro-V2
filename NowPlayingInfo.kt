package com.musicplayerpro.v2

data class NowPlayingInfo(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val duration: Long = 0L,
    val position: Long = 0L,
    val isPlaying: Boolean = false,
    val isRadio: Boolean = false
) {
    val formattedPosition: String
        get() = formatTime(position)

    val formattedDuration: String
        get() = formatTime(duration)

    private fun formatTime(milliseconds: Long): String {
        val totalSeconds = (milliseconds / 1000L).coerceAtLeast(0L)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60

        return "%d:%02d".format(minutes, seconds)
    }
}
