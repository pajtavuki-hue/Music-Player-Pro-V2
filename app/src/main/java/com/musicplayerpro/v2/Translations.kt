package com.musicplayerpro.v2

object Translations {

    private val texts = mapOf(
        "hr" to mapOf(
            "home" to "Početna",
            "music" to "Glazba",
            "radio" to "Radio",
            "favorites" to "Favoriti",
            "playlist" to "Playliste",
            "settings" to "Postavke",
            "now_playing" to "Sada svira",
            "artist" to "Izvođač",
            "albums" to "Albumi",
            "songs" to "Pjesme",
            "search" to "Pretraži",
            "no_music" to "Nema pronađene glazbe",
            "play" to "Reproduciraj",
            "pause" to "Pauziraj",
            "equalizer" to "Ekvilizator",
            "theme" to "Boja aplikacije",
            "background" to "Pozadina",
            "dark" to "Crna",
            "light" to "Bijela",
            "language" to "Jezik",
            "sleep_timer" to "Sleep timer",
            "bass_boost" to "Pojačanje basa",
            "create_playlist" to "Nova playlista",
            "add_favorite" to "Dodaj u favorite",
            "remove_favorite" to "Ukloni iz favorita"
        ),

        "de" to mapOf(
            "home" to "Startseite",
            "music" to "Musik",
            "radio" to "Radio",
            "favorites" to "Favoriten",
            "playlist" to "Wiedergabelisten",
            "settings" to "Einstellungen",
            "now_playing" to "Läuft gerade",
            "artist" to "Künstler",
            "albums" to "Alben",
            "songs" to "Titel",
            "search" to "Suchen",
            "no_music" to "Keine Musik gefunden",
            "play" to "Abspielen",
            "pause" to "Pause",
            "equalizer" to "Equalizer",
            "theme" to "App-Farbe",
            "background" to "Hintergrund",
            "dark" to "Schwarz",
            "light" to "Weiß",
            "language" to "Sprache",
            "sleep_timer" to "Sleep-Timer",
            "bass_boost" to "Bassverstärkung",
            "create_playlist" to "Neue Playlist",
            "add_favorite" to "Zu Favoriten hinzufügen",
            "remove_favorite" to "Aus Favoriten entfernen"
        ),

        "en" to mapOf(
            "home" to "Home",
            "music" to "Music",
            "radio" to "Radio",
            "favorites" to "Favorites",
            "playlist" to "Playlists",
            "settings" to "Settings",
            "now_playing" to "Now Playing",
            "artist" to "Artist",
            "albums" to "Albums",
            "songs" to "Songs",
            "search" to "Search",
            "no_music" to "No music found",
            "play" to "Play",
            "pause" to "Pause",
            "equalizer" to "Equalizer",
            "theme" to "App color",
            "background" to "Background",
            "dark" to "Black",
            "light" to "White",
            "language" to "Language",
            "sleep_timer" to "Sleep Timer",
            "bass_boost" to "Bass Boost",
            "create_playlist" to "New Playlist",
            "add_favorite" to "Add to Favorites",
            "remove_favorite" to "Remove from Favorites"
        )
    )

    fun get(key: String, language: String): String {
        return texts[language]?.get(key)
            ?: texts["en"]?.get(key)
            ?: key
    }
}
