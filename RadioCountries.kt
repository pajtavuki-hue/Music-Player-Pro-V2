package com.musicplayerpro.v2

data class RadioCountry(
    val name: String,
    val code: String,
    val flag: String
)

object RadioCountries {

    val countries = listOf(
        RadioCountry("Hrvatska", "HR", "🇭🇷"),
        RadioCountry("Bosna i Hercegovina", "BA", "🇧🇦"),
        RadioCountry("Srbija", "RS", "🇷🇸"),
        RadioCountry("Slovenija", "SI", "🇸🇮"),
        RadioCountry("Crna Gora", "ME", "🇲🇪"),
        RadioCountry("Sjeverna Makedonija", "MK", "🇲🇰"),
        RadioCountry("Austrija", "AT", "🇦🇹"),
        RadioCountry("Njemačka", "DE", "🇩🇪"),
        RadioCountry("Švicarska", "CH", "🇨🇭")
    )
}
