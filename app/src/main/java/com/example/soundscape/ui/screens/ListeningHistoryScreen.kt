package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.soundscape.model.HistoryEntry
import com.example.soundscape.model.Song
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun ListeningHistoryScreen(
    historySongs: List<Pair<HistoryEntry, Song>>,
    currentSong: Song?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleLibrary: (Song, Boolean) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onClearHistory: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        OtomeConfirmationDialog(
            title = "Clear History",
            message = "Are you sure you want to clear your listening history logs?",
            confirmButtonText = "CLEAR HISTORY",
            onConfirm = onClearHistory,
            onDismiss = { showClearDialog = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("LISTENING LOGS", "History", onNavigateBack)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ChapterLabel("01", "Recently played")
            }
            Spacer(Modifier.height(12.dp))
        }

        if (historySongs.isEmpty()) {
            item { EmptyState("No history logs yet", "Songs you play will appear here in chronological order.") }
        }

        items(historySongs) { (_, song) ->
            val isPlayingThis = currentSong?.id == song.id && isPlaying
            SongItem(
                song = song,
                isPlayingThisSong = isPlayingThis,
                isInLibrary = true,
                onPlayClick = { onPlaySong(song, historySongs.map { it.second }) },
                onAddToLibraryClick = { onToggleLibrary(song, true) },
                onFavoriteClick = { onFavoriteClick(song.id) }
            )
            Spacer(Modifier.height(9.dp))
        }

        if (historySongs.isNotEmpty()) {
            item {
                Spacer(Modifier.height(20.dp))
                ActionButton("CLEAR LISTENING HISTORY", container = Paper, content = Rose) {
                    showClearDialog = true
                }
            }
        }
    }
}
