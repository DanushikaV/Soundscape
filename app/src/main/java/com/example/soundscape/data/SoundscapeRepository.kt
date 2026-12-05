package com.example.soundscape.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.soundscape.R
import com.example.soundscape.model.AppSettings
import com.example.soundscape.model.HistoryEntry
import com.example.soundscape.model.Playlist
import com.example.soundscape.model.Song
import com.example.soundscape.model.UserProfile
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "soundscape_prefs")

class SoundscapeRepository(private val context: Context) {
    private val gson = Gson()

    companion object {
        private val KEY_SONGS = stringPreferencesKey("songs_data")
        private val KEY_USER_PROFILE = stringPreferencesKey("user_profile_data")
        private val KEY_SETTINGS = stringPreferencesKey("app_settings_data")
        private val KEY_PLAYLISTS = stringPreferencesKey("playlists_data")
        private val KEY_HISTORY = stringPreferencesKey("history_data")

        private val DEFAULT_SONGS = listOf(
            Song(
                id = "song_1",
                title = "Cruel Summer",
                artist = "Taylor Swift",
                album = "Lover",
                favorite = true,
                audioResId = R.raw.cruel_summer,
                addedTimestamp = System.currentTimeMillis() - 600000
            ),
            Song(
                id = "song_2",
                title = "Golden Hour",
                artist = "JVKE",
                album = "This Is What ____ Feels Like",
                favorite = false,
                audioResId = R.raw.golden_hour,
                addedTimestamp = System.currentTimeMillis() - 500000
            ),
            Song(
                id = "song_3",
                title = "Night Changes",
                artist = "One Direction",
                album = "Four",
                favorite = false,
                audioResId = R.raw.night_changes,
                addedTimestamp = System.currentTimeMillis() - 400000
            ),
            Song(
                id = "song_4",
                title = "Super Shy",
                artist = "NewJeans",
                album = "Get Up",
                favorite = true,
                audioResId = R.raw.super_shy,
                addedTimestamp = System.currentTimeMillis() - 300000
            ),
            Song(
                id = "song_5",
                title = "As It Was",
                artist = "Harry Styles",
                album = "Harry's House",
                favorite = false,
                audioResId = R.raw.as_it_was,
                addedTimestamp = System.currentTimeMillis() - 200000
            ),
            Song(
                id = "song_6",
                title = "Espresso",
                artist = "Sabrina Carpenter",
                album = "Short n' Sweet",
                favorite = false,
                audioResId = R.raw.espresso,
                addedTimestamp = System.currentTimeMillis() - 100000
            )
        )

        private val DEFAULT_PLAYLISTS = listOf(
            Playlist(
                id = "playlist_1",
                name = "Midnight Melodies",
                description = "Soothing songs for rainy evenings",
                songIds = listOf("song_1", "song_2", "song_4")
            ),
            Playlist(
                id = "playlist_2",
                name = "Acoustic Corner",
                description = "Soft acoustic and vocal tracks",
                songIds = listOf("song_3", "song_5")
            )
        )
    }

    val songsFlow: Flow<List<Song>> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_SONGS]
        val loadedSongs = if (json.isNullOrBlank()) {
            DEFAULT_SONGS
        } else {
            try {
                val type = object : TypeToken<List<Song>>() {}.type
                gson.fromJson(json, type) ?: DEFAULT_SONGS
            } catch (e: Exception) {
                DEFAULT_SONGS
            }
        }

        val updatedSongs = mutableListOf<Song>()
        val processedIds = mutableSetOf<String>()

        DEFAULT_SONGS.forEach { defaultSong ->
            val existing = loadedSongs.find {
                it.id == defaultSong.id || it.title.equals(defaultSong.title, ignoreCase = true)
            }
            if (existing != null) {
                updatedSongs.add(
                    defaultSong.copy(
                        favorite = existing.favorite
                    )
                )
                processedIds.add(existing.id)
                processedIds.add(defaultSong.id)
            } else {
                updatedSongs.add(defaultSong)
                processedIds.add(defaultSong.id)
            }
        }

        loadedSongs.forEach { song ->
            if (!processedIds.contains(song.id)) {
                updatedSongs.add(song)
            }
        }

        updatedSongs
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_USER_PROFILE]
        if (json.isNullOrBlank()) {
            UserProfile()
        } else {
            try {
                gson.fromJson(json, UserProfile::class.java) ?: UserProfile()
            } catch (e: Exception) {
                UserProfile()
            }
        }
    }

    val appSettingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_SETTINGS]
        if (json.isNullOrBlank()) {
            AppSettings()
        } else {
            try {
                gson.fromJson(json, AppSettings::class.java) ?: AppSettings()
            } catch (e: Exception) {
                AppSettings()
            }
        }
    }

    val playlistsFlow: Flow<List<Playlist>> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_PLAYLISTS]
        if (json.isNullOrBlank()) {
            DEFAULT_PLAYLISTS
        } else {
            try {
                val type = object : TypeToken<List<Playlist>>() {}.type
                gson.fromJson(json, type) ?: DEFAULT_PLAYLISTS
            } catch (e: Exception) {
                DEFAULT_PLAYLISTS
            }
        }
    }

    val historyFlow: Flow<List<HistoryEntry>> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_HISTORY]
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<HistoryEntry>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun saveSongs(songs: List<Song>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SONGS] = gson.toJson(songs)
        }
    }

    suspend fun addSong(song: Song): Boolean {
        var added = false
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_SONGS]
            val currentSongs: MutableList<Song> = if (json.isNullOrBlank()) {
                DEFAULT_SONGS.toMutableList()
            } else {
                try {
                    val type = object : TypeToken<List<Song>>() {}.type
                    (gson.fromJson<List<Song>>(json, type) ?: DEFAULT_SONGS).toMutableList()
                } catch (e: Exception) {
                    DEFAULT_SONGS.toMutableList()
                }
            }

            val exists = currentSongs.any {
                it.title.equals(song.title, ignoreCase = true) &&
                        it.artist.equals(song.artist, ignoreCase = true)
            }

            if (!exists) {
                currentSongs.add(0, song)
                prefs[KEY_SONGS] = gson.toJson(currentSongs)
                added = true
            }
        }
        return added
    }

    suspend fun toggleFavorite(songId: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_SONGS]
            val currentSongs: List<Song> = if (json.isNullOrBlank()) {
                DEFAULT_SONGS
            } else {
                try {
                    val type = object : TypeToken<List<Song>>() {}.type
                    gson.fromJson(json, type) ?: DEFAULT_SONGS
                } catch (e: Exception) {
                    DEFAULT_SONGS
                }
            }

            val updated = currentSongs.map { song ->
                if (song.id == songId) song.copy(favorite = !song.favorite) else song
            }
            prefs[KEY_SONGS] = gson.toJson(updated)
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_PROFILE] = gson.toJson(profile)
        }
    }

    suspend fun saveAppSettings(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SETTINGS] = gson.toJson(settings)
        }
    }

    suspend fun savePlaylists(playlists: List<Playlist>) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PLAYLISTS] = gson.toJson(playlists)
        }
    }

    suspend fun createPlaylist(name: String, description: String = ""): Playlist {
        val newPlaylist = Playlist(name = name, description = description)
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_PLAYLISTS]
            val current: MutableList<Playlist> = if (json.isNullOrBlank()) {
                DEFAULT_PLAYLISTS.toMutableList()
            } else {
                try {
                    val type = object : TypeToken<List<Playlist>>() {}.type
                    (gson.fromJson<List<Playlist>>(json, type) ?: DEFAULT_PLAYLISTS).toMutableList()
                } catch (e: Exception) {
                    DEFAULT_PLAYLISTS.toMutableList()
                }
            }
            current.add(0, newPlaylist)
            prefs[KEY_PLAYLISTS] = gson.toJson(current)
        }
        return newPlaylist
    }

    suspend fun toggleSongInPlaylist(playlistId: String, songId: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_PLAYLISTS]
            val current: List<Playlist> = if (json.isNullOrBlank()) {
                DEFAULT_PLAYLISTS
            } else {
                try {
                    val type = object : TypeToken<List<Playlist>>() {}.type
                    gson.fromJson(json, type) ?: DEFAULT_PLAYLISTS
                } catch (e: Exception) {
                    DEFAULT_PLAYLISTS
                }
            }

            val updated = current.map { playlist ->
                if (playlist.id == playlistId) {
                    val songIds = playlist.songIds.toMutableList()
                    if (songIds.contains(songId)) {
                        songIds.remove(songId)
                    } else {
                        songIds.add(songId)
                    }
                    playlist.copy(songIds = songIds)
                } else playlist
            }
            prefs[KEY_PLAYLISTS] = gson.toJson(updated)
        }
    }

    suspend fun recordHistory(songId: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_HISTORY]
            val current: MutableList<HistoryEntry> = if (json.isNullOrBlank()) {
                mutableListOf()
            } else {
                try {
                    val type = object : TypeToken<List<HistoryEntry>>() {}.type
                    (gson.fromJson<List<HistoryEntry>>(json, type) ?: emptyList()).toMutableList()
                } catch (e: Exception) {
                    mutableListOf()
                }
            }

            current.removeAll { it.songId == songId }
            current.add(0, HistoryEntry(songId = songId, playedAt = System.currentTimeMillis()))
            val trimmed = current.take(50)
            prefs[KEY_HISTORY] = gson.toJson(trimmed)
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { prefs ->
            prefs[KEY_HISTORY] = gson.toJson(emptyList<HistoryEntry>())
        }
    }

    suspend fun resetAccountData() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
