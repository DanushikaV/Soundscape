package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.soundscape.model.Song
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun FavoritesScreen(
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleLibrary: (Song, Boolean) -> Unit,
    onFavoriteClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites = songs.filter { it.favorite }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            OrnateHeader("The songs you hold close", "Loved Songs", "A little collection of your favorite melodies.")
            ChapterLabel("♡", "Your saved soundtrack")
            Spacer(Modifier.height(12.dp))
        }

        if (favorites.isEmpty()) {
            item { EmptyState("A quiet page for now", "Tap the heart on a song to add it to your loved songs.") }
        }

        items(favorites) { song ->
            val isPlayingThis = currentSong?.id == song.id && isPlaying
            SongItem(
                song = song,
                isPlayingThisSong = isPlayingThis,
                isInLibrary = true,
                onPlayClick = { onPlaySong(song, favorites) },
                onAddToLibraryClick = { onToggleLibrary(song, true) },
                onFavoriteClick = { onFavoriteClick(song.id) }
            )
            Spacer(Modifier.height(9.dp))
        }
    }
}
