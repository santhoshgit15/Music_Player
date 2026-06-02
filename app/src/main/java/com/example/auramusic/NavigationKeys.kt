package com.example.auramusic

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object Splash : NavKey

@Serializable
data object Shell : NavKey

@Serializable
data class PlaylistDetails(val id: Long, val name: String) : NavKey

@Serializable
data class ArtistDetails(val name: String) : NavKey

@Serializable
data class AlbumDetails(val name: String, val artist: String) : NavKey
