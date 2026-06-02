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
                in 5..11 -> "Good Morning, Soldier ⚔️"
                in 12..16 -> "Good Afternoon, Tactician 🗺️"
                in 17..21 -> "Good Evening, Survivor 🧣"
                else -> "Midnight Watch, Scout 🐎"
            }
        }

    val trendingPlaylists: List<RecommendationPlaylist> = listOf(
        RecommendationPlaylist(101, "Tatakae Echoes", "Orchestral war cries and heavy brass choruses", listOf(0xFF5A0010, 0xFFA30015)),
        RecommendationPlaylist(102, "Mikasa's Serenade", "Melancholic acoustic guitar strings for focus", listOf(0xFF101010, 0xFF5A0010)),
        RecommendationPlaylist(103, "Shiganshina Anthems", "Cinematic dark brass and stately strings", listOf(0xFFA30015, 0xFFD1112E)),
        RecommendationPlaylist(104, "Wall Rose Ambient", "Quiet metallic soundscapes before the battle", listOf(0xFF161616, 0xFFA30015))
    )
}
