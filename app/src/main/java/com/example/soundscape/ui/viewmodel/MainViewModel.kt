package com.example.soundscape.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
    val playbackError: StateFlow<String?> = playerManager.playbackError

    private val _addSongMessage = MutableStateFlow<String?>(null)
    val addSongMessage: StateFlow<String?> = _addSongMessage.asStateFlow()

    init {
        playerManager.onSongPlayed = { song ->
            viewModelScope.launch {
                repository.recordHistory(song.id)
            }
        }
    }

    fun navigateTo(screen: String) {
        currentScreen.value = screen
    }

    fun addSong(title: String, artist: String, album: String, audioUrl: String = "") {
        viewModelScope.launch {
            val newSong = Song(
                title = title.trim(),
                artist = artist.trim(),
                album = album.trim().ifBlank { "Single" },
                audioUrl = audioUrl.trim().ifBlank { "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3" }
            )
            val added = repository.addSong(newSong)
            if (added) {
                _addSongMessage.value = "Song successfully saved to archive."
                currentScreen.value = "Library"
            } else {
                _addSongMessage.value = "'$title' by $artist is already in your archive."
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
