package com.musicplayerpro.v2

data class RadioStation(
    val id: String,
    val name: String,
    val country: String,
    val countryCode: String,
    val genre: String,
    val streamUrl: String,
    val logoUrl: String,
    val homepage: String
)
