package com.example.soundscape.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.model.Playlist
import com.example.soundscape.model.Song
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun PlaylistsScreen(
    playlists: List<Playlist>,
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    onCreatePlaylist: (String, String) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleLibrary: (Song, Boolean) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateForm by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var expandedPlaylistId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("CURATED SOUNDTRACKS", "My Playlists", onNavigateBack)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f)) {
                    ChapterLabel("01", "Your collections")
                }

                IconButton(onClick = { showCreateForm = !showCreateForm }) {
                    Icon(Icons.Default.Add, "New Playlist", tint = Wine)
                }
            }

            AnimatedVisibility(visible = showCreateForm) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Paper)
                        .border(1.dp, Line, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        "CREATE NEW PLAYLIST",
                        color = Wine,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    FormField("PLAYLIST NAME", newName, { newName = it }, "e.g., Late Night Beats")
                    Spacer(Modifier.height(8.dp))
                    FormField("DESCRIPTION", newDesc, { newDesc = it }, "Optional description")
                    Spacer(Modifier.height(14.dp))
                    ActionButton("✦ CREATE PLAYLIST ✦", enabled = newName.isNotBlank()) {
                        onCreatePlaylist(newName, newDesc)
                        newName = ""
                        newDesc = ""
                        showCreateForm = false
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }

        if (playlists.isEmpty()) {
            item { EmptyState("No custom playlists yet", "Tap the '+' icon above to create your first playlist.") }
        }

        items(playlists) { playlist ->
            val playlistSongs = songs.filter { playlist.songIds.contains(it.id) }
            val isExpanded = expandedPlaylistId == playlist.id

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Paper)
                    .border(1.dp, Line, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expandedPlaylistId = if (isExpanded) null else playlist.id
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Wine),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Star, null, tint = Gold, modifier = Modifier.size(20.dp))
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(playlist.name, color = DeepWine, fontSize = 15.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                        if (playlist.description.isNotBlank()) {
                            Text(playlist.description, color = Muted, fontSize = 11.sp)
                        }
                        Text("${playlistSongs.size} tracks", color = Rose, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand",
                        tint = Gold
                    )
                }

                if (isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        if (playlistSongs.isEmpty()) {
                            Text("No tracks added to this playlist yet.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp))
                        } else {
                            playlistSongs.forEach { song ->
                                val isPlayingThis = currentSong?.id == song.id && isPlaying
                                SongItem(
                                    song = song,
                                    isPlayingThisSong = isPlayingThis,
                                    isInLibrary = true,
                                    onPlayClick = { onPlaySong(song, playlistSongs) },
                                    onAddToLibraryClick = { onToggleLibrary(song, true) },
                                    onFavoriteClick = { onFavoriteClick(song.id) }
                                )
                                Spacer(Modifier.height(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
