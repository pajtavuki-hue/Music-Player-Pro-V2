package com.musicplayerpro.v2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Background = Color(0xFF080808)
private val CardColor = Color(0xFF181818)
private val SecondaryText = Color(0xFFAAAAAA)

@Composable
fun MusicPlayerApp() {
    val context = LocalContext.current
    val player = remember { PlayerManager(context) }
    val scope = rememberCoroutineScope()

    var tracks by remember { mutableStateOf<List<MusicTrack>>(emptyList()) }
    var stations by remember { mutableStateOf<List<RadioStation>>(emptyList()) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var radioSearch by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("") }
    var isPlaying by remember { mutableStateOf(false) }
    var currentTitle by remember { mutableStateOf("Music Player Pro") }
    var currentArtist by remember { mutableStateOf("Odaberi pjesmu") }
    var position by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableFloatStateOf(0f) }
    var accentIndex by remember { mutableIntStateOf(0) }
    var language by remember { mutableStateOf("HR") }
    var loadingRadio by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var repeatMode by remember { mutableIntStateOf(0) }

    val accents = listOf(
        Color(0xFFFF2020),
        Color(0xFF168BFF),
        Color(0xFF00C878),
        Color(0xFFAA55FF),
        Color(0xFFFF9800)
    )
    val accent = accents[accentIndex]

    val translations = mapOf(
        "HR" to listOf("Glazba", "Radio", "Favoriti", "Playliste", "Postavke",
            "Moja glazba", "Pretraži pjesme", "pjesama na uređaju",
            "Internetski radio", "Pretraži radio stanice", "Učitavanje stanica...",
            "Nema pronađenih stanica", "Omiljeno", "Moje playliste",
            "Izgled", "Boja sučelja", "Jezik", "Odaberi državu",
            "Trenutno se reproducira", "Odaberi pjesmu"),
        "DE" to listOf("Musik", "Radio", "Favoriten", "Playlists", "Einstellungen",
            "Meine Musik", "Titel suchen", "Titel auf dem Gerät",
            "Internetradio", "Radiosender suchen", "Sender werden geladen...",
            "Keine Sender gefunden", "Favoriten", "Meine Playlists",
            "Darstellung", "Akzentfarbe", "Sprache", "Land auswählen",
            "Wird gerade gespielt", "Titel auswählen"),
        "EN" to listOf("Music", "Radio", "Favorites", "Playlists", "Settings",
            "My Music", "Search songs", "songs on device",
            "Internet Radio", "Search radio stations", "Loading stations...",
            "No stations found", "Favorites", "My Playlists",
            "Appearance", "Accent color", "Language", "Select country",
            "Now playing", "Select a song")
    )

    val t = translations[language] ?: translations["HR"]!!

    DisposableEffect(Unit) {
        onDispose { player.release() }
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
                currentTitle = item.mediaMetadata.title?.toString() ?: "Unknown"
                currentArtist = item.mediaMetadata.artist?.toString() ?: ""
                duration = player.getDuration().coerceAtLeast(0L).toFloat()
                position = player.getCurrentPosition().coerceAtLeast(0L).toFloat()
            }
            delay(500)
        }
    }

    LaunchedEffect(selectedTab, radioSearch, countryCode) {
        if (selectedTab == 1) {
            loadingRadio = true
            stations = RadioBrowser.searchStations(
                query = radioSearch,
                countryCode = countryCode,
                limit = 100
            )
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
            NavigationBar(containerColor = Color(0xFF111111)) {
                val icons = listOf(
                    Icons.Default.MusicNote,
                    Icons.Default.Radio,
                    Icons.Default.Favorite,
                    Icons.Default.QueueMusic,
                    Icons.Default.Settings
                )

                icons.forEachIndexed { index, icon ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, null) },
                        label = { Text(t[index], fontSize = 10.sp) },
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

            Row(
                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.GraphicEq, null, tint = accent,
                    modifier = Modifier.size(34.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("MUSIC PLAYER", color = Color.White,
                        fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("PRO V2", color = accent, fontSize = 11.sp,
                        letterSpacing = 3.sp)
                }
                IconButton(onClick = { selectedTab = 4 }) {
                    Icon(Icons.Default.Settings, null, tint = Color.White)
                }
            }

            when (selectedTab) {

                0 -> {
                    Text(t[5].uppercase(), color = accent,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(t[6], color = SecondaryText) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = accent) },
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
                    Text("${tracks.size} ${t[7]}",
                        color = SecondaryText, fontSize = 12.sp)

                    LazyColumn(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredTracks, key = { it.id }) { track ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .background(CardColor, RoundedCornerShape(12.dp))
                                    .clickable { player.playTrack(track, tracks) }
                                    .padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.MusicNote, null,
                                    tint = accent, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(track.title, color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, color = SecondaryText,
                                        fontSize = 12.sp)
                                }
                                Icon(Icons.Default.PlayArrow, null, tint = accent)
                            }
                        }
                    }
                }

                1 -> {
                    Text(t[8].uppercase(), color = accent,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = radioSearch,
                        onValueChange = { radioSearch = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(t[9], color = SecondaryText) },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = accent) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = accent,
                            unfocusedBorderColor = Color.DarkGray
                        )
                    )

                    Spacer(Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Sve" to "",
                            "Austrija" to "AT",
                            "Hrvatska" to "HR",
                            "BiH" to "BA",
                            "Njemačka" to "DE",
                            "Srbija" to "RS"
                        ).forEach { (name, code) ->
                            FilterChip(
                                selected = countryCode == code,
                                onClick = { countryCode = code },
                                label = { Text(name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.2f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }

                    if (loadingRadio) {
                        CircularProgressIndicator(color = accent)
                    }

                    LazyColumn(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(stations, key = { it.id }) { station ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .background(CardColor, RoundedCornerShape(12.dp))
                                    .clickable {
                                        player.playRadio(station.streamUrl, station.name)
                                    }
                                    .padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Radio, null, tint = accent,
                                    modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(station.name, color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${station.country} • ${station.genre}",
                                        color = SecondaryText, fontSize = 11.sp,
                                        maxLines = 1)
                                }
                                Icon(Icons.Default.PlayArrow, null, tint = accent)
                            }
                        }
                    }

                    if (!loadingRadio && stations.isEmpty()) {
                        Text(t[11], color = SecondaryText)
                    }
                }

                2 -> {
                    Text(t[12].uppercase(), color = accent,
                        fontWeight = FontWeight.Bold)

                    val favorites = tracks.filter {
                        FavoritesManager.isFavorite(context, it.id.toString())
                    }

                    LazyColumn(Modifier.weight(1f)) {
                        items(favorites, key = { it.id }) { track ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .clickable { player.playTrack(track, tracks) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Favorite, null, tint = accent)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(track.title, color = Color.White)
                                    Text(track.artist, color = SecondaryText)
                                }
                            }
                        }
                    }
                }

                3 -> {
                    Text(t[13].uppercase(), color = accent,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(15.dp))
                    Text("Playlist manager will be added in the next update.",
                        color = SecondaryText)
                }

                4 -> {
                    Text(t[14].uppercase(), color = accent,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))

                    Text(t[15], color = Color.White,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        accents.forEachIndexed { index, color ->
                            Box(
                                Modifier.size(42.dp)
                                    .background(color, CircleShape)
                                    .clickable { accentIndex = index },
                                contentAlignment = Alignment.Center
                            ) {
                                if (accentIndex == index) {
                                    Icon(Icons.Default.Check, null, tint = Color.White)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(25.dp))
                    Text(t[16], color = Color.White,
                        fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("HR", "DE", "EN").forEach { lang ->
                            FilterChip(
                                selected = language == lang,
                                onClick = { language = lang },
                                label = { Text(lang) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = accent.copy(alpha = 0.2f),
                                    selectedLabelColor = accent
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(25.dp))
                    Text("Music Player Pro V2", color = Color.White,
                        fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Premium Music Experience",
                        color = SecondaryText, fontSize = 12.sp)
                }
            }

            if (selectedTab != 4) {
                HorizontalDivider(color = Color.DarkGray,
                    modifier = Modifier.padding(vertical = 8.dp))

                Text(t[18].uppercase(), color = accent,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold)

                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.GraphicEq, null, tint = accent,
                        modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(currentTitle, color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(currentArtist, color = SecondaryText,
                            fontSize = 11.sp, maxLines = 1)
                    }
                    IconButton(onClick = { player.togglePlayPause() }) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            null, tint = accent
                        )
                    }
                }

                Slider(
                    value = position.coerceIn(0f, duration.coerceAtLeast(1f)),
                    onValueChange = { position = it },
                    onValueChangeFinished = { player.seekTo(position.toLong()) },
                    valueRange = 0f..duration.coerceAtLeast(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent
                    )
                )
            }
        }
    }
}
