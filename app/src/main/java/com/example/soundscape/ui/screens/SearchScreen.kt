package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.model.Song
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun SearchScreen(
    songs: List<Song>,
    userLibrarySongs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleLibrary: (Song, Boolean) -> Unit,
    onFavoriteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredSongs = remember(songs, searchQuery) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            songs.filter { song ->
                if (searchQuery.equals("R&B", ignoreCase = true)) {
                    song.artist.contains("Gemini", ignoreCase = true) ||
                            song.artist.contains("Lauv", ignoreCase = true) ||
                            song.artist.contains("Keenan Te", ignoreCase = true) ||
                            song.title.contains("R&B", ignoreCase = true)
                } else {
                    song.title.contains(searchQuery, ignoreCase = true) ||
                            song.artist.contains(searchQuery, ignoreCase = true) ||
                            song.album.contains(searchQuery, ignoreCase = true)
                }
            }
        }
    }

    val categories = listOf(
        Triple("Pop", Wine, DeepWine),
        Triple("Indie", DeepWine, Wine),
        Triple("Acoustic", Rose, Wine),
        Triple("Rock", DeepWine, Ink),
        Triple("Chill", Wine, Rose),
        Triple("Romance", Rose, DeepWine),
        Triple("Classics", DeepWine, Gold),
        Triple("R&B", Gold, DeepWine)
    )

    ScreenFrame(modifier.padding(top = 18.dp)) {
        OrnateHeader("Find your melody", "Search Music", "Explore songs by title, artist, album, or genre.")

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search songs, artists, or albums...", color = Muted) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = Rose)
            },
            trailingIcon = {
                if (searchQuery.isNotBlank()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Muted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = otomeFieldColors()
        )

        Spacer(Modifier.height(18.dp))

        if (searchQuery.isBlank()) {
            ChapterLabel("01", "Browse categories")
            Spacer(Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(categories.chunked(2)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { (catName, col1, col2) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(85.dp)
                                    .clip(RoundedCornerShape(topStart = 14.dp, bottomEnd = 14.dp))
                                    .background(Brush.linearGradient(listOf(col1, col2)))
                                    .clickable { searchQuery = catName }
                                    .padding(14.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Text(
                                    catName,
                                    color = White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Serif
                                )
                                Text(
                                    "✧",
                                    color = Gold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                        }
                        if (rowItems.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "“Music is the soundtrack of your life.”",
                        color = Muted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            ChapterLabel("01", "Search results (${filteredSongs.size})")
            Spacer(Modifier.height(12.dp))

            if (filteredSongs.isEmpty()) {
                EmptyState("No matching melodies", "Try searching for another artist, title, or keyword.")
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredSongs) { song ->
                        val isPlayingThis = currentSong?.id == song.id && isPlaying
                        val isInLibrary = userLibrarySongs.any { it.id == song.id }
                        SongItem(
                            song = song,
                            isPlayingThisSong = isPlayingThis,
                            isInLibrary = isInLibrary,
                            onPlayClick = { onPlaySong(song, filteredSongs) },
                            onAddToLibraryClick = { onToggleLibrary(song, isInLibrary) },
                            onFavoriteClick = { onFavoriteClick(song.id) }
                        )
                    }
                }
            }
        }
    }
}
