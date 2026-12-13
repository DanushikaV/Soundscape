package com.example.soundscape.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun HelpSupportScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expandedFaq by remember { mutableStateOf<Int?>(null) }

    val faqs = listOf(
        "How do I search for music?" to "Tap the 'SEARCH' tab on the bottom bar, type a song title, artist, or album, or browse music categories (such as Pop, Indie, R&B, Acoustic, and Chill) to find your favorite tracks instantly.",
        "Where do the album cover arts come from?" to "Every track in your library features custom high-resolution album cover art displayed both in song lists and on the immersive Now Playing screen.",
        "Can I listen to songs offline?" to "Yes! Songs with local file URIs or cached stream URLs can be played anytime. High-quality audio streaming is supported for remote tracks.",
        "How do I create a playlist?" to "Go to 'YOU' (Profile) -> 'My Playlists', tap the '+' icon in the header, fill in the playlist details, and save your new playlist.",
        "Is my data stored remotely?" to "No. All profile edits, playlists, history logs, and preferences remain privately stored on your device."
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("GUIDANCE & ASSISTANCE", "Help & Support", onNavigateBack)

            ChapterLabel("01", "Frequently asked questions")
            Spacer(Modifier.height(12.dp))
        }

        items(faqs.size) { index ->
            val (question, answer) = faqs[index]
            val isExpanded = expandedFaq == index

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Paper)
                    .border(1.dp, Line, RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedFaq = if (isExpanded) null else index }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        question,
                        color = DeepWine,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = Gold
                    )
                }

                AnimatedVisibility(visible = isExpanded) {
                    Text(
                        answer,
                        color = Ink,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
            ChapterLabel("02", "Contact us")
            Spacer(Modifier.height(12.dp))

            ActionButton("✦ EMAIL SUPPORT TEAM ✦") {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:support@soundscape.app")
                    putExtra(Intent.EXTRA_SUBJECT, "Soundscape App Support Request")
                }
                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    // Fallback
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                "Soundscape v1.0.0 — UN:LOGICAL Edition",
                color = Muted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}
