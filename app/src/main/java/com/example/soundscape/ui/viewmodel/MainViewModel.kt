package com.example.soundscape.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.soundscape.R
import com.example.soundscape.data.SoundscapeRepository
import com.example.soundscape.model.AppSettings
import com.example.soundscape.model.HistoryEntry
import com.example.soundscape.model.Playlist
import com.example.soundscape.model.Song
import com.example.soundscape.model.UserProfile
import com.example.soundscape.player.MusicPlayerManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val repository = SoundscapeRepository(application)
    val playerManager = MusicPlayerManager(application)

    val currentScreen = MutableStateFlow("Home")
    val isNowPlayingExpanded = MutableStateFlow(false)

    val songs: StateFlow<List<Song>> = repository.songsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val userProfile: StateFlow<UserProfile> = repository.userProfileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserProfile()
    )

    val appSettings: StateFlow<AppSettings> = repository.appSettingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppSettings()
    )

    val playlists: StateFlow<List<Playlist>> = repository.playlistsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val historyEntries: StateFlow<List<HistoryEntry>> = repository.historyFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Detailed history songs with song metadata
    val historySongs: StateFlow<List<Pair<HistoryEntry, Song>>> = combine(historyEntries, songs) { historyList, songList ->
        val songMap = songList.associateBy { it.id }
        historyList.mapNotNull { entry ->
            songMap[entry.songId]?.let { song -> Pair(entry, song) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val currentSong: StateFlow<Song?> = playerManager.currentSong
    val isPlaying: StateFlow<Boolean> = playerManager.isPlaying
    val currentPositionMs: StateFlow<Long> = playerManager.currentPositionMs
    val durationMs: StateFlow<Long> = playerManager.durationMs
    val isShuffleEnabled: StateFlow<Boolean> = playerManager.isShuffleEnabled
    val repeatMode: StateFlow<Int> = playerManager.repeatMode
    val playbackError: StateFlow<String?> = playerManager.playbackError

    private val _addSongMessage = MutableStateFlow<String?>(null)
    val addSongMessage: StateFlow<String?> = _addSongMessage.asStateFlow()

    init {
        playerManager.onSongPlayed = { song ->
            viewModelScope.launch {
                repository.recordHistory(song.id)
            }
        }
        viewModelScope.launch {
            appSettings.collect { settings ->
                playerManager.setHighQualityAudio(settings.highQualityAudio)
            }
        }
    }

    fun navigateTo(screen: String) {
        currentScreen.value = screen
    }

    fun expandNowPlaying() {
        if (currentSong.value != null) {
            isNowPlayingExpanded.value = true
        }
    }

    fun collapseNowPlaying() {
        isNowPlayingExpanded.value = false
    }

    fun addSong(title: String, artist: String, album: String) {
        viewModelScope.launch {
            val resId = when (title.lowercase().trim()) {
                "cruel summer", "cuel summer" -> R.raw.cruel_summer
                "golden hour" -> R.raw.golden_hour
                "night changes", "one thing" -> R.raw.night_changes
                "super shy" -> R.raw.super_shy
                "as it was" -> R.raw.as_it_was
                "espresso" -> R.raw.espresso
                else -> R.raw.as_it_was
            }
            val newSong = Song(
                title = title.trim(),
                artist = artist.trim(),
                album = album.trim().ifBlank { "Single" },
                audioResId = resId
            )
            val added = repository.addSong(newSong)
            if (added) {
                _addSongMessage.value = "Song successfully saved to library."
                currentScreen.value = "Library"
            } else {
                _addSongMessage.value = "'$title' by $artist is already in your library."
            }
        }
    }

    fun clearAddSongMessage() {
        _addSongMessage.value = null
    }

    fun toggleFavorite(songId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(songId)
        }
    }

    fun playSong(song: Song, queue: List<Song> = emptyList()) {
        val playQueue = if (queue.isNotEmpty()) queue else songs.value
        playerManager.playSong(song, playQueue)
    }

    fun togglePlayPause() {
        if (currentSong.value == null && songs.value.isNotEmpty()) {
            playSong(songs.value.first(), songs.value)
        } else {
            playerManager.togglePlayPause()
        }
    }

    fun seekTo(positionMs: Long) {
        playerManager.seekTo(positionMs)
    }

    fun toggleShuffle() {
        playerManager.toggleShuffle()
    }

    fun toggleRepeat() {
        playerManager.toggleRepeat()
    }

    fun playNext() {
        playerManager.playNextTrack()
    }

    fun playPrevious() {
        playerManager.playPreviousTrack()
    }

    fun updateProfile(name: String, username: String, email: String) {
        viewModelScope.launch {
            val updated = UserProfile(
                name = name.trim(),
                username = username.trim(),
                email = email.trim()
            )
            repository.saveUserProfile(updated)
        }
    }

    fun updateNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val current = appSettings.value
            repository.saveAppSettings(current.copy(notifications = enabled))
        }
    }

    fun updateHighQualityAudio(enabled: Boolean) {
        viewModelScope.launch {
            val current = appSettings.value
            repository.saveAppSettings(current.copy(highQualityAudio = enabled))
            playerManager.setHighQualityAudio(enabled)
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = appSettings.value
            repository.saveAppSettings(current.copy(isDarkMode = enabled))
        }
    }

    fun updatePrivacySettings(publicActivity: Boolean, recs: Boolean, analytics: Boolean) {
        viewModelScope.launch {
            val current = appSettings.value
            repository.saveAppSettings(
                current.copy(
                    publicListeningActivity = publicActivity,
                    personalizedRecs = recs,
                    analytics = analytics
                )
            )
        }
    }

    fun updateSubscription(isPremium: Boolean) {
        viewModelScope.launch {
            val current = appSettings.value
            repository.saveAppSettings(current.copy(isPremium = isPremium))
        }
    }

    fun createPlaylist(name: String, description: String = "") {
        viewModelScope.launch {
            if (name.isNotBlank()) {
                repository.createPlaylist(name.trim(), description.trim())
            }
        }
    }

    fun toggleSongInPlaylist(playlistId: String, songId: String) {
        viewModelScope.launch {
            repository.toggleSongInPlaylist(playlistId, songId)
        }
    }

    fun clearListeningHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun logout() {
        viewModelScope.launch {
            currentScreen.value = "Home"
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            repository.resetAccountData()
            playerManager.release()
            currentScreen.value = "Home"
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
