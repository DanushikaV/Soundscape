package com.example.soundscape

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soundscape.ui.components.OtomeNavigationBar
import com.example.soundscape.ui.components.PersistentPlayerBar
import com.example.soundscape.ui.screens.*
import com.example.soundscape.ui.theme.Parchment
import com.example.soundscape.ui.theme.SoundscapeTheme
import com.example.soundscape.ui.theme.updateThemeMode
import com.example.soundscape.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SoundscapeTheme {
                SoundscapeApp()
            }
        }
    }
}

@Composable
fun SoundscapeApp(viewModel: MainViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val historySongs by viewModel.historySongs.collectAsState()

    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val addSongMessage by viewModel.addSongMessage.collectAsState()

    LaunchedEffect(appSettings.isDarkMode) {
        updateThemeMode(appSettings.isDarkMode)
    }

    Scaffold(
        containerColor = Parchment,
        bottomBar = {
            Column {
                PersistentPlayerBar(
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    onTogglePlayPause = viewModel::togglePlayPause,
                    onPrevious = viewModel::playPrevious,
                    onNext = viewModel::playNext
                )
                OtomeNavigationBar(currentScreen) { destination ->
                    viewModel.navigateTo(destination)
                }
            }
        }
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (currentScreen) {
            "Home" -> HomeScreen(
                songs = songs,
                currentSong = currentSong,
                isPlaying = isPlaying,
                onPlaySong = viewModel::playSong,
                onFavoriteClick = viewModel::toggleFavorite,
                onNavigateToFavorites = { viewModel.navigateTo("Favorites") },
                onNavigateToLibrary = { viewModel.navigateTo("Library") },
                modifier = modifier
            )
            "Library" -> LibraryScreen(
                songs = songs,
                currentSong = currentSong,
                isPlaying = isPlaying,
                onPlaySong = viewModel::playSong,
                onFavoriteClick = viewModel::toggleFavorite,
                modifier = modifier
            )
            "Favorites" -> FavoritesScreen(
                songs = songs,
                currentSong = currentSong,
                isPlaying = isPlaying,
                onPlaySong = viewModel::playSong,
                onFavoriteClick = viewModel::toggleFavorite,
                modifier = modifier
            )
            "Add" -> AddScreen(
                onAddSong = viewModel::addSong,
                addSongMessage = addSongMessage,
                onClearMessage = viewModel::clearAddSongMessage,
                modifier = modifier
            )
            "Profile" -> ProfileScreen(
                userProfile = userProfile,
                onSaveProfile = viewModel::updateProfile,
                onNavigateToSettings = { viewModel.navigateTo("Settings") },
                onNavigateToFavorites = { viewModel.navigateTo("Favorites") },
                onNavigateToHistory = { viewModel.navigateTo("ListeningHistory") },
                onNavigateToPlaylists = { viewModel.navigateTo("Playlists") },
                modifier = modifier
            )
            "Settings" -> SettingsScreen(
                appSettings = appSettings,
                onNavigateBack = { viewModel.navigateTo("Profile") },
                onNavigateToSubscription = { viewModel.navigateTo("Subscription") },
                onNavigateToPrivacy = { viewModel.navigateTo("PrivacySettings") },
                onNavigateToSupport = { viewModel.navigateTo("HelpSupport") },
                onUpdateNotifications = viewModel::updateNotifications,
                onUpdateHighQuality = viewModel::updateHighQualityAudio,
                onUpdateDarkMode = viewModel::updateDarkMode,
                onLogOut = viewModel::logout,
                onDeleteAccount = viewModel::deleteAccount,
                modifier = modifier
            )
            "Subscription" -> SubscriptionScreen(
                isPremium = appSettings.isPremium,
                onUpdateSubscription = viewModel::updateSubscription,
                onNavigateBack = { viewModel.navigateTo("Settings") },
                modifier = modifier
            )
            "ListeningHistory" -> ListeningHistoryScreen(
                historySongs = historySongs,
                currentSong = currentSong,
                isPlaying = isPlaying,
                onPlaySong = viewModel::playSong,
                onFavoriteClick = viewModel::toggleFavorite,
                onClearHistory = viewModel::clearListeningHistory,
                onNavigateBack = { viewModel.navigateTo("Profile") },
                modifier = modifier
            )
            "Playlists" -> PlaylistsScreen(
                playlists = playlists,
                songs = songs,
                currentSong = currentSong,
                isPlaying = isPlaying,
                onCreatePlaylist = viewModel::createPlaylist,
                onPlaySong = viewModel::playSong,
                onFavoriteClick = viewModel::toggleFavorite,
                onNavigateBack = { viewModel.navigateTo("Profile") },
                modifier = modifier
            )
            "PrivacySettings" -> PrivacySettingsScreen(
                appSettings = appSettings,
                onUpdatePrivacySettings = viewModel::updatePrivacySettings,
                onNavigateBack = { viewModel.navigateTo("Settings") },
                modifier = modifier
            )
            "HelpSupport" -> HelpSupportScreen(
                onNavigateBack = { viewModel.navigateTo("Settings") },
                modifier = modifier
            )
        }
    }
}
