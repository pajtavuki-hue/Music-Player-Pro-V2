package com.musicplayerpro.v2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

private val Background = Color(0xFF080808)
private val CardColor = Color(0xFF181818)
private val SecondaryText = Color(0xFFAAAAAA)

private data class RadioCountry(
    val code: String,
    val name: String
)

@Composable
fun MusicPlayerApp() {

    val context = LocalContext.current
    val player = remember { PlayerManager(context) }

    val prefs = remember {
        context.getSharedPreferences(
            "music_player_settings",
            android.content.Context.MODE_PRIVATE
        )
    }

    val accents = listOf(
        Color(0xFFFF2020),
        Color(0xFF168BFF),
        Color(0xFF00C878),
        Color(0xFFAA55FF),
        Color(0xFFFF9800)
    )

    val accentNames = listOf(
        "Crvena",
        "Plava",
        "Zelena",
        "Ljubičasta",
        "Narančasta"
    )

    var accentIndex by remember {
        mutableIntStateOf(
            prefs.getInt("accent_index", 0).coerceIn(0, accents.lastIndex)
        )
    }

    var language by remember {
        mutableStateOf(
            prefs.getString("language", "HR") ?: "HR"
        )
    }

    val accent = accents[accentIndex]

    val countries = listOf(
        RadioCountry("AT", "Austrija"),
        RadioCountry("BA", "BiH"),
        RadioCountry("HR", "Hrvatska"),
        RadioCountry("ME", "Crna Gora"),
        RadioCountry("MK", "Sjeverna Makedonija"),
        RadioCountry("RS", "Srbija"),
        RadioCountry("SI", "Slovenija")
    )

    val tabNames = when (language) {
        "DE" -> listOf(
            "Start", "Musik", "Radio",
            "Favoriten", "Playlists", "Mehr"
        )
        "EN" -> listOf(
            "Home", "Music", "Radio",
            "Favorites", "Playlists", "More"
        )
        else -> listOf(
            "Početna", "Glazba", "Radio",
            "Favoriti", "Playliste", "Više"
        )
    }

    val labels = when (language) {
        "DE" -> listOf(
            "Meine Musik",
            "Musik auf dem Gerät",
            "Titel suchen",
            "Internetradio",
            "Radiosender suchen",
            "Alle Sender",
            "Keine Sender gefunden",
            "Favoriten",
            "Meine Playlists",
            "Einstellungen",
            "Akzentfarbe",
            "Sprache",
            "Wird gerade gespielt",
            "Titel auswählen",
            "Darstellung",
            "Sender werden geladen...",
            "Land auswählen",
            "Songs",
            "Sender",
            "Musikbibliothek"
        )

        "EN" -> listOf(
            "My Music",
            "Music on device",
            "Search songs",
            "Internet Radio",
            "Search radio stations",
            "All stations",
            "No stations found",
            "Favorites",
            "My Playlists",
            "Settings",
            "Accent color",
            "Language",
            "Now playing",
            "Select a song",
            "Appearance",
            "Loading stations...",
            "Select country",
            "Songs",
            "Stations",
            "Music library"
        )

        else -> listOf(
            "Moja glazba",
            "Glazba na uređaju",
            "Pretraži pjesme",
            "Internetski radio",
            "Pretraži radio stanice",
            "Sve stanice",
            "Nema pronađenih stanica",
            "Favoriti",
            "Moje playliste",
            "Postavke",
            "Boja sučelja",
            "Jezik",
            "Trenutno se reproducira",
            "Odaberi pjesmu",
            "Izgled",
            "Učitavanje stanica...",
            "Odaberi državu",
            "Pjesme",
            "Stanice",
            "Glazbena biblioteka"
        )
    }

    var tracks by remember {
        mutableStateOf<List<MusicTrack>>(emptyList())
    }

    var stations by remember {
        mutableStateOf<List<RadioStation>>(emptyList())
    }

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    var search by remember {
        mutableStateOf("")
    }

    var radioSearch by remember {
        mutableStateOf("")
    }

    var countryCode by remember {
        mutableStateOf("")
    }

    var isPlaying by remember {
        mutableStateOf(false)
    }

    var currentTitle by remember {
        mutableStateOf("Music Player Pro")
    }

    var currentArtist by remember {
        mutableStateOf("Odaberi pjesmu")
    }

    var position by remember {
        mutableFloatStateOf(0f)
    }

    var duration by remember {
        mutableFloatStateOf(0f)
    }

    var loadingRadio by remember {
        mutableStateOf(false)
    }

    var shuffle by remember {
        mutableStateOf(false)
    }

    var repeatMode by remember {
        mutableIntStateOf(0)
    }

    fun changeAccent(index: Int) {
        accentIndex = index
        prefs.edit()
            .putInt("accent_index", index)
            .apply()
    }

    fun changeLanguage(value: String) {
        language = value
        prefs.edit()
            .putString("language", value)
            .apply()
    }

    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }

    LaunchedEffect(Unit) {
        player.onConnected {
            tracks = MusicLibrary.loadTracks(context)
        }
    }

    LaunchedEffect(player) {
        while (true) {
            isPlaying = player.isPlaying()

            val item = player.getCurrentMediaItem()

            if (item != null) {
                currentTitle =
                    item.mediaMetadata.title?.toString() ?: "Unknown"

                currentArtist =
                    item.mediaMetadata.artist?.toString() ?: ""

                duration = player.getDuration()
                    .coerceAtLeast(0L)
                    .toFloat()

                position = player.getCurrentPosition()
                    .coerceAtLeast(0L)
                    .toFloat()
            }

            delay(500)
        }
    }

    LaunchedEffect(selectedTab, radioSearch, countryCode) {

        if (selectedTab == 2) {

            loadingRadio = true
            delay(350)

            stations = try {

                if (countryCode.isNotBlank()) {

                    RadioBrowser.searchStations(
                        query = radioSearch,
                        countryCode = countryCode,
                        limit = 100
                    ).sortedBy { it.name.lowercase() }

                } else {

                    coroutineScope {

                        countries.map { country ->
                            async {
                                RadioBrowser.searchStations(
                                    query = radioSearch,
                                    countryCode = country.code,
                                    limit = 100
                                )
                            }
                        }.awaitAll()
                            .flatten()
                            .distinctBy { it.id }
                            .sortedWith(
                                compareBy<RadioStation>(
                                    { it.countryCode },
                                    { it.name.lowercase() }
                                )
                            )
                    }
                }

            } catch (e: Exception) {
                emptyList()
            }

            loadingRadio = false
        }
    }

    val filteredTracks = remember(tracks, search) {
        tracks.filter {
            it.title.contains(search, true) ||
                it.artist.contains(search, true) ||
                it.album.contains(search, true)
        }
    }

    Scaffold(
        containerColor = Background,

        bottomBar = {

            NavigationBar(
                containerColor = Color(0xFF101010),
                contentColor = Color.White
            ) {

                val icons = listOf(
                    Icons.Default.Home,
                    Icons.Default.MusicNote,
                    Icons.Default.Radio,
                    Icons.Default.Favorite,
                    Icons.Default.QueueMusic,
                    Icons.Default.MoreHoriz
                )

                icons.forEachIndexed { index, icon ->

                    NavigationBarItem(
                        selected = selectedTab == index,

                        onClick = {
                            selectedTab = index
                        },

                        icon = {
                            Icon(
                                icon,
                                contentDescription = tabNames[index]
                            )
                        },

                        label = {
                            Text(
                                tabNames[index],
                                fontSize = 9.sp,
                                maxLines = 1
                            )
                        },

                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = accent,
                            selectedTextColor = accent,
                            indicatorColor = accent.copy(alpha = 0.15f),
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText
                        )
                    )
                }
            }
        }

    ) { padding ->

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
                .padding(horizontal = 16.dp)
        ) {

            // HEADER

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    Modifier
                        .size(45.dp)
                        .background(
                            Color(0xFF220707),
                            RoundedCornerShape(14.dp)
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(Modifier.width(11.dp))

                Column(Modifier.weight(1f)) {

                    Text(
                        "MUSIC PLAYER",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "PRO V2",
                        color = accent,
                        fontSize = 11.sp,
                        letterSpacing = 3.sp
                    )
                }

                IconButton(
                    onClick = {
                        selectedTab = 5
                    }
                ) {

                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = Color.White
                    )
                }
            }

            when (selectedTab) {

                // HOME

                0 -> {

                    Text(
                        "MUSIC PLAYER PRO V2",
                        color = accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        if (language == "DE") "Deine Musik. Dein Sound."
                        else if (language == "EN") "Your music. Your sound."
                        else "Tvoja glazba. Tvoj zvuk.",
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(18.dp))

                    HomeCard(
                        title = labels[0],
                        subtitle = "${tracks.size} ${labels[17]}",
                        icon = Icons.Default.MusicNote,
                        accent = accent
                    ) {
                        selectedTab = 1
                    }

                    Spacer(Modifier.height(10.dp))

                    HomeCard(
                        title = labels[3],
                        subtitle = labels[18],
                        icon = Icons.Default.Radio,
                        accent = accent
                    ) {
                        selectedTab = 2
                    }

                    Spacer(Modifier.height(10.dp))

                    HomeCard(
                        title = labels[7],
                        subtitle = if (language == "DE") "Gespeicherte Titel"
                        else if (language == "EN") "Saved songs"
                        else "Spremljene pjesme",
                        icon = Icons.Default.Favorite,
                        accent = accent
                    ) {
                        selectedTab = 3
                    }

                    Spacer(Modifier.height(10.dp))

                    HomeCard(
                        title = labels[8],
                        subtitle = if (language == "DE") "Deine Sammlungen"
                        else if (language == "EN") "Your collections"
                        else "Tvoje kolekcije",
                        icon = Icons.Default.QueueMusic,
                        accent = accent
                    ) {
                        selectedTab = 4
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        labels[19],
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }

                // MUSIC

                1 -> {

                    Text(
                        labels[0].uppercase(),
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(labels[2], color = SecondaryText)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                null,
                                tint = accent
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = accent,
                            unfocusedBorderColor = Color.DarkGray
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "${tracks.size} ${labels[17]}",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )

                    LazyColumn(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {

                        items(
                            filteredTracks,
                            key = { it.id }
                        ) { track ->

                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        CardColor,
                                        RoundedCornerShape(13.dp)
                                    )
                                    .clickable {
                                        player.playTrack(track, tracks)
                                    }
                                    .padding(13.dp),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.MusicNote,
                                    null,
                                    tint = accent,
                                    modifier = Modifier.size(30.dp)
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(Modifier.weight(1f)) {

                                    Text(
                                        track.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        track.artist,
                                        color = SecondaryText,
                                        fontSize = 12.sp
                                    )
                                }

                                Icon(
                                    Icons.Default.PlayArrow,
                                    null,
                                    tint = accent
                                )
                            }
                        }
                    }
                }

                // RADIO

                2 -> {

                    Text(
                        labels[3].uppercase(),
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = radioSearch,
                        onValueChange = { radioSearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(labels[4], color = SecondaryText)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                null,
                                tint = accent
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = accent,
                            unfocusedBorderColor = Color.DarkGray
                        )
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),

                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {

                        FilterChip(
                            selected = countryCode.isEmpty(),
                            onClick = { countryCode = "" },
                            label = { Text(labels[5]) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accent.copy(alpha = 0.2f),
                                selectedLabelColor = accent
                            )
                        )

                        countries.forEach { country ->

                            FilterChip(
                                selected = countryCode == country.code,
                                onClick = {
                                    countryCode = country.code
                                },
                                label = {
                                    Text(country.name)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.2f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (loadingRadio) {

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {

                            CircularProgressIndicator(
                                color = accent,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                    }

                    LazyColumn(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {

                        items(
                            stations,
                            key = { it.id }
                        ) { station ->

                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        CardColor,
                                        RoundedCornerShape(13.dp)
                                    )
                                    .clickable {
                                        player.playRadio(
                                            station.streamUrl,
                                            station.name
                                        )
                                    }
                                    .padding(13.dp),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.Radio,
                                    null,
                                    tint = accent,
                                    modifier = Modifier.size(30.dp)
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(Modifier.weight(1f)) {

                                    Text(
                                        station.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        "${station.country} • ${station.genre}",
                                        color = SecondaryText,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Icon(
                                    Icons.Default.PlayArrow,
                                    null,
                                    tint = accent
                                )
                            }
                        }
                    }

                    if (!loadingRadio && stations.isEmpty()) {

                        Text(
                            labels[6],
                            color = SecondaryText
                        )
                    }
                }

                // FAVORITES

                3 -> {

                    Text(
                        labels[7].uppercase(),
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    val favorites = tracks.filter {
                        FavoritesManager.isFavorite(
                            context,
                            it.id.toString()
                        )
                    }

                    LazyColumn(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {

                        items(
                            favorites,
                            key = { it.id }
                        ) { track ->

                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(
                                        CardColor,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        player.playTrack(track, tracks)
                                    }
                                    .padding(13.dp),

                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.Favorite,
                                    null,
                                    tint = accent
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(Modifier.weight(1f)) {

                                    Text(
                                        track.title,
                                        color = Color.White
                                    )

                                    Text(
                                        track.artist,
                                        color = SecondaryText,
                                        fontSize = 12.sp
                                    )
                                }

                                Icon(
                                    Icons.Default.PlayArrow,
                                    null,
                                    tint = accent
                                )
                            }
                        }
                    }
                }

                // PLAYLISTS

                4 -> {

                    Text(
                        labels[8].uppercase(),
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(15.dp))

                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                CardColor,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(20.dp)
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Icon(
                                Icons.Default.QueueMusic,
                                null,
                                tint = accent,
                                modifier = Modifier.size(45.dp)
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                if (language == "DE") "Playlist-Verwaltung"
                                else if (language == "EN") "Playlist manager"
                                else "Upravljanje playlistama",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                if (language == "DE")
                                    "Die Playlist-Funktion wird separat ergänzt."
                                else if (language == "EN")
                                    "Playlist creation will be added separately."
                                else
                                    "Izrada i spremanje playlista bit će dodana zasebno.",
                                color = SecondaryText,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // MORE / SETTINGS

                5 -> {

                    Text(
                        labels[9].uppercase(),
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        labels[14],
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        labels[10],
                        color = SecondaryText,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {

                        accents.forEachIndexed { index, color ->

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {

                                Box(
                                    Modifier
                                        .size(43.dp)
                                        .background(color, CircleShape)
                                        .clickable {
                                            changeAccent(index)
                                        },

                                    contentAlignment = Alignment.Center
                                ) {

                                    if (accentIndex == index) {

                                        Icon(
                                            Icons.Default.Check,
                                            null,
                                            tint = Color.White
                                        )
                                    }
                                }

                                Text(
                                    accentNames[index],
                                    color = SecondaryText,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(28.dp))

                    Text(
                        labels[11],
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        listOf("HR", "DE", "EN").forEach { lang ->

                            FilterChip(
                                selected = language == lang,
                                onClick = {
                                    changeLanguage(lang)
                                },
                                label = {
                                    Text(lang)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.2f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(30.dp))

                    Text(
                        "MUSIC PLAYER PRO V2",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Premium Music Experience",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }
            }

            // MINI PLAYER

            if (selectedTab != 5) {

                HorizontalDivider(
                    color = Color.DarkGray,
                    modifier = Modifier.padding(vertical = 7.dp)
                )

                Text(
                    labels[12].uppercase(),
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        Modifier
                            .size(43.dp)
                            .background(
                                Color(0xFF250808),
                                RoundedCornerShape(10.dp)
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            Icons.Default.MusicNote,
                            null,
                            tint = accent,
                            modifier = Modifier.size(27.dp)
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(Modifier.weight(1f)) {

                        Text(
                            currentTitle,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            currentArtist,
                            color = SecondaryText,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = {
                            player.previous()
                        }
                    ) {

                        Icon(
                            Icons.Default.SkipPrevious,
                            null,
                            tint = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            player.togglePlayPause()
                        }
                    ) {

                        Icon(
                            if (isPlaying)
                                Icons.Default.Pause
                            else
                                Icons.Default.PlayArrow,
                            null,
                            tint = accent,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            player.next()
                        }
                    ) {

                        Icon(
                            Icons.Default.SkipNext,
                            null,
                            tint = Color.White
                        )
                    }
                }

                Slider(
                    value = position.coerceIn(
                        0f,
                        duration.coerceAtLeast(1f)
                    ),

                    onValueChange = {
                        position = it
                    },

                    onValueChangeFinished = {
                        player.seekTo(position.toLong())
                    },

                    valueRange = 0f..duration.coerceAtLeast(1f),

                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = Color.DarkGray
                    )
                )
            }
        }
    }
}

@Composable
private fun HomeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit
) {

    Row(
        Modifier
            .fillMaxWidth()
            .background(
                CardColor,
                RoundedCornerShape(16.dp)
            )
            .clickable {
                onClick()
            }
            .padding(17.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            Modifier
                .size(48.dp)
                .background(
                    accent.copy(alpha = 0.12f),
                    RoundedCornerShape(13.dp)
                ),

            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(27.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(Modifier.weight(1f)) {

            Text(
                title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(3.dp))

            Text(
                subtitle,
                color = SecondaryText,
                fontSize = 11.sp
            )
        }

        Icon(
            Icons.Default.ChevronRight,
            contentDescription = null,
            tint = accent
        )
    }
}
