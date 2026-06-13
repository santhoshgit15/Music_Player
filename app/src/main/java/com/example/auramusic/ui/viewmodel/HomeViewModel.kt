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
        get() = "Welcome to WAVE"

    val trendingPlaylists: List<RecommendationPlaylist> = listOf(
        RecommendationPlaylist(101, "Analogue Studio", "Warm vinyl and physical reel tape recordings", listOf(0xFFF1EEEA, 0xFFE8E5E1)),
        RecommendationPlaylist(102, "Warm Acoustics", "Natural wood acoustic guitar and soft piano", listOf(0xFFFFFFFF, 0xFFF1EEEA)),
        RecommendationPlaylist(103, "Dieter's Choice", "Structured, functional audio designs for focus", listOf(0xFFE8E5E1, 0xFFDDDAD6)),
        RecommendationPlaylist(104, "Minimal Ambient", "Calm and intentional soundscapes", listOf(0xFFF6F4F1, 0xFFE8E5E1))
    )
}
