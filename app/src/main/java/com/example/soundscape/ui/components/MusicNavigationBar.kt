package com.example.soundscape.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.theme.*

@Composable
fun MusicNavigationBar(currentScreen: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        Triple("Home", Icons.Default.Home, "HOME"),
        Triple("Search", Icons.Default.Search, "SEARCH"),
        Triple("Library", Icons.Default.LibraryMusic, "LIBRARY"),
        Triple("Favorites", Icons.Default.Favorite, "LOVED"),
        Triple("Profile", Icons.Default.Person, "YOU")
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(DeepWine)
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { (screen, icon, label) ->
            val selected = currentScreen == screen ||
                    (screen == "Profile" && currentScreen in listOf("Settings", "Subscription", "ListeningHistory", "Playlists", "PrivacySettings", "HelpSupport"))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onNavigate(screen) }
                    .background(if (selected) Wine else Color.Transparent)
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = if (selected) Gold else PaleRose,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    label,
                    color = if (selected) Gold else PaleRose.copy(alpha = 0.8f),
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
