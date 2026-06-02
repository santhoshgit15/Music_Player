package com.example.auramusic.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongs(songs: List<SongEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity)

    @Query("SELECT * FROM songs ORDER BY title ASC")
    fun getAllSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE isFavorite = 1 ORDER BY title ASC")
    fun getFavoriteSongs(): Flow<List<SongEntity>>

    @Query("UPDATE songs SET isFavorite = :isFavorite WHERE id = :songId")
    suspend fun updateFavoriteStatus(songId: String, isFavorite: Boolean)

    @Query("UPDATE songs SET playCount = playCount + 1 WHERE id = :songId")
    suspend fun incrementPlayCount(songId: String)

    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getSongById(songId: String): SongEntity?

    @Query("SELECT * FROM songs ORDER BY playCount DESC LIMIT :limit")
    fun getMostPlayedSongs(limit: Int): Flow<List<SongEntity>>
}

@Dao
interface PlaylistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("SELECT * FROM playlists ORDER BY name ASC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSongToPlaylist(crossRef: SongPlaylistCrossRef)

    @Query("DELETE FROM song_playlist_cross_ref WHERE songId = :songId AND playlistId = :playlistId")
    suspend fun deleteSongFromPlaylist(songId: String, playlistId: Long)

    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN song_playlist_cross_ref ref ON s.id = ref.songId
        WHERE ref.playlistId = :playlistId
        ORDER BY s.title ASC
    """)
    fun getSongsInPlaylist(playlistId: Long): Flow<List<SongEntity>>
}

@Dao
interface RecentSongDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentSong(recent: RecentSongEntity)

    @Query("""
        SELECT s.* FROM songs s
        INNER JOIN recent_songs r ON s.id = r.songId
        ORDER BY r.lastPlayedAt DESC
        LIMIT :limit
    """)
    fun getRecentSongs(limit: Int): Flow<List<SongEntity>>
}
