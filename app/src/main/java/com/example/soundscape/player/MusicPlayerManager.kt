package com.example.soundscape.player

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.ExoPlayer
import com.example.soundscape.model.Song
import kotlinx.coroutines.*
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

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private var isHighQualityAudio = false
    private var currentQueue: List<Song> = emptyList()
    private var currentIndex: Int = -1

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    var onSongPlayed: ((Song) -> Unit)? = null

    init {
        initPlayer()
    }

    private fun initPlayer() {
        if (exoPlayer == null) {
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()

            exoPlayer = ExoPlayer.Builder(context).build().apply {
                setAudioAttributes(audioAttributes, true)
                volume = if (isHighQualityAudio) 1.0f else 0.70f
                addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(playing: Boolean) {
                        _isPlaying.value = playing
                        if (playing) {
                            startProgressUpdates()
                        } else {
                            stopProgressUpdates()
                        }
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY) {
                            _durationMs.value = duration.coerceAtLeast(0L)
                        } else if (playbackState == Player.STATE_ENDED) {
                            _currentPositionMs.value = _durationMs.value
                            playNextTrack()
                        }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        _isPlaying.value = false
                        stopProgressUpdates()
                        val errorMessage = "Audio resource error: ${error.localizedMessage ?: "File unreadable"}"
                        _playbackError.value = errorMessage
                        Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }
    }

    fun setHighQualityAudio(enabled: Boolean) {
        isHighQualityAudio = enabled
        exoPlayer?.volume = if (enabled) 1.0f else 0.70f
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                exoPlayer?.let { player ->
                    if (player.isPlaying) {
                        _currentPositionMs.value = player.currentPosition.coerceAtLeast(0L)
                        _durationMs.value = player.duration.coerceAtLeast(0L)
                    }
                }
                delay(200)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    fun playSong(song: Song, queue: List<Song> = listOf(song)) {
        initPlayer()
        currentQueue = if (queue.isNotEmpty()) queue else listOf(song)
        currentIndex = currentQueue.indexOfFirst { it.id == song.id }.let { if (it >= 0) it else 0 }

        _currentSong.value = song
        _playbackError.value = null
        _currentPositionMs.value = 0L
        _durationMs.value = 0L
        onSongPlayed?.invoke(song)

        val resId = song.audioResId
        if (resId != null) {
            try {
                val rawUri = Uri.parse("android.resource://" + context.packageName + "/" + resId)
                val mediaItem = MediaItem.fromUri(rawUri)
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
            _isPlaying.value = false
            val msg = "No audio file available for '${song.title}'"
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

    fun seekTo(positionMs: Long) {
        exoPlayer?.seekTo(positionMs)
        _currentPositionMs.value = positionMs
    }

    fun toggleShuffle() {
        exoPlayer?.let { player ->
            val newShuffle = !player.shuffleModeEnabled
            player.shuffleModeEnabled = newShuffle
            _isShuffleEnabled.value = newShuffle
        }
    }

    fun toggleRepeat() {
        exoPlayer?.let { player ->
            val nextMode = when (_repeatMode.value) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
            player.repeatMode = nextMode
            _repeatMode.value = nextMode
        }
    }

    fun playNextTrack() {
        if (currentQueue.isEmpty()) return
        if (_isShuffleEnabled.value && currentQueue.size > 1) {
            var nextIndex = (0 until currentQueue.size).random()
            if (nextIndex == currentIndex) {
                nextIndex = (currentIndex + 1) % currentQueue.size
            }
            currentIndex = nextIndex
        } else {
            currentIndex = (currentIndex + 1) % currentQueue.size
        }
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
        stopProgressUpdates()
        scope.cancel()
        exoPlayer?.release()
        exoPlayer = null
        _isPlaying.value = false
        _currentSong.value = null
        _currentPositionMs.value = 0L
        _durationMs.value = 0L
    }
}
