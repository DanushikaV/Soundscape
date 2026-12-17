package com.example.soundscape

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soundscape.ui.components.MusicNavigationBar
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
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val historySongs by viewModel.historySongs.collectAsState()

    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPositionMs by viewModel.currentPositionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()
    val isNowPlayingExpanded by viewModel.isNowPlayingExpanded.collectAsState()

    LaunchedEffect(appSettings.isDarkMode) {
        updateThemeMode(appSettings.isDarkMode)
    }

    if (!isLoggedIn) {
        Box(modifier = Modifier.fillMaxSize()) {
            LoginScreen(onAuthenticate = viewModel::authenticateOrRegister)
        }
        return
    }

    if (isNowPlayingExpanded) {
        BackHandler {
            viewModel.collapseNowPlaying()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Parchment,
            bottomBar = {
                Column {
                    PersistentPlayerBar(
                        currentSong = currentSong,
                        isPlaying = isPlaying,
                        currentPositionMs = currentPositionMs,
                        durationMs = durationMs,
                        onSeekTo = viewModel::seekTo,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onPrevious = viewModel::playPrevious,
                        onNext = viewModel::playNext,
                        onExpandPlayer = viewModel::expandNowPlaying
                    )
                    MusicNavigationBar(currentScreen) { destination ->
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
                    onToggleLibrary = viewModel::toggleLibraryStatus,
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
                    onToggleLibrary = viewModel::toggleLibraryStatus,
                    onFavoriteClick = viewModel::toggleFavorite,
                    modifier = modifier
                )
                "Favorites" -> FavoritesScreen(
                    songs = songs,
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    onPlaySong = viewModel::playSong,
                    onToggleLibrary = viewModel::toggleLibraryStatus,
                    onFavoriteClick = viewModel::toggleFavorite,
                    modifier = modifier
                )
                "Search" -> SearchScreen(
                    songs = viewModel.catalogSongs,
                    userLibrarySongs = songs,
                    currentSong = currentSong,
                    isPlaying = isPlaying,
                    onPlaySong = viewModel::playSong,
                    onToggleLibrary = viewModel::toggleLibraryStatus,
                    onFavoriteClick = viewModel::toggleFavorite,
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
                    onToggleLibrary = viewModel::toggleLibraryStatus,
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
                    onToggleLibrary = viewModel::toggleLibraryStatus,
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

        AnimatedVisibility(
            visible = isNowPlayingExpanded && currentSong != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            NowPlayingScreen(
                currentSong = currentSong,
                songs = songs,
                playlists = playlists,
                isPlaying = isPlaying,
                currentPositionMs = currentPositionMs,
                durationMs = durationMs,
                isShuffleEnabled = isShuffleEnabled,
                repeatMode = repeatMode,
                onTogglePlayPause = viewModel::togglePlayPause,
                onPrevious = viewModel::playPrevious,
                onNext = viewModel::playNext,
                onSeekTo = viewModel::seekTo,
                onToggleFavorite = viewModel::toggleFavorite,
                onToggleSongInPlaylist = viewModel::toggleSongInPlaylist,
                onCreatePlaylist = viewModel::createPlaylist,
                onToggleShuffle = viewModel::toggleShuffle,
                onToggleRepeat = viewModel::toggleRepeat,
                onCollapse = viewModel::collapseNowPlaying
            )
        }
    }
}
