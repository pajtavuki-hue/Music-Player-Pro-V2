package com.musicplayerpro.v2

object Translations {

    private val hr = mapOf(
        "app_name" to "GLAZBENI PLAYER",
        "music" to "Glazba",
        "radio" to "Radio",
        "favorites" to "Favoriti",
        "playlists" to "Playliste",
        "settings" to "Postavke",
        "search" to "Pretraži pjesme...",
        "now_playing" to "SADA SVIRA",
        "artists" to "Izvođači",
        "albums" to "Albumi",
        "all_songs" to "Sve pjesme",
        "shuffle" to "Nasumično",
        "repeat" to "Ponavljanje",
        "equalizer" to "Ekvilizator",
        "sleep_timer" to "Sleep timer",
        "theme" to "Boja teme",
        "language" to "Jezik",
        "dark_mode" to "Tamni način",
        "no_songs" to "Nema pronađenih pjesama",
        "create_playlist" to "Nova playlista",
        "volume" to "Glasnoća",
        "recently_played" to "Nedavno slušano"
    )

    private val de = mapOf(
        "app_name" to "MUSIK PLAYER",
        "music" to "Musik",
        "radio" to "Radio",
        "favorites" to "Favoriten",
        "playlists" to "Wiedergabelisten",
        "settings" to "Einstellungen",
        "search" to "Musik suchen...",
        "now_playing" to "LÄUFT GERADE",
        "artists" to "Interpreten",
        "albums" to "Alben",
        "all_songs" to "Alle Titel",
        "shuffle" to "Zufallswiedergabe",
        "repeat" to "Wiederholen",
        "equalizer" to "Equalizer",
        "sleep_timer" to "Sleep-Timer",
        "theme" to "Designfarbe",
        "language" to "Sprache",
        "dark_mode" to "Dunkler Modus",
        "no_songs" to "Keine Musik gefunden",
        "create_playlist" to "Neue Playlist",
        "volume" to "Lautstärke",
        "recently_played" to "Zuletzt gespielt"
    )

    private val en = mapOf(
        "app_name" to "MUSIC PLAYER",
        "music" to "Music",
        "radio" to "Radio",
        "favorites" to "Favorites",
        "playlists" to "Playlists",
        "settings" to "Settings",
        "search" to "Search music...",
        "now_playing" to "NOW PLAYING",
        "artists" to "Artists",
        "albums" to "Albums",
        "all_songs" to "All songs",
        "shuffle" to "Shuffle",
        "repeat" to "Repeat",
        "equalizer" to "Equalizer",
        "sleep_timer" to "Sleep timer",
        "theme" to "Theme color",
        "language" to "Language",
        "dark_mode" to "Dark mode",
        "no_songs" to "No music found",
        "create_playlist" to "New playlist",
        "volume" to "Volume",
        "recently_played" to "Recently played"
    )

    fun get(key: String, language: String = "hr"): String {
        val dictionary = when (language.lowercase()) {
            "de" -> de
            "en" -> en
            else -> hr
        }

        return dictionary[key] ?: key
    }
}
