package com.example.soundscape.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.model.UserProfile
import com.example.soundscape.ui.components.*
import com.example.soundscape.ui.theme.*

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    onSaveProfile: (String, String, String) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToPlaylists: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(userProfile.name) { mutableStateOf(userProfile.name) }
    var username by remember(userProfile.username) { mutableStateOf(userProfile.username) }
    var email by remember(userProfile.email) { mutableStateOf(userProfile.email) }
    var editing by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    OrnateHeader("Your personal page", "My Profile", "A little corner that belongs to you.")
                }

                IconButton(onClick = onNavigateToSettings) {
                    Icon(Icons.Default.Settings, "Settings", tint = Wine)
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.verticalGradient(listOf(Wine, DeepWine)))
                    .border(1.dp, Gold, RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(76.dp)
                            .border(1.dp, Gold, CircleShape)
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(PaleRose),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = Wine, modifier = Modifier.size(39.dp))
                    }

                    Spacer(Modifier.height(12.dp))

                    if (editing) {
                        FormField("NAME", name, { name = it }, "Name")
                        Spacer(Modifier.height(8.dp))
                        FormField("USERNAME", username, { username = it }, "Username")
                        Spacer(Modifier.height(8.dp))
                        FormField("EMAIL", email, { email = it }, "Email")
                        Spacer(Modifier.height(12.dp))
                        ActionButton("SAVE PROFILE") {
                            onSaveProfile(name, username, email)
                            editing = false
                        }
                    } else {
                        Text(userProfile.name, color = White, fontSize = 21.sp, fontFamily = FontFamily.Serif)
                        Text(userProfile.username, color = Gold, fontSize = 12.sp)
                        Text(userProfile.email, color = PaleRose, fontSize = 11.sp)
                        Spacer(Modifier.height(13.dp))

                        OutlinedButton(
                            onClick = { editing = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
                            border = BorderStroke(1.dp, Gold),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("EDIT PROFILE", fontSize = 10.sp, letterSpacing = 1.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(23.dp))
            ChapterLabel("01", "Your activity")
            Spacer(Modifier.height(10.dp))

            ProfileListItem(Icons.Default.Favorite, "Favorite Songs & Artists", onClick = onNavigateToFavorites)
            ProfileListItem(Icons.Default.LibraryMusic, "Listening History", onClick = onNavigateToHistory)
            ProfileListItem(Icons.Default.Star, "My Playlists", onClick = onNavigateToPlaylists)
        }
    }
}
