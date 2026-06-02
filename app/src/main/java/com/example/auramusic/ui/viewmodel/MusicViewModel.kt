package com.example.auramusic.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.palette.graphics.Palette
import com.example.auramusic.data.playback.PlaybackConnection
import com.example.auramusic.data.playback.PlaybackState
import com.example.auramusic.data.repository.MusicRepository
import com.example.auramusic.data.repository.Song
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.InputStream
import java.net.URL

class MusicViewModel(
    private val repository: MusicRepository,
    val playbackConnection: PlaybackConnection
) : ViewModel() {

    val currentSong = playbackConnection.currentSong
    val isPlaying = playbackConnection.isPlaying
    val playbackState = playbackConnection.playbackState
    val currentPosition = playbackConnection.currentPosition
    val duration = playbackConnection.duration
    val shuffleMode = playbackConnection.shuffleMode
    val repeatMode = playbackConnection.repeatMode
    val volume = playbackConnection.volume

    // Dynamic Artwork Colors State Flow for Glassmorphic backgrounds (purple/blue/pink default)
    private val _artworkColors = MutableStateFlow(listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)))
    val artworkColors: StateFlow<List<Color>> = _artworkColors.asStateFlow()

    // Sleep Timer Remaining Time (in Seconds), 0 means timer is not running
    private val _sleepTimerSeconds = MutableStateFlow(0)
    val sleepTimerSeconds: StateFlow<Int> = _sleepTimerSeconds.asStateFlow()

    private var sleepTimerJob: Job? = null

    // Queue status
    fun getQueue() = playbackConnection.getQueue()

    init {
        // Collect current song updates to register history, increment counts, and extract album art colors
        viewModelScope.launch {
            currentSong.collectLatest { song ->
                song?.let {
                    repository.addToRecent(it.id)
                    extractColorsFromArtwork(it.artworkUri)
                }
            }
        }
    }

    fun playSong(songs: List<Song>, startIndex: Int) {
        playbackConnection.playSong(songs, startIndex)
    }

    fun playPause() {
        if (isPlaying.value) {
            playbackConnection.pause()
        } else {
            playbackConnection.play()
        }
    }

    fun next() {
        playbackConnection.next()
    }

    fun previous() {
        playbackConnection.previous()
    }

    fun seekTo(positionMs: Long) {
        playbackConnection.seekTo(positionMs)
    }

    fun toggleShuffle() {
        playbackConnection.toggleShuffle()
    }

    fun toggleRepeat() {
        playbackConnection.toggleRepeat()
    }

    fun setVolume(vol: Float) {
        playbackConnection.setVolume(vol)
    }

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            repository.updateFavoriteStatus(song.id, !song.isFavorite)
            // Trigger a refresh on current song if it's the active one
            if (currentSong.value?.id == song.id) {
                playbackConnection.currentSong.value?.let {
                    playbackConnection.playSong(playbackConnection.getQueue(), playbackConnection.getQueue().indexOf(it))
                }
            }
        }
    }

    // Set Sleep Timer in minutes. 0 cancels the timer.
    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes == 0) {
            _sleepTimerSeconds.value = 0
            return
        }

        _sleepTimerSeconds.value = minutes * 60
        sleepTimerJob = viewModelScope.launch(Dispatchers.Main) {
            while (_sleepTimerSeconds.value > 0) {
                delay(1000)
                _sleepTimerSeconds.value = _sleepTimerSeconds.value - 1
            }
            // Timer expired: pause music
            playbackConnection.pause()
        }
    }

    // Dynamic color extraction using Palette API
    private fun extractColorsFromArtwork(artworkUri: String?) {
        if (artworkUri == null) {
            resetArtworkColors()
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val url = URL(artworkUri)
                val connection = url.openConnection()
                connection.connectTimeout = 3000
                connection.readTimeout = 3000
                val input: InputStream = connection.getInputStream()
                val bitmap = BitmapFactory.decodeStream(input)
                
                bitmap?.let { bmp ->
                    Palette.from(bmp).generate { palette ->
                        palette?.let { pal ->
                            val startColor = pal.getVibrantColor(0xFF8E2DE2.toInt())
                            val endColor = pal.getDarkMutedColor(0xFF4A00E0.toInt())
                            _artworkColors.value = listOf(Color(startColor), Color(endColor))
                        }
                    }
                } ?: resetArtworkColors()
            } catch (e: Exception) {
                resetArtworkColors()
            }
        }
    }

    private fun resetArtworkColors() {
        // Default modern gradient (Aura gradient: Purple to Deep Violet-Blue)
        _artworkColors.value = listOf(Color(0xFF7F00FF), Color(0xFFE100FF))
    }

    // Generates a mock lyrics list for testing and synchronized scrolling.
    fun getLyricsForCurrentSong(): List<Pair<Long, String>> {
        val song = currentSong.value ?: return emptyList()
        val durationMs = duration.value.coerceAtLeast(30000L)
        
        // Let's create beautiful anime-themed synchronized scrolling lyrics!
        return listOf(
            0L to "✨ ${song.title} - Playing on Aura Music ✨",
            (durationMs * 0.05).toLong() to "I can feel the resonance in the silent air...",
            (durationMs * 0.12).toLong() to "Gliding through the stardust, without a single care.",
            (durationMs * 0.20).toLong() to "All the neon lights of the cyberpunk bay,",
            (durationMs * 0.28).toLong() to "Guiding my lonely heart all through the dark gray.",
            (durationMs * 0.38).toLong() to "🌸 Chorus: Let your voice sound in my dreams...",
            (durationMs * 0.46).toLong() to "Nothing is as far or as distant as it seems!",
            (durationMs * 0.54).toLong() to "We are flowing through the waves of time,",
            (durationMs * 0.62).toLong() to "Matching every beat in this cybernetic rhyme.",
            (durationMs * 0.72).toLong() to "Looking at the visualizer's glowing heights,",
            (durationMs * 0.80).toLong() to "Bathing in the violet-purple-indigo nights...",
            (durationMs * 0.88).toLong() to "💫 Aura Music - Feel the flow in your soul 💫",
            (durationMs * 0.95).toLong() to "Thank you for listening..."
        )
    }
}
