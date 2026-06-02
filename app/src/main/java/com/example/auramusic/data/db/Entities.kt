package com.example.auramusic.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val uri: String,
    val artworkUri: String?,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val addedDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "song_playlist_cross_ref", primaryKeys = ["songId", "playlistId"])
data class SongPlaylistCrossRef(
    val songId: String,
    val playlistId: Long
)

@Entity(tableName = "recent_songs")
data class RecentSongEntity(
    @PrimaryKey val songId: String,
    val lastPlayedAt: Long = System.currentTimeMillis()
)
