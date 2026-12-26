package com.musicplayerpro.v2

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NeonRed = Color(0xFFFF1744)
private val NeonDark = Color(0xFF080808)
private val SecondaryText = Color(0xFF999999)

@Composable
fun MusicPlayerApp() {

    var selectedTab by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var repeat by remember { mutableStateOf(false) }

    val tabs = listOf(
        "Home", "Music", "Radio",
        "Favorites", "Playlist", "Settings"
    )

    val icons = listOf(
        Icons.Default.Home,
        Icons.Default.MusicNote,
        Icons.Default.Radio,
        Icons.Default.Favorite,
        Icons.Default.QueueMusic,
        Icons.Default.Settings
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeonDark)
            .padding(horizontal = 16.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "NOW PLAYING",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Text(
                    "MUSIC PLAYER PRO",
                    color = SecondaryText,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }

            IconButton(onClick = {}) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = "More",
                    tint = Color.White
                )
            }
        }

        // ALBUM COVER - RESPONSIVE

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 5.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF48000E),
                            Color(0xFF170006),
                            Color.Black
                        )
                    )
                )
                .border(
                    1.dp,
                    NeonRed.copy(alpha = 0.8f),
                    RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Equalizer logo placeholder

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .weight(1f)
                ) {
                    val barCount = 9
                    val spacing = size.width / (barCount * 1.8f)
                    val barWidth = spacing * 0.65f
                    val centerY = size.height / 2

                    val heights = listOf(
                        0.25f, 0.45f, 0.70f,
                        0.95f, 0.65f, 0.95f,
                        0.70f, 0.45f, 0.25f
                    )

                    heights.forEachIndexed { index, height ->
                        val x = index * spacing * 1.8f +
                            spacing * 0.5f

                        drawLine(
                            color = NeonRed,
                            start = androidx.compose.ui.geometry.Offset(
                                x, centerY - size.height * height * 0.35f
                            ),
                            end = androidx.compose.ui.geometry.Offset(
                                x, centerY + size.height * height * 0.35f
                            ),
                            strokeWidth = barWidth,
                            cap = StrokeCap.Round
                        )
                    }
                }

                Text(
                    "MUSIC PLAYER PRO",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    letterSpacing = 3.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }

        // TRACK INFORMATION

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "Midnight Drive",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    "Neon Avenue",
                    color = SecondaryText,
                    fontSize = 17.sp
                )
            }

            IconButton(
                onClick = { isFavorite = !isFavorite }
            ) {
                Icon(
                    if (isFavorite)
                        Icons.Default.Favorite
                    else
                        Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (isFavorite) NeonRed else Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        // ANIMATED EQUALIZER

        EqualizerAnimation(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .padding(vertical = 4.dp)
        )

        // PROGRESS BAR

        var progress by remember { mutableFloatStateOf(0.36f) }

        Slider(
            value = progress,
            onValueChange = { progress = it },
            colors = SliderDefaults.colors(
                thumbColor = NeonRed,
                activeTrackColor = NeonRed,
                inactiveTrackColor = Color.DarkGray
            ),
            modifier = Modifier.height(32.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("1:24", color = SecondaryText, fontSize = 12.sp)
            Text("3:48", color = SecondaryText, fontSize = 12.sp)
        }

        // PLAYBACK CONTROLS

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(onClick = { shuffle = !shuffle }) {
                Icon(
                    Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (shuffle) NeonRed else Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            IconButton(onClick = {}) {
                Icon(
                    Icons.Default.SkipPrevious,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                NeonRed,
                                Color(0xFF990020)
                            )
                        )
                    )
                    .clickable {
                        isPlaying = !isPlaying
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isPlaying)
                        Icons.Default.Pause
                    else
                        Icons.Default.PlayArrow,
                    contentDescription = "Play Pause",
                    tint = Color.White,
                    modifier = Modifier.size(42.dp)
                )
            }

            IconButton(onClick = {}) {
                Icon(
                    Icons.Default.SkipNext,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }

            IconButton(onClick = { repeat = !repeat }) {
                Icon(
                    Icons.Default.Repeat,
                    contentDescription = "Repeat",
                    tint = if (repeat) NeonRed else Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // BOTTOM NAVIGATION

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            tabs.forEachIndexed { index, title ->

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            selectedTab = index
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {

                    Icon(
                        icons[index],
                        contentDescription = title,
                        tint = if (selectedTab == index)
                            NeonRed else SecondaryText,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        title,
                        color = if (selectedTab == index)
                            NeonRed else SecondaryText,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

// ANIMATED EQUALIZER

@Composable
fun EqualizerAnimation(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "equalizer")

    val levels = (0..15).map { index ->
        transition.animateFloat(
            initialValue = 0.15f,
            targetValue = 0.35f + (index % 4) * 0.15f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 250 + index * 35,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar_$index"
        )
    }

    Canvas(modifier = modifier) {
        val barWidth = size.width / 45f
        val gap = barWidth * 1.8f

        levels.forEachIndexed { index, level ->
            val height = size.height * level.value

            val x = index * (barWidth + gap)

            drawLine(
                color = NeonRed,
                start = androidx.compose.ui.geometry.Offset(
                    x, (size.height - height) / 2
                ),
                end = androidx.compose.ui.geometry.Offset(
                    x, (size.height + height) / 2
                ),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}
