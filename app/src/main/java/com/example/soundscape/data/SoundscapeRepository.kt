package com.example.soundscape.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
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
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")

        val DEFAULT_SONGS = listOf(
            Song(
                id = "song_new_1",
                title = "Know Me",
                artist = "Gemini",
                album = "Single",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.know_me,
                coverResId = R.drawable.img7,
                addedTimestamp = System.currentTimeMillis() - 1000L
            ),
            Song(
                id = "song_new_2",
                title = "Cupid",
                artist = "FIFTY FIFTY",
                album = "The Beginning",
                genre = "Pop",
                favorite = false,
                audioResId = R.raw.cupid,
                coverResId = R.drawable.cupid,
                addedTimestamp = System.currentTimeMillis() - 2000L
            ),
            Song(
                id = "song_new_3",
                title = "Sofia",
                artist = "Clairo",
                album = "Immunity",
                genre = "Indie",
                favorite = false,
                audioResId = R.raw.sofia,
                coverResId = R.drawable.sofia,
                addedTimestamp = System.currentTimeMillis() - 3000L
            ),
            Song(
                id = "song_new_4",
                title = "Closed Ending",
                artist = "SHAUN",
                album = "Single",
                genre = "Chill",
                favorite = false,
                audioResId = R.raw.closed_ending,
                coverResId = R.drawable.shaun,
                addedTimestamp = System.currentTimeMillis() - 4000L
            ),
            Song(
                id = "song_new_5",
                title = "Blue",
                artist = "Yung Kai",
                album = "Single",
                genre = "Acoustic",
                favorite = false,
                audioResId = R.raw.blue,
                coverResId = R.drawable.blue,
                addedTimestamp = System.currentTimeMillis() - 5000L
            ),
            Song(
                id = "song_new_6",
                title = "I Like Me Better",
                artist = "Lauv",
                album = "~how i'm feeling~",
                genre = "Pop",
                favorite = false,
                audioResId = R.raw.i_like_me_better,
                coverResId = R.drawable.lauv,
                addedTimestamp = System.currentTimeMillis() - 6000L
            ),
            Song(
                id = "song_new_7",
                title = "Constellations",
                artist = "Keenan Te",
                album = "Single",
                genre = "Acoustic",
                favorite = false,
                audioResId = R.raw.constellations,
                coverResId = R.drawable.keenan,
                addedTimestamp = System.currentTimeMillis() - 7000L
            ),
            Song(
                id = "song_new_8",
                title = "Like A Sunny Day, Like A Rainy Day",
                artist = "Silence Wang (汪苏泷)",
                album = "Single",
                genre = "Romance",
                favorite = false,
                audioResId = R.raw.like_a_sunny_day,
                coverResId = R.drawable.first,
                addedTimestamp = System.currentTimeMillis() - 8000L
            ),
            Song(
                id = "song_1",
                title = "Cruel Summer",
                artist = "Taylor Swift",
                album = "Lover",
                genre = "Pop",
                favorite = false,
                audioResId = R.raw.cruel_summer,
                coverResId = R.drawable.img1,
                addedTimestamp = System.currentTimeMillis() - 1000000L
            ),
            Song(
                id = "song_2",
                title = "Golden Hour",
                artist = "JVKE",
                album = "This Is What ____ Feels Like",
                genre = "Classics",
                favorite = false,
                audioResId = R.raw.golden_hour,
                coverResId = R.drawable.img2,
                addedTimestamp = System.currentTimeMillis() - 1100000L
            ),
            Song(
                id = "song_3",
                title = "Night Changes",
                artist = "One Direction",
                album = "Four",
                genre = "Rock",
                favorite = false,
                audioResId = R.raw.night_changes,
                coverResId = R.drawable.img3,
                addedTimestamp = System.currentTimeMillis() - 1200000L
            ),
            Song(
                id = "song_4",
                title = "Super Shy",
                artist = "NewJeans",
                album = "Get Up",
                genre = "Pop",
                favorite = false,
                audioResId = R.raw.super_shy,
                coverResId = R.drawable.img4,
                addedTimestamp = System.currentTimeMillis() - 1300000L
            ),
            Song(
                id = "song_5",
                title = "As It Was",
                artist = "Harry Styles",
                album = "Harry's House",
                genre = "Indie",
                favorite = false,
                audioResId = R.raw.as_it_was,
                coverResId = R.drawable.img5,
                addedTimestamp = System.currentTimeMillis() - 1400000L
            ),
            Song(
                id = "song_6",
                title = "Espresso",
                artist = "Sabrina Carpenter",
                album = "Short n' Sweet",
                genre = "Pop",
                favorite = false,
                audioResId = R.raw.espresso,
                coverResId = R.drawable.img6,
                addedTimestamp = System.currentTimeMillis() - 1500000L
            ),
            Song(
                id = "songs1",
                title = "Mask Off",
                artist = "Future",
                album = "Future",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.mask_off,
                coverResId = R.drawable.maskoffimg,
                addedTimestamp = System.currentTimeMillis() - 1600000L
            ),
            Song(
                id = "songs2",
                title = "Passionfruit",
                artist = "Drake",
                album = "More Life",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.passionfruit,
                coverResId = R.drawable.passionfruitimg,
                addedTimestamp = System.currentTimeMillis() - 1700000L
            ),
            Song(
                id = "songs3",
                title = "Starboy",
                artist = "The Weeknd",
                album = "Starboy",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.starboy,
                coverResId = R.drawable.starboyimg,
                addedTimestamp = System.currentTimeMillis() - 1800000L
            ),
            Song(
                id = "songs4",
                title = "The Hills",
                artist = "The Weeknd",
                album = "Beauty Behind the Madness",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.the_hills,
                coverResId = R.drawable.thehillsimg,
                addedTimestamp = System.currentTimeMillis() - 1900000L
            ),
            Song(
                id = "songs5",
                title = "SICKO MODE",
                artist = "Travis Scott",
                album = "ASTROWORLD",
                genre = "Rock",
                favorite = false,
                audioResId = R.raw.sicko_mode,
                coverResId = R.drawable.sickomodeimg,
                addedTimestamp = System.currentTimeMillis() - 2000000L
            ),
            Song(
                id = "songs6",
                title = "goosebumps",
                artist = "Travis Scott",
                album = "Birds in the Trap Sing McKnight",
                genre = "Rock",
                favorite = false,
                audioResId = R.raw.goosebumps,
                coverResId = R.drawable.goosebumpsimg,
                addedTimestamp = System.currentTimeMillis() - 2100000L
            ),
            Song(
                id = "songs7",
                title = "Money Trees",
                artist = "Kendrick Lamar",
                album = "good kid, m.A.A.d city",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.money_trees,
                coverResId = R.drawable.moneytreesimg,
                addedTimestamp = System.currentTimeMillis() - 2200000L
            ),
            Song(
                id = "songs8",
                title = "Kill Bill",
                artist = "SZA",
                album = "SOS",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.kill_bill,
                coverResId = R.drawable.killbillimg,
                addedTimestamp = System.currentTimeMillis() - 2300000L
            ),
            Song(
                id = "songs9",
                title = "Recognize",
                artist = "PARTYNEXTDOOR",
                album = "PARTYNEXTDOOR TWO",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.recognize,
                coverResId = R.drawable.recognizeimg,
                addedTimestamp = System.currentTimeMillis() - 2400000L
            ),
            Song(
                id = "songs10",
                title = "Nights",
                artist = "Frank Ocean",
                album = "Blonde",
                genre = "R&B",
                favorite = false,
                audioResId = R.raw.nights,
                coverResId = R.drawable.nightsimg,
                addedTimestamp = System.currentTimeMillis() - 2500000L
            ),
            Song(
                id = "songs11",
                title = "Stronger",
                artist = "Kanye West",
                album = "Graduation",
                genre = "Rock",
                favorite = false,
                audioResId = R.raw.stronger,
                coverResId = R.drawable.graduationimg,
                addedTimestamp = System.currentTimeMillis() - 2600000L
            ),
            Song(
                id = "songs12",
                title = "Flashing Lights",
                artist = "Kanye West",
                album = "Graduation",
                genre = "Pop",
                favorite = false,
                audioResId = R.raw.flashing_lights,
                coverResId = R.drawable.graduationimg,
                addedTimestamp = System.currentTimeMillis() - 2700000L
            ),
            Song(
                id = "songs13",
                title = "No Role Modelz",
                artist = "J. Cole",
                album = "2014 Forest Hills Drive",
                genre = "Rock",
                favorite = false,
                audioResId = R.raw.no_role_modelz,
                coverResId = R.drawable.noreolmodelzimg,
                addedTimestamp = System.currentTimeMillis() - 2800000L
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
        if (json.isNullOrBlank()) {
            emptyList()
        } else {
            try {
                val type = object : TypeToken<List<Song>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        val json = prefs[KEY_USER_PROFILE]
        if (json.isNullOrBlank()) {
            UserProfile(name = "", username = "", email = "", password = "")
        } else {
            try {
                gson.fromJson(json, UserProfile::class.java) ?: UserProfile(name = "", username = "", email = "", password = "")
            } catch (e: Exception) {
                UserProfile(name = "", username = "", email = "", password = "")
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

    suspend fun removeSongFromLibrary(songId: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_SONGS]
            if (!json.isNullOrBlank()) {
                try {
                    val type = object : TypeToken<List<Song>>() {}.type
                    val current = (gson.fromJson<List<Song>>(json, type) ?: emptyList()).toMutableList()
                    current.removeAll { it.id == songId }
                    prefs[KEY_SONGS] = gson.toJson(current)
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
    }

    suspend fun toggleFavorite(songId: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_SONGS]
            val currentSongs: MutableList<Song> = if (json.isNullOrBlank()) {
                mutableListOf()
            } else {
                try {
                    val type = object : TypeToken<List<Song>>() {}.type
                    (gson.fromJson<List<Song>>(json, type) ?: mutableListOf()).toMutableList()
                } catch (e: Exception) {
                    mutableListOf()
                }
            }

            val index = currentSongs.indexOfFirst { it.id == songId }
            if (index >= 0) {
                val song = currentSongs[index]
                currentSongs[index] = song.copy(favorite = !song.favorite)
            } else {
                val catalogSong = DEFAULT_SONGS.find { it.id == songId }
                if (catalogSong != null) {
                    currentSongs.add(0, catalogSong.copy(favorite = true))
                }
            }
            prefs[KEY_SONGS] = gson.toJson(currentSongs)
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

    suspend fun checkEmailAndAuthenticate(
        email: String,
        password: String,
        name: String?,
        username: String?
    ): Pair<Boolean, String?> {
        var success = false
        var errorMsg: String? = null

        context.dataStore.edit { prefs ->
            val json = prefs[KEY_USER_PROFILE]
            val existingProfile = if (json.isNullOrBlank()) {
                null
            } else {
                try {
                    gson.fromJson(json, UserProfile::class.java)
                } catch (e: Exception) {
                    null
                }
            }

            val inputEmail = email.trim().lowercase()
            val storedEmail = existingProfile?.email?.trim()?.lowercase()

            if (storedEmail != null && inputEmail == storedEmail) {
                if (password == existingProfile.password) {
                    success = true
                    prefs[KEY_IS_LOGGED_IN] = true
                } else {
                    errorMsg = "Incorrect password or details. Please check your login credentials."
                }
            } else {
                if (!name.isNullOrBlank() && !username.isNullOrBlank() && password.length >= 4) {
                    val newProfile = UserProfile(
                        name = name.trim(),
                        username = if (username.startsWith("@")) username.trim() else "@${username.trim()}",
                        email = email.trim(),
                        password = password
                    )
                    prefs[KEY_USER_PROFILE] = gson.toJson(newProfile)
                    prefs[KEY_PLAYLISTS] = gson.toJson(emptyList<Playlist>())
                    prefs[KEY_HISTORY] = gson.toJson(emptyList<HistoryEntry>())

                    val songJson = prefs[KEY_SONGS]
                    if (!songJson.isNullOrBlank()) {
                        try {
                            val type = object : TypeToken<List<Song>>() {}.type
                            val songs = gson.fromJson<List<Song>>(songJson, type) ?: emptyList()
                            val cleanSongs = songs.map { it.copy(favorite = false) }
                            prefs[KEY_SONGS] = gson.toJson(cleanSongs)
                        } catch (e: Exception) {
                            // ignore
                        }
                    }

                    prefs[KEY_IS_LOGGED_IN] = true
                    success = true
                } else {
                    errorMsg = "Account not found with this email. Please switch to Sign Up to create a new account."
                }
            }
        }
        return Pair(success, errorMsg)
    }

    val isLoggedInFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_IS_LOGGED_IN] ?: false
    }

    suspend fun setLoggedIn(loggedIn: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = loggedIn
        }
    }

    suspend fun addSongToLibraryIfNeeded(song: Song) {
        context.dataStore.edit { prefs ->
            val json = prefs[KEY_SONGS]
            val current: MutableList<Song> = if (json.isNullOrBlank()) {
                mutableListOf()
            } else {
                try {
                    val type = object : TypeToken<List<Song>>() {}.type
                    (gson.fromJson<List<Song>>(json, type) ?: mutableListOf()).toMutableList()
                } catch (e: Exception) {
                    mutableListOf()
                }
            }
            if (!current.any { it.id == song.id }) {
                current.add(0, song)
                prefs[KEY_SONGS] = gson.toJson(current)
            }
        }
    }

    suspend fun resetAccountData() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_USER_PROFILE)
            prefs.remove(KEY_PLAYLISTS)
            prefs.remove(KEY_HISTORY)
            prefs.remove(KEY_SONGS)
            prefs[KEY_IS_LOGGED_IN] = false
        }
    }
}
