package com.musicplayerpro.v2

object RadioGenreFilter {

    fun filter(
        stations: List<RadioStation>,
        genre: String
    ): List<RadioStation> {

        if (genre.isBlank() || genre.equals("Sve", true)) {
            return stations
        }

        return stations.filter { station ->
            station.genre
                .split(",", ";")
                .any {
                    it.trim().contains(genre, ignoreCase = true)
                }
        }
    }

    fun getAvailableGenres(
        stations: List<RadioStation>
    ): List<String> {

        return stations
            .flatMap { it.genre.split(",", ";") }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .sortedBy { it.lowercase() }
    }
}
