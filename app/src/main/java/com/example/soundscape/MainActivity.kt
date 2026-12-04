
package com.example.soundscape

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soundscape.ui.theme.SoundscapeTheme

// UN:LOGICAL-inspired blue visual novel palette
private var Ink by mutableStateOf(Color(0xFF17283D))
private var Wine by mutableStateOf(Color(0xFF315C85))
private var DeepWine by mutableStateOf(Color(0xFF172F4D))
private var Rose by mutableStateOf(Color(0xFF6E9FCB))
private var PaleRose by mutableStateOf(Color(0xFFD6E7F5))
private var Parchment by mutableStateOf(Color(0xFFEAF2FA))
private var Paper by mutableStateOf(Color(0xFFF7FAFE))
private var Gold by mutableStateOf(Color(0xFFB7CDE3))
private var Muted by mutableStateOf(Color(0xFF788FA8))
private var Line by mutableStateOf(Color(0xFFC6D7E8))
private var White by mutableStateOf(Color(0xFFFFFFFF))

var isDarkMode by mutableStateOf(false)
    private set

fun updateThemeMode(dark: Boolean) {
    isDarkMode = dark
    if (dark) {
        Ink = Color(0xFFF7FAFE)
        Wine = Color(0xFFB7CDE3)
        DeepWine = Color(0xFFEAF2FA)
        Rose = Color(0xFF6E9FCB)
        PaleRose = Color(0xFF172F4D)
        Parchment = Color(0xFF0B111A)
        Paper = Color(0xFF131D2B)
        Gold = Color(0xFF315C85)
        Muted = Color(0xFF788FA8)
        Line = Color(0xFF2A3F54)
        White = Color(0xFF0B111A)
    } else {
        Ink = Color(0xFF17283D)
        Wine = Color(0xFF315C85)
        DeepWine = Color(0xFF172F4D)
        Rose = Color(0xFF6E9FCB)
        PaleRose = Color(0xFFD6E7F5)
        Parchment = Color(0xFFEAF2FA)
        Paper = Color(0xFFF7FAFE)
        Gold = Color(0xFFB7CDE3)
        Muted = Color(0xFF788FA8)
        Line = Color(0xFFC6D7E8)
        White = Color(0xFFFFFFFF)
    }
}

data class Song(
    val title: String,
    val artist: String,
    val album: String,
    val favorite: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { SoundscapeTheme { SoundscapeApp() } }
    }
}

@Composable
fun SoundscapeApp() {
    var currentScreen by remember { mutableStateOf("Home") }
    var songs by remember {
        mutableStateOf(
            listOf(
                Song("Afterglow", "Taylor Swift", "Midnight Dreams", true),
                Song("Golden Hour", "JVKE", "This Is What ____ Feels Like"),
                Song("One Thing", "One Direction", "Up All Night"),
                Song("Super Shy", "NewJeans", "Get Up", true),
                Song("As It Was", "Harry Styles", "Harry's House"),
                Song("Perfect Night", "LE SSERAFIM", "Perfect Night")
            )
        )
    }

    val toggleFavorite: (Int) -> Unit = { index ->
        songs = songs.mapIndexed { i, song ->
            if (i == index) song.copy(favorite = !song.favorite) else song
        }
    }

    Scaffold(
        containerColor = Parchment,
        bottomBar = {
            OtomeNavigationBar(currentScreen) { currentScreen = it }
        }
    ) { padding ->
        when (currentScreen) {
            "Home" -> HomeScreen(songs, toggleFavorite, Modifier.padding(padding))
            "Library" -> LibraryScreen(songs, toggleFavorite, Modifier.padding(padding))
            "Favorites" -> FavoritesScreen(songs, toggleFavorite, Modifier.padding(padding))
            "Add" -> AddScreen(
                onAddSong = { songs = songs + it; currentScreen = "Library" },
                modifier = Modifier.padding(padding)
            )
            "Profile" -> ProfileScreen(
                onNavigateToSettings = { currentScreen = "Settings" },
                modifier = Modifier.padding(padding)
            )
            "Settings" -> SettingsScreen(
                onNavigateBack = { currentScreen = "Profile" },
                onNavigateToSubscription = { currentScreen = "Subscription" },
                modifier = Modifier.padding(padding)
            )
            "Subscription" -> SubscriptionScreen(
                onNavigateBack = { currentScreen = "Settings" },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun OtomeNavigationBar(currentScreen: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        Triple("Home", Icons.Default.Home, "HOME"),
        Triple("Library", Icons.Default.LibraryMusic, "ARCHIVE"),
        Triple("Favorites", Icons.Default.Favorite, "LOVED"),
        Triple("Add", Icons.Default.Add, "ADD"),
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
                    (screen == "Profile" && currentScreen in listOf("Settings", "Subscription"))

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

@Composable
private fun ScreenFrame(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Parchment)
            .padding(horizontal = 18.dp),
        content = content
    )
}

@Composable
private fun OrnateHeader(kicker: String, title: String, subtitle: String? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(Gold))
            Text(" ✦ ", color = Gold, fontSize = 13.sp)
            Box(Modifier.weight(1f).height(1.dp).background(Gold))
        }

        Spacer(Modifier.height(10.dp))

        Text(
            kicker.uppercase(),
            color = Rose,
            fontSize = 10.sp,
            letterSpacing = 2.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(3.dp))

        Text(
            title,
            color = DeepWine,
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (subtitle != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                color = Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(1.dp).background(Line))
            Text("  ◇  ", color = Gold, fontSize = 12.sp)
            Box(Modifier.weight(1f).height(1.dp).background(Line))
        }

        Spacer(Modifier.height(17.dp))
    }
}

@Composable
private fun ChapterLabel(number: String, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = Rose, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.width(9.dp))
        Text(title.uppercase(), color = Wine, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
        Spacer(Modifier.width(9.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Line))
    }
}

@Composable
fun HomeScreen(songs: List<Song>, onFavoriteClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(Parchment),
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
                            Modifier.size(39.dp).clip(RoundedCornerShape(7.dp)).background(Gold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LibraryMusic, null, tint = DeepWine)
                        }

                        Spacer(Modifier.width(11.dp))

                        Column(Modifier.weight(1f)) {
                            Text("YOUR MUSIC ARCHIVE", color = Gold, fontSize = 9.sp, letterSpacing = 1.2.sp)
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

        itemsIndexed(songs.take(3)) { index, song ->
            SongItem(song) { onFavoriteClick(index) }
            Spacer(Modifier.height(9.dp))
        }

        item {
            Spacer(Modifier.height(12.dp))
            ChapterLabel("02", "Your little corners")
            Spacer(Modifier.height(11.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StoryShortcut("♡", "Loved tracks", "${songs.count { it.favorite }} saved", Modifier.weight(1f))
                StoryShortcut("♫", "Full archive", "${songs.size} songs", Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "“Some feelings are best told through music.”",
                color = Muted,
                fontSize = 12.sp,
                fontFamily = FontFamily.Serif,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun StoryShortcut(symbol: String, title: String, detail: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(topStart = 15.dp, bottomEnd = 15.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(topStart = 15.dp, bottomEnd = 15.dp))
            .padding(14.dp)
    ) {
        Text(symbol, color = Rose, fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, color = DeepWine, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = Muted, fontSize = 10.sp)
    }
}

@Composable
fun LibraryScreen(songs: List<Song>, onFavoriteClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }

    val filtered = songs.withIndex().filter {
        it.value.title.contains(query, true) ||
                it.value.artist.contains(query, true) ||
                it.value.album.contains(query, true)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            OrnateHeader("The collected soundtrack", "Music Archive", "A catalogue of songs close to your heart.")

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search the archive...", color = Muted) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Rose) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = otomeFieldColors()
            )

            Spacer(Modifier.height(20.dp))
            ChapterLabel("ARCHIVE", "${filtered.size} tracks")
            Spacer(Modifier.height(12.dp))
        }

        itemsIndexed(filtered) { _, entry ->
            SongItem(entry.value) { onFavoriteClick(entry.index) }
            Spacer(Modifier.height(9.dp))
        }

        if (filtered.isEmpty()) {
            item { EmptyState("No chapter found", "Try another song title or artist.") }
        }
    }
}

@Composable
fun FavoritesScreen(songs: List<Song>, onFavoriteClick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val favorites = songs.withIndex().filter { it.value.favorite }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            OrnateHeader("The songs you hold close", "Love Notes", "A little collection of your favorite melodies.")
            ChapterLabel("♡", "Your saved soundtrack")
            Spacer(Modifier.height(12.dp))
        }

        if (favorites.isEmpty()) {
            item { EmptyState("A quiet page for now", "Tap the heart on a song to add it to your love notes.") }
        }

        itemsIndexed(favorites) { _, entry ->
            SongItem(entry.value) { onFavoriteClick(entry.index) }
            Spacer(Modifier.height(9.dp))
        }
    }
}

@Composable
fun EmptyState(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 55.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("✧", color = Gold, fontSize = 34.sp)
        Spacer(Modifier.height(10.dp))
        Text(title, color = DeepWine, fontSize = 18.sp, fontFamily = FontFamily.Serif)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun AddScreen(onAddSong: (Song) -> Unit, modifier: Modifier = Modifier) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var album by remember { mutableStateOf("") }

    ScreenFrame(modifier.padding(horizontal = 0.dp).padding(top = 18.dp).padding(horizontal = 18.dp)) {
        OrnateHeader("Write a new entry", "Add to Archive", "Save another melody to your collection.")

        FormField("SONG TITLE", title, { title = it }, "Enter the track title")
        Spacer(Modifier.height(13.dp))

        FormField("ARTIST", artist, { artist = it }, "Enter the artist")
        Spacer(Modifier.height(13.dp))

        FormField("ALBUM / ERA", album, { album = it }, "Album name (optional)")
        Spacer(Modifier.height(23.dp))

        ActionButton("✦   SAVE THIS SONG   ✦", enabled = title.isNotBlank() && artist.isNotBlank()) {
            onAddSong(Song(title.trim(), artist.trim(), album.trim()))
            title = ""
            artist = ""
            album = ""
        }

        Spacer(Modifier.height(14.dp))

        Text(
            "Every song deserves a place in your story.",
            color = Muted,
            fontSize = 12.sp,
            fontFamily = FontFamily.Serif,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun FormField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Column {
        Text(label, color = Wine, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Muted) },
            singleLine = true,
            shape = RoundedCornerShape(9.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = otomeFieldColors()
        )
    }
}

@Composable
private fun otomeFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Ink,
    unfocusedTextColor = Ink,
    focusedContainerColor = Paper,
    unfocusedContainerColor = Paper,
    focusedBorderColor = Rose,
    unfocusedBorderColor = Line,
    cursorColor = Wine,
    focusedLeadingIconColor = Rose,
    unfocusedLeadingIconColor = Rose
)

@Composable
fun SongItem(song: Song, onFavoriteClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 13.dp, bottomEnd = 13.dp))
            .background(Paper)
            .border(1.dp, Line, RoundedCornerShape(topStart = 13.dp, bottomEnd = 13.dp))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(45.dp).clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(Wine, DeepWine))),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.PlayArrow, null, tint = Gold, modifier = Modifier.size(23.dp))
        }

        Spacer(Modifier.width(12.dp))

        Column(Modifier.weight(1f)) {
            Text(song.title, color = DeepWine, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("${song.artist}  ·  ${song.album}", color = Muted, fontSize = 10.sp, maxLines = 1)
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

@Composable
fun ProfileScreen(onNavigateToSettings: () -> Unit, modifier: Modifier = Modifier) {
    var name by remember { mutableStateOf("CSC 438") }
    var username by remember { mutableStateOf("@CSC438") }
    var email by remember { mutableStateOf("csc438@cuny.edu") }
    var editing by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Parchment),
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
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.verticalGradient(listOf(Wine, DeepWine)))
                    .border(1.dp, Gold, RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(76.dp).border(1.dp, Gold, CircleShape).padding(5.dp)
                            .clip(CircleShape).background(PaleRose),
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
                        ActionButton("SAVE PROFILE") { editing = false }
                    } else {
                        Text(name, color = White, fontSize = 21.sp, fontFamily = FontFamily.Serif)
                        Text(username, color = Gold, fontSize = 12.sp)
                        Text(email, color = PaleRose, fontSize = 11.sp)
                        Spacer(Modifier.height(13.dp))

                        OutlinedButton(
                            onClick = { editing = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Gold),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Gold),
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

            ProfileListItem(Icons.Default.Favorite, "Favorite Songs & Artists")
            ProfileListItem(Icons.Default.LibraryMusic, "Listening History")
            ProfileListItem(Icons.Default.Star, "My Playlists")
        }
    }
}

@Composable
fun ProfileListItem(icon: ImageVector, title: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(9.dp))
            .background(Paper).border(1.dp, Line, RoundedCornerShape(9.dp)).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Rose, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = DeepWine, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Text("›", color = Gold, fontSize = 22.sp)
    }
}

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    modifier: Modifier = Modifier
) {
    var notifications by remember { mutableStateOf(true) }
    var quality by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("SYSTEM SETTINGS", "Settings", onNavigateBack)

            ChapterLabel("01", "Listening preferences")
            Spacer(Modifier.height(10.dp))

            SettingsSwitchItem("Notifications", notifications) { notifications = it }
            SettingsSwitchItem("High quality audio", quality) { quality = it }
            SettingsSwitchItem("Dark mode", isDarkMode) { updateThemeMode(it) }

            Spacer(Modifier.height(22.dp))

            ChapterLabel("02", "Membership")
            Spacer(Modifier.height(10.dp))

            SettingsButtonItem("Subscription plan", onNavigateToSubscription)
            SettingsButtonItem("Privacy settings")

            Spacer(Modifier.height(22.dp))

            ChapterLabel("03", "Support")
            Spacer(Modifier.height(10.dp))

            SettingsButtonItem("Help & support")

            Spacer(Modifier.height(22.dp))

            ActionButton("LOG OUT", container = DeepWine) { }
            Spacer(Modifier.height(9.dp))
            ActionButton("DELETE ACCOUNT", container = Paper, content = Rose) { }
        }
    }
}

@Composable
fun BackHeader(eyebrow: String, title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Wine)
        }

        Column(Modifier.weight(1f)) {
            Text(eyebrow, color = Rose, fontSize = 9.sp, letterSpacing = 1.8.sp)
            Text(title, color = DeepWine, fontSize = 27.sp, fontFamily = FontFamily.Serif)
        }
    }

    Spacer(Modifier.height(9.dp))
    Box(Modifier.fillMaxWidth().height(1.dp).background(Line))
    Spacer(Modifier.height(19.dp))
}

@Composable
fun SettingsSwitchItem(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(9.dp))
            .background(Paper).border(1.dp, Line, RoundedCornerShape(9.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = DeepWine, fontSize = 13.sp)

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = Wine,
                uncheckedThumbColor = White,
                uncheckedTrackColor = Line,
                uncheckedBorderColor = Line
            )
        )
    }
}

@Composable
fun SettingsButtonItem(title: String, onClick: () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(9.dp))
            .background(Paper).border(1.dp, Line, RoundedCornerShape(9.dp))
            .clickable { onClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = DeepWine, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Text("›", color = Gold, fontSize = 22.sp)
    }
}

@Composable
fun SubscriptionScreen(onNavigateBack: () -> Unit, modifier: Modifier = Modifier) {
    var premium by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(Parchment),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp)
    ) {
        item {
            BackHeader("SPECIAL ACCESS", "Membership", onNavigateBack)

            Box(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .background(Brush.verticalGradient(listOf(Wine, DeepWine)))
                    .border(1.dp, Gold, RoundedCornerShape(topStart = 24.dp, bottomEnd = 24.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✦  SOUNDscape SELECT  ✦", color = Gold, fontSize = 9.sp, letterSpacing = 1.8.sp)
                    Spacer(Modifier.height(13.dp))

                    Text(
                        if (premium) "Premium Access" else "Your Current Plan",
                        color = White,
                        fontSize = 25.sp,
                        fontFamily = FontFamily.Serif
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        if (premium) "Your music room is fully unlocked." else "A little more room for your music.",
                        color = PaleRose,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        if (premium) "ACTIVE MEMBER" else "FREE MEMBER",
                        color = Gold,
                        fontSize = 9.sp,
                        letterSpacing = 2.sp
                    )
                }
            }

            Spacer(Modifier.height(23.dp))
            ChapterLabel("01", "Included features")
            Spacer(Modifier.height(12.dp))

            listOf("Ad-free listening", "High quality audio", "Offline downloads", "Unlimited skips").forEach {
                FeatureItem(it)
            }

            Spacer(Modifier.height(23.dp))

            if (!premium) {
                ActionButton("✦   UPGRADE TO PREMIUM   ✦") { premium = true }
            } else {
                ActionButton("CANCEL SUBSCRIPTION", container = Paper, content = Wine) {
                    premium = false
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    container: Color = Wine,
    content: Color = White,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(49.dp),
        shape = RoundedCornerShape(topStart = 13.dp, bottomEnd = 13.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = Line,
            disabledContentColor = Muted
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
    }
}

@Composable
fun FeatureItem(feature: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("✧", color = Gold, fontSize = 17.sp)
        Spacer(Modifier.width(12.dp))
        Text(feature, color = DeepWine, fontSize = 13.sp)
    }
}


