package com.musicplayerpro.v2

object RadioSearch {

    fun filter(
        stations: List<RadioStation>,
        query: String,
        country: String? = null,
        genre: String? = null
    ): List<RadioStation> {

        return stations.filter { station ->

            val matchesQuery = query.isBlank() ||
                station.name.contains(query, ignoreCase = true) ||
                station.country.contains(query, ignoreCase = true) ||
                station.genre.contains(query, ignoreCase = true)

            val matchesCountry = country.isNullOrBlank() ||
                station.country.equals(country, ignoreCase = true)

            val matchesGenre = genre.isNullOrBlank() ||
                station.genre.contains(genre, ignoreCase = true)

            matchesQuery && matchesCountry && matchesGenre
        }
    }
}
