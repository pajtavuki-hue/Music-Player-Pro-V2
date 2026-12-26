package com.musicplayerpro.v2

object RadioCountryFilter {

    fun filter(
        stations: List<RadioStation>,
        countryCode: String
    ): List<RadioStation> {

        if (countryCode.isBlank() || countryCode == "ALL") {
            return stations
        }

        return stations.filter {
            it.countryCode.equals(countryCode, ignoreCase = true)
        }
    }

    fun getAvailableCountries(
        stations: List<RadioStation>
    ): List<String> {

        return stations
            .map { it.countryCode.uppercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }
}
