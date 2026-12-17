package com.example.soundscape.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.model.Song
import com.example.soundscape.ui.theme.*

@Composable
fun SongItem(
    song: Song,
    isPlayingThisSong: Boolean = false,
    isInLibrary: Boolean = false,
    onPlayClick: () -> Unit = {},
    onAddToLibraryClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 13.dp, bottomEnd = 13.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(topStart = 13.dp, bottomEnd = 13.dp))
            .clickable { onPlayClick() }
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(45.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(Wine, DeepWine))),
            contentAlignment = Alignment.Center
        ) {
            if (song.coverResId != null) {
                Image(
                    painter = painterResource(song.coverResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (isPlayingThisSong) 0.45f else 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlayingThisSong) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlayingThisSong) "Pause" else "Play",
                        tint = Gold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Icon(
                    if (isPlayingThisSong) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlayingThisSong) "Pause" else "Play",
                    tint = Gold,
                    modifier = Modifier.size(23.dp)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(
                song.title,
                color = if (isPlayingThisSong) Rose else DeepWine,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "${song.artist}  ·  ${song.album}",
                color = Muted,
                fontSize = 10.sp,
                maxLines = 1
            )
        }

        IconButton(onClick = onAddToLibraryClick) {
            Icon(
                if (isInLibrary) Icons.Default.Check else Icons.Default.Add,
                contentDescription = if (isInLibrary) "Remove from library" else "Add to library",
                tint = if (isInLibrary) Gold else Muted,
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(onClick = onFavoriteClick) {
            Icon(
                if (song.favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Toggle favorite",
                tint = if (song.favorite) Rose else Muted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
