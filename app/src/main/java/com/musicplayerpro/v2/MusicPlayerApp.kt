package com.musicplayerpro.v2

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay

private val Background = Color(0xFF080808)
private val CardColor = Color(0xFF181818)
private val NeonRed = Color(0xFFFF2020)
private val SecondaryText = Color(0xFFAAAAAA)

@Composable
fun MusicPlayerApp() {

    val context = LocalContext.current

    val playerManager = remember {
        PlayerManager(context)
    }

    var tracks by remember {
        mutableStateOf<List<MusicTrack>>(emptyList())
    }

    var selectedTab by remember {
        mutableStateOf(0)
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

    var currentPosition by remember {
        mutableFloatStateOf(0f)
    }

    var duration by remember {
        mutableFloatStateOf(0f)
    }

    var searchText by remember {
        mutableStateOf("")
    }

    var isShuffle by remember {
        mutableStateOf(false)
    }

    var repeatMode by remember {
        mutableIntStateOf(0)
    }

    DisposableEffect(Unit) {
        onDispose {
            playerManager.release()
        }
    }

    LaunchedEffect(Unit) {
        playerManager.onConnected {
            tracks = MusicLibrary.loadTracks(context)
        }
    }

    LaunchedEffect(playerManager) {
        while (true) {
            isPlaying = playerManager.isPlaying()

            val item = playerManager.getCurrentMediaItem()

            if (item != null) {
                currentTitle = item.mediaMetadata.title?.toString()
                    ?: "Nepoznata pjesma"

                currentArtist = item.mediaMetadata.artist?.toString()
                    ?: "Nepoznat izvođač"

                duration = playerManager.getDuration()
                    .coerceAtLeast(0L).toFloat()

                currentPosition = playerManager.getCurrentPosition()
                    .coerceAtLeast(0L).toFloat()
            }

            delay(500)
        }
    }

    val filteredTracks = remember(tracks, searchText) {
        MusicSearch.filter(tracks, searchText)
    }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF111111),
                contentColor = Color.White
            ) {
                val tabs = listOf(
                    "Glazba" to Icons.Default.MusicNote,
                    "Radio" to Icons.Default.Radio,
                    "Favoriti" to Icons.Default.Favorite,
                    "Playliste" to Icons.Default.QueueMusic,
                    "Postavke" to Icons.Default.Settings
                )

                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(tab.second, contentDescription = tab.first)
                        },
                        label = {
                            Text(tab.first, fontSize = 10.sp)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonRed,
                            selectedTextColor = NeonRed,
                            indicatorColor = Color(0xFF351010),
                            unselectedIconColor = SecondaryText,
                            unselectedTextColor = SecondaryText
                        )
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Background)
                .padding(horizontal = 16.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = NeonRed,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(Modifier.width(10.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        "MUSIC PLAYER",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "PRO V2",
                        color = NeonRed,
                        fontSize = 11.sp,
                        letterSpacing = 3.sp
                    )
                }

                IconButton(onClick = {
                    selectedTab = 4
                }) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Postavke",
                        tint = Color.White
                    )
                }
            }

            when (selectedTab) {

                0 -> {
                    Text(
                        "MOJA GLAZBA",
                        color = NeonRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text("Pretraži pjesme...", color = SecondaryText)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = NeonRed
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = NeonRed,
                            unfocusedBorderColor = Color.DarkGray,
                            cursorColor = NeonRed
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "${tracks.size} pjesama na uređaju",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        items(filteredTracks) { track ->

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        CardColor,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        playerManager.playTrack(
                                            track,
                                            tracks
                                        )
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Icon(
                                    Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = NeonRed,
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
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }

                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = "Reproducir",
                                    tint = NeonRed
                                )
                            }
                        }
                    }
                }

                1 -> {
                    Text(
                        "INTERNETSKI RADIO",
                        color = NeonRed,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        "Radio katalog ćemo povezati u sljedećem koraku.",
                        color = SecondaryText
                    )
                }

                2 -> {
                    Text(
                        "OMILJENO",
                        color = NeonRed,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(15.dp))

                    val favorites = tracks.filter {
                        FavoritesManager.isFavorite(
                            context,
                            it.id.toString()
                        )
                    }

                    LazyColumn {
                        items(favorites) { track ->
                            Text(
                                "${track.title} – ${track.artist}",
                                color = Color.White,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        playerManager.playTrack(track, tracks)
                                    }
                                    .padding(12.dp)
                            )
                        }
                    }
                }

                3 -> {
                    Text(
                        "MOJE PLAYLISTE",
                        color = NeonRed,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(15.dp))

                    Text(
                        "Upravljanje playlistama povezujemo u sljedećoj fazi.",
                        color = SecondaryText
                    )
                }

                4 -> {
                    Text(
                        "POSTAVKE",
                        color = NeonRed,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        "Music Player Pro V2",
                        color = Color.White,
                        fontSize = 18.sp
                    )

                    Text(
                        "Verzija 1.0",
                        color = SecondaryText
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        "Premium crveni neon dizajn",
                        color = NeonRed
                    )
                }
            }

            if (selectedTab == 0) {

                HorizontalDivider(
                    color = Color.DarkGray,
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Text(
                    "NOW PLAYING",
                    color = NeonRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    AnimatedEqualizer(
                        isPlaying = isPlaying
                    )

                    Spacer(Modifier.width(12.dp))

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
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }

                    IconButton(onClick = {
                        val item = playerManager.getCurrentMediaItem()
                        val id = item?.mediaId?.toLongOrNull()

                        val track = tracks.find { it.id == id }

                        if (track != null) {
                            if (FavoritesManager.isFavorite(
                                    context,
                                    track.id.toString()
                                )
                            ) {
                                FavoritesManager.remove(
                                    context,
                                    track.id.toString()
                                )
                            } else {
                                FavoritesManager.add(
                                    context,
                                    track.id.toString()
                                )
                            }
                        }
                    }) {
                        Icon(
                            Icons.Default.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = NeonRed
                        )
                    }
                }

                Slider(
                    value = currentPosition.coerceIn(
                        0f,
                        duration.coerceAtLeast(1f)
                    ),
                    onValueChange = {
                        currentPosition = it
                    },
                    onValueChangeFinished = {
                        playerManager.seekTo(currentPosition.toLong())
                    },
                    valueRange = 0f..duration.coerceAtLeast(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = NeonRed,
                        activeTrackColor = NeonRed,
                        inactiveTrackColor = Color.DarkGray
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        formatPlayerTime(currentPosition.toLong()),
                        color = SecondaryText,
                        fontSize = 11.sp
                    )

                    Text(
                        formatPlayerTime(duration.toLong()),
                        color = SecondaryText,
                        fontSize = 11.sp
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(onClick = {
                        isShuffle = !isShuffle
                        playerManager.setShuffle(isShuffle)
                    }) {
                        Icon(
                            Icons.Default.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (isShuffle) NeonRed else SecondaryText
                        )
                    }

                    IconButton(onClick = {
                        playerManager.previous()
                    }) {
                        Icon(
                            Icons.Default.SkipPrevious,
                            contentDescription = "Prethodna",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    FloatingActionButton(
                        onClick = {
                            playerManager.togglePlayPause()
                            isPlaying = !isPlaying
                        },
                        containerColor = NeonRed,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause
                            else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    IconButton(onClick = {
                        playerManager.next()
                    }) {
                        Icon(
                            Icons.Default.SkipNext,
                            contentDescription = "Sljedeća",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    IconButton(onClick = {
                        repeatMode = (repeatMode + 1) % 3
                        playerManager.setRepeatMode(repeatMode)
                    }) {
                        Icon(
                            Icons.Default.Repeat,
                            contentDescription = "Repeat",
                            tint = if (repeatMode != 0) NeonRed else SecondaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedEqualizer(isPlaying: Boolean) {

    val transition = rememberInfiniteTransition(label = "equalizer")

    val bars = (0..4).map { index ->
        transition.animateFloat(
            initialValue = 5f,
            targetValue = if (isPlaying) 25f + index * 3f else 5f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 350 + index * 120
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$index"
        )
    }

    Row(
        modifier = Modifier.height(35.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        bars.forEach { bar ->
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(bar.value.dp)
                    .background(NeonRed, RoundedCornerShape(4.dp))
            )
        }
    }
}

private fun formatPlayerTime(milliseconds: Long): String {
    val seconds = (milliseconds / 1000).coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
