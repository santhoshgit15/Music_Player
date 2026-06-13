package com.example.auramusic.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auramusic.data.repository.MusicRepository
import com.example.auramusic.data.repository.Song
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SearchResult(
    val songs: List<Song>,
    val artists: List<String>,
    val albums: List<String>
)

class SearchViewModel(
    private val repository: MusicRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchHistory = MutableStateFlow(listOf("Acoustic", "Ambient", "Jazz", "Electronic", "Classical", "Bass"))
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    val searchResults: StateFlow<SearchResult> = _searchQuery
        .combine(repository.allSongs) { query, allSongs ->
            if (query.isBlank()) {
                SearchResult(emptyList(), emptyList(), emptyList())
            } else {
                val filteredSongs = allSongs.filter {
                    it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true) ||
                    it.album.contains(query, ignoreCase = true)
                }
                
                val filteredArtists = allSongs
                    .map { it.artist }
                    .distinct()
                    .filter { it.contains(query, ignoreCase = true) }

                val filteredAlbums = allSongs
                    .map { it.album }
                    .distinct()
                    .filter { it.contains(query, ignoreCase = true) }

                SearchResult(filteredSongs, filteredArtists, filteredAlbums)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            SearchResult(emptyList(), emptyList(), emptyList())
        )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun addSearchToHistory(query: String) {
        if (query.isNotBlank()) {
            val current = _searchHistory.value.toMutableList()
            current.remove(query)
            current.add(0, query)
            _searchHistory.value = current.take(8)
        }
    }

    fun clearSearchHistory() {
        _searchHistory.value = emptyList()
    }
}
