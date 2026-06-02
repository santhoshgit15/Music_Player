package com.example.auramusic.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auramusic.data.repository.MusicRepository
import com.example.auramusic.data.repository.Song
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class RecommendationPlaylist(
    val id: Long,
    val name: String,
    val description: String,
    val gradientColors: List<Long>
)

class HomeViewModel(
    private val repository: MusicRepository
) : ViewModel() {

    val recentlyPlayed: StateFlow<List<Song>> = repository.getRecentSongs(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayed: StateFlow<List<Song>> = repository.getMostPlayedSongs(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSongs: StateFlow<List<Song>> = repository.favoriteSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val greetingText: String
        get() {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return when (hour) {
                in 5..11 -> "Good Morning, Listener 🌸"
                in 12..16 -> "Good Afternoon, Sailor 🌊"
                in 17..21 -> "Good Evening, Neon Rider ✨"
                else -> "Welcome to the Night, Dreamer 🌙"
            }
        }

    val trendingPlaylists: List<RecommendationPlaylist> = listOf(
        RecommendationPlaylist(101, "Synthwave Dreams", "Retrofuturistic basslines & synth leads", listOf(0xFF8A2387, 0xFFE94057, 0xFFF27121)),
        RecommendationPlaylist(102, "Cyber Chillout", "Lofi frequencies for deep coding sessions", listOf(0xFF00C9FF, 0xFF92FE9D)),
        RecommendationPlaylist(103, "Tokyo Night Drive", "J-Pop and dynamic electronic melodies", listOf(0xFF4A00E0, 0xFF8E2DE2)),
        RecommendationPlaylist(104, "Aura Resonance", "Ambient glowing soundscapes for focus", listOf(0xFFF12711, 0xFFF5AF19))
    )
}
