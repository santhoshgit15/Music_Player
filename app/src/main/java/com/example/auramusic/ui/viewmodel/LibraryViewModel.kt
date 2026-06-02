package com.example.auramusic.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auramusic.data.db.PlaylistEntity
import com.example.auramusic.data.repository.MusicRepository
import com.example.auramusic.data.repository.Song
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class Album(
    val name: String,
    val artist: String,
    val songs: List<Song>,
    val artworkUri: String?
)

data class Artist(
    val name: String,
    val songs: List<Song>,
    val artworkUri: String?
)

class LibraryViewModel(
    private val repository: MusicRepository
) : ViewModel() {

    val allSongs: StateFlow<List<Song>> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Group songs dynamically into Album items
    val albums: StateFlow<List<Album>> = repository.allSongs
        .map { songs ->
            songs.groupBy { it.album }.map { (albumName, albumSongs) ->
                Album(
                    name = albumName,
                    artist = albumSongs.firstOrNull()?.artist ?: "Unknown Artist",
                    songs = albumSongs,
                    artworkUri = albumSongs.firstOrNull()?.artworkUri
                )
            }.sortedBy { it.name }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Group songs dynamically into Artist items
    val artists: StateFlow<List<Artist>> = repository.allSongs
        .map { songs ->
            songs.groupBy { it.artist }.map { (artistName, artistSongs) ->
                Artist(
                    name = artistName,
                    songs = artistSongs,
                    artworkUri = artistSongs.firstOrNull()?.artworkUri
                )
            }.sortedBy { it.name }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanResult = MutableSharedFlow<Result<Int>>()
    val scanResult = _scanResult.asSharedFlow()

    fun scanLocalMusic() {
        viewModelScope.launch {
            _isScanning.value = true
            val result = repository.scanLocalMusic()
            _isScanning.value = false
            _scanResult.emit(result)
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            repository.createPlaylist(name)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun addSongToPlaylist(songId: String, playlistId: Long) {
        viewModelScope.launch {
            repository.addSongToPlaylist(songId, playlistId)
        }
    }

    fun removeSongFromPlaylist(songId: String, playlistId: Long) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(songId, playlistId)
        }
    }

    fun getSongsInPlaylist(playlistId: Long): Flow<List<Song>> {
        return repository.getSongsInPlaylist(playlistId)
    }
}
