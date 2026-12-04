package com.example.soundscape.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun AddScreen(
    onAddSong: (String, String, String, String) -> Unit,
    addSongMessage: String?,
    onClearMessage: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }
    var audioUrl by remember { mutableStateOf("") }

    ScreenFrame(modifier.padding(horizontal = 0.dp).padding(top = 18.dp).padding(horizontal = 18.dp)) {
        OrnateHeader("Write a new entry", "Add to Archive", "Save another melody to your collection.")

        if (!addSongMessage.isNullOrBlank()) {
            Text(
                addSongMessage,
                color = Rose,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        FormField("SONG TITLE", title, {
            title = it
            if (addSongMessage != null) onClearMessage()
        }, "Enter the track title")
        Spacer(Modifier.height(13.dp))

        FormField("ARTIST", artist, {
            artist = it
            if (addSongMessage != null) onClearMessage()
        }, "Enter the artist")
        Spacer(Modifier.height(13.dp))

        FormField("ALBUM / ERA", album, { album = it }, "Album name (optional)")
        Spacer(Modifier.height(13.dp))

        FormField("AUDIO FILE / STREAM URL", audioUrl, { audioUrl = it }, "Audio URL or local file path (optional)")
        Spacer(Modifier.height(23.dp))

        ActionButton(
            "✦   SAVE THIS SONG   ✦",
            enabled = title.isNotBlank() && artist.isNotBlank()
        ) {
            onAddSong(title, artist, album, audioUrl)
        }

        Spacer(Modifier.height(14.dp))

        Text(
            "Every song deserves a place in your story.",
            color = Muted,
            fontSize = 12.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}
