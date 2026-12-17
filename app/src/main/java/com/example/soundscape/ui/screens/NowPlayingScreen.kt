package com.example.soundscape.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.model.Playlist
import com.example.soundscape.model.Song
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    currentSong: Song?,
    songs: List<Song> = emptyList(),
    playlists: List<Playlist> = emptyList(),
    isPlaying: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    isShuffleEnabled: Boolean,
    repeatMode: Int,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleSongInPlaylist: (String, String) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentSong == null) return

    val activeSong = songs.find { it.id == currentSong.id } ?: currentSong

    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isUserDragging by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentPositionMs, durationMs) {
        if (!isUserDragging && durationMs > 0) {
            sliderPosition = (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        }
    }

    if (showPlaylistDialog) {
        PlaylistPickerDialog(
            playlists = playlists,
            songId = activeSong.id,
            songTitle = activeSong.title,
            onTogglePlaylist = { playlistId ->
                onToggleSongInPlaylist(playlistId, activeSong.id)
            },
            onCreatePlaylist = onCreatePlaylist,
            onDismiss = { showPlaylistDialog = false }
        )
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        color = Parchment
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize player",
                        tint = DeepWine,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "PLAYING FROM LIBRARY",
                        color = Rose,
                        fontSize = 9.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        activeSong.album,
                        color = DeepWine,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.width(48.dp))
            }

            Spacer(Modifier.height(16.dp))

            // Large Album Artwork
            Box(
                modifier = Modifier
                    .size(270.dp)
                    .clip(RoundedCornerShape(topStart = 32.dp, bottomEnd = 32.dp))
                    .border(2.dp, Gold, RoundedCornerShape(topStart = 32.dp, bottomEnd = 32.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (activeSong.coverResId != null) {
                    Image(
                        painter = painterResource(activeSong.coverResId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Wine, DeepWine)))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(110.dp)
                                    .clip(CircleShape)
                                    .background(Gold.copy(alpha = 0.25f))
                                    .border(2.dp, Gold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "♫",
                                    color = Gold,
                                    fontSize = 54.sp,
                                    fontFamily = FontFamily.Serif
                                )
                            }

                            Spacer(Modifier.height(20.dp))

                            Text(
                                "✦ SOUNDSCAPE ✦",
                                color = Gold,
                                fontSize = 10.sp,
                                letterSpacing = 2.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Song Information & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeSong.title,
                        color = DeepWine,
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${activeSong.artist} — ${activeSong.album}",
                        color = Rose,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { showPlaylistDialog = true }) {
                        Icon(
                            Icons.Default.PlaylistAdd,
                            contentDescription = "Add to playlist",
                            tint = DeepWine,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    IconButton(onClick = { onToggleFavorite(activeSong.id) }) {
                        Icon(
                            if (activeSong.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (activeSong.favorite) Rose else Muted,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Progress Slider & Timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = sliderPosition,
                    onValueChange = { fraction ->
                        isUserDragging = true
                        sliderPosition = fraction
                    },
                    onValueChangeFinished = {
                        isUserDragging = false
                        if (durationMs > 0) {
                            onSeekTo((sliderPosition * durationMs).toLong())
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = Wine,
                        activeTrackColor = Wine,
                        inactiveTrackColor = Line
                    ),
                    thumb = {
                        Box(
                            Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Wine)
                        )
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTime(if (isUserDragging) (sliderPosition * durationMs).toLong() else currentPositionMs),
                        color = Muted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = formatTime(durationMs),
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Playback Controls Row (Shuffle, Prev, Play/Pause, Next, Repeat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (isShuffleEnabled) Rose else Muted,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(onClick = onPrevious, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = DeepWine,
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Wine)
                        .border(1.dp, Gold, CircleShape)
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                IconButton(onClick = onNext, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = DeepWine,
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(onClick = onToggleRepeat) {
                    Icon(
                        if (repeatMode == 1) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = "Repeat",
                        tint = if (repeatMode != 0) Rose else Muted,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PlaylistPickerDialog(
    playlists: List<Playlist>,
    songId: String,
    songTitle: String,
    onTogglePlaylist: (String) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var showNewForm by remember { mutableStateOf(false) }
    var playlistName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper,
        title = {
            Text(
                "Add to Playlist",
                color = DeepWine,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Choose a collection for “$songTitle”:",
                    color = Muted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))

                if (playlists.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        playlists.forEach { playlist ->
                            val inPlaylist = playlist.songIds.contains(songId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (inPlaylist) Wine.copy(alpha = 0.15f) else Parchment)
                                    .border(1.dp, if (inPlaylist) Wine else Line, RoundedCornerShape(8.dp))
                                    .clickable { onTogglePlaylist(playlist.id) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(playlist.name, color = DeepWine, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${playlist.songIds.size} tracks", color = Muted, fontSize = 10.sp)
                                }
                                Icon(
                                    if (inPlaylist) Icons.Default.Check else Icons.Default.Add,
                                    contentDescription = null,
                                    tint = if (inPlaylist) Wine else Muted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                } else {
                    Text(
                        "No playlists yet. Create one below!",
                        color = Rose,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                }

                if (!showNewForm) {
                    TextButton(
                        onClick = { showNewForm = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Create New Playlist", color = Wine, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = playlistName,
                        onValueChange = { playlistName = it },
                        placeholder = { Text("New playlist name", color = Muted) },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = otomeFieldColors()
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showNewForm = false }) {
                            Text("Cancel", color = Muted)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (playlistName.isNotBlank()) {
                                    onCreatePlaylist(playlistName.trim(), "")
                                    playlistName = ""
                                    showNewForm = false
                                }
                            },
                            enabled = playlistName.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = Wine)
                        ) {
                            Text("Create", color = White)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = Wine, fontWeight = FontWeight.Bold)
            }
        }
    )
}

private fun formatTime(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val minutes = TimeUnit.MILLISECONDS.toMinutes(ms)
    val seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
    return String.format("%02d:%02d", minutes, seconds)
}
