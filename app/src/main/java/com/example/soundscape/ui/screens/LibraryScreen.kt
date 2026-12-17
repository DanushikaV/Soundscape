package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.soundscape.model.Song
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun LibraryScreen(
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleLibrary: (Song, Boolean) -> Unit,
    onFavoriteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }

    val filtered = songs.filter {
        it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            OrnateHeader("The collected soundtrack", "Music Library", "A catalogue of songs close to your heart.")

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search the library...", color = Muted) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Rose) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = otomeFieldColors()
            )

            Spacer(Modifier.height(20.dp))
            ChapterLabel("LIBRARY", "${filtered.size} tracks")
            Spacer(Modifier.height(12.dp))
        }

        items(filtered) { song ->
            val isPlayingThis = currentSong?.id == song.id && isPlaying
            SongItem(
                song = song,
                isPlayingThisSong = isPlayingThis,
                isInLibrary = true,
                onPlayClick = { onPlaySong(song, filtered) },
                onAddToLibraryClick = { onToggleLibrary(song, true) },
                onFavoriteClick = { onFavoriteClick(song.id) }
            )
            Spacer(Modifier.height(9.dp))
        }

        if (filtered.isEmpty()) {
            item { EmptyState("No chapter found", "Try another song title or artist.") }
        }
    }
}
