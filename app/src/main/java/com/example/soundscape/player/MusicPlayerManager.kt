package com.example.soundscape.player

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.ExoPlayer
import com.example.soundscape.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MusicPlayerManager(private val context: Context) {
    private var exoPlayer: ExoPlayer? = null

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackError = MutableStateFlow<String?>(null)
    val playbackError: StateFlow<String?> = _playbackError.asStateFlow()

    private var currentQueue: List<Song> = emptyList()
    private var currentIndex: Int = -1

    var onSongPlayed: ((Song) -> Unit)? = null

    init {
        initPlayer()
    }

    private fun initPlayer() {
        if (exoPlayer == null) {
            exoPlayer = ExoPlayer.Builder(context).build().apply {
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        _isPlaying.value = playing
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) {
                            playNextTrack()
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        _isPlaying.value = false
                        val errorMessage = "Audio source unavailable: ${error.localizedMessage ?: "Invalid URL or format"}"
                        _playbackError.value = errorMessage
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }
    }

    fun playSong(song: Song, queue: List<Song> = listOf(song)) {
        initPlayer()
        currentQueue = if (queue.isNotEmpty()) queue else listOf(song)
        currentIndex = currentQueue.indexOfFirst { it.id == song.id }.let { if (it >= 0) it else 0 }

        _currentSong.value = song
        _playbackError.value = null
        onSongPlayed?.invoke(song)

        if (song.audioUrl.isNotBlank()) {
            try {
                val mediaItem = MediaItem.fromUri(Uri.parse(song.audioUrl))
                exoPlayer?.run {
                    setMediaItem(mediaItem)
                    prepare()
                    play()
                }
            } catch (e: Exception) {
                _isPlaying.value = false
                val msg = "Cannot play '${song.title}': ${e.message}"
                _playbackError.value = msg
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        } else {
            // Soft placeholder state if track has no audio URL set
            _isPlaying.value = false
            val msg = "No audio source configured for '${song.title}'"
            _playbackError.value = msg
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    fun togglePlayPause() {
        exoPlayer?.let { player ->
            if (_currentSong.value == null && currentQueue.isNotEmpty()) {
                playSong(currentQueue[0], currentQueue)
                return
            }
            if (player.isPlaying) {
                player.pause()
            } else if (_currentSong.value != null) {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0)
                }
                player.play()
            }
        }
    }

    fun playNextTrack() {
        if (currentQueue.isEmpty()) return
        currentIndex = (currentIndex + 1) % currentQueue.size
        playSong(currentQueue[currentIndex], currentQueue)
    }

    fun playPreviousTrack() {
        if (currentQueue.isEmpty()) return
        currentIndex = if (currentIndex - 1 < 0) currentQueue.size - 1 else currentIndex - 1
        playSong(currentQueue[currentIndex], currentQueue)
    }

    fun clearError() {
        _playbackError.value = null
    }

    fun release() {
        exoPlayer?.release()
        exoPlayer = null
        _isPlaying.value = false
        _currentSong.value = null
    }
}
