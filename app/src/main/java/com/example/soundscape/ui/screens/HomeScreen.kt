package com.example.soundscape.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.model.Song
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun HomeScreen(
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    onPlaySong: (Song, List<Song>) -> Unit,
    onToggleLibrary: (Song, Boolean) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recentlyAdded = songs.sortedByDescending { it.addedTimestamp }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 24.dp)
    ) {
        item {
            Text(
                "S O U N D S C A P E   /   PRIVATE MUSIC ROOM",
                color = Muted,
                fontSize = 9.sp,
                letterSpacing = 1.3.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(13.dp))

            OrnateHeader("A little escape from reality", "Soundscape", "Where every song becomes a memory.")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, bottomEnd = 26.dp))
                    .background(Brush.verticalGradient(listOf(Wine, DeepWine)))
                    .border(1.dp, Gold.copy(alpha = 0.75f), RoundedCornerShape(topStart = 26.dp, bottomEnd = 26.dp))
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✦  YOUR STORY, YOUR SOUNDTRACK  ✦", color = Gold, fontSize = 9.sp, letterSpacing = 1.5.sp)

                    Spacer(Modifier.height(17.dp))

                    Text(
                        "A melody for\nevery chapter.",
                        color = White,
                        fontFamily = FontFamily.Serif,
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(9.dp))

                    Text(
                        "Step into your own little music story.",
                        color = PaleRose,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(19.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.09f))
                            .border(1.dp, Gold.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(39.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LibraryMusic, null, tint = DeepWine)
                        }

                        Spacer(Modifier.width(11.dp))

                        Column(Modifier.weight(1f)) {
                            Text("YOUR MUSIC LIBRARY", color = Gold, fontSize = 9.sp, letterSpacing = 1.2.sp)
                            Text("${songs.size} songs in your collection", color = White, fontSize = 12.sp)
                        }

                        Text("✧", color = Gold, fontSize = 22.sp)
                    }
                }
            }

            Spacer(Modifier.height(25.dp))
            ChapterLabel("01", "Recently added")
            Spacer(Modifier.height(11.dp))
        }

        items(recentlyAdded.take(5)) { song ->
            val isPlayingThis = currentSong?.id == song.id && isPlaying
            SongItem(
                song = song,
                isPlayingThisSong = isPlayingThis,
                isInLibrary = true,
                onPlayClick = { onPlaySong(song, recentlyAdded) },
                onAddToLibraryClick = { onToggleLibrary(song, true) },
                onFavoriteClick = { onFavoriteClick(song.id) }
            )
            Spacer(Modifier.height(9.dp))
        }

        item {
            Spacer(Modifier.height(12.dp))
            ChapterLabel("02", "Your little corners")
            Spacer(Modifier.height(11.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StoryShortcut(
                    symbol = "♡",
                    title = "Loved tracks",
                    detail = "${songs.count { it.favorite }} saved",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToFavorites
                )
                StoryShortcut(
                    symbol = "♫",
                    title = "Full library",
                    detail = "${songs.size} songs",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToLibrary
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "“Some feelings are best told through music.”",
                color = Muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Serif,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
