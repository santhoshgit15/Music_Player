package com.example.auramusic.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.example.auramusic.data.db.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Long,
    val uri: String,
    val artworkUri: String?,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val addedDate: Long = 0L
)

fun SongEntity.toModel() = Song(
    id = id,
    title = title,
    artist = artist,
    album = album,
    duration = duration,
    uri = uri,
    artworkUri = artworkUri,
    isFavorite = isFavorite,
    playCount = playCount,
    addedDate = addedDate
)

fun Song.toEntity() = SongEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    duration = duration,
    uri = uri,
    artworkUri = artworkUri,
    isFavorite = isFavorite,
    playCount = playCount,
    addedDate = addedDate
)

class MusicRepository(
    private val context: Context,
    private val database: AuraDatabase
) {
    private val songDao = database.songDao()
    private val playlistDao = database.playlistDao()
    private val recentSongDao = database.recentSongDao()

    val allSongs: Flow<List<Song>> = songDao.getAllSongs().map { entities ->
        entities.map { it.toModel() }
    }

    val favoriteSongs: Flow<List<Song>> = songDao.getFavoriteSongs().map { entities ->
        entities.map { it.toModel() }
    }

    val playlists: Flow<List<PlaylistEntity>> = playlistDao.getAllPlaylists()

    fun getSongsInPlaylist(playlistId: Long): Flow<List<Song>> {
        return playlistDao.getSongsInPlaylist(playlistId).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getRecentSongs(limit: Int = 20): Flow<List<Song>> {
        return recentSongDao.getRecentSongs(limit).map { entities ->
            entities.map { it.toModel() }
        }
    }

    fun getMostPlayedSongs(limit: Int = 10): Flow<List<Song>> {
        return songDao.getMostPlayedSongs(limit).map { entities ->
            entities.map { it.toModel() }
        }
    }

    suspend fun updateFavoriteStatus(songId: String, isFavorite: Boolean) {
        withContext(Dispatchers.IO) {
            songDao.updateFavoriteStatus(songId, isFavorite)
        }
    }

    suspend fun incrementPlayCount(songId: String) {
        withContext(Dispatchers.IO) {
            songDao.incrementPlayCount(songId)
        }
    }

    suspend fun addToRecent(songId: String) {
        withContext(Dispatchers.IO) {
            recentSongDao.insertRecentSong(RecentSongEntity(songId, System.currentTimeMillis()))
            songDao.incrementPlayCount(songId)
        }
    }

    suspend fun createPlaylist(name: String): Long {
        return withContext(Dispatchers.IO) {
            playlistDao.insertPlaylist(PlaylistEntity(name = name))
        }
    }

    suspend fun deletePlaylist(playlistId: Long) {
        withContext(Dispatchers.IO) {
            playlistDao.deletePlaylist(playlistId)
        }
    }

    suspend fun addSongToPlaylist(songId: String, playlistId: Long) {
        withContext(Dispatchers.IO) {
            playlistDao.insertSongToPlaylist(SongPlaylistCrossRef(songId, playlistId))
        }
    }

    suspend fun removeSongFromPlaylist(songId: String, playlistId: Long) {
        withContext(Dispatchers.IO) {
            playlistDao.deleteSongFromPlaylist(songId, playlistId)
        }
    }

    // Scans local media storage and caches tracks in the Room database.
    suspend fun scanLocalMusic(): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val songList = mutableListOf<SongEntity>()
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.ALBUM_ID,
                MediaStore.Audio.Media.DATA
            )

            // Select only files that are recognized as music, excluding audiobooks or podcasts if needed
            val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
            val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

            val queryUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

            context.contentResolver.query(
                queryUri,
                projection,
                selection,
                null,
                sortOrder
            )?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn).toString()
                    val title = cursor.getString(titleColumn) ?: "Unknown Track"
                    val artist = cursor.getString(artistColumn) ?: "Unknown Artist"
                    val album = cursor.getString(albumColumn) ?: "Unknown Album"
                    val duration = cursor.getLong(durationColumn)
                    val albumId = cursor.getLong(albumIdColumn)
                    val path = cursor.getString(dataColumn) ?: ""

                    // Filter out short audio clips like ringtones (< 10 seconds)
                    if (duration < 10000) continue

                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id.toLong()).toString()
                    val artworkUri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    ).toString()

                    // Check if song already exists to preserve custom fields like isFavorite and playCount
                    val existingSong = songDao.getSongById(id)
                    val isFavorite = existingSong?.isFavorite ?: false
                    val playCount = existingSong?.playCount ?: 0

                    songList.add(
                        SongEntity(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            duration = duration,
                            uri = uri,
                            artworkUri = artworkUri,
                            isFavorite = isFavorite,
                            playCount = playCount
                        )
                    )
                }
            }

            if (songList.isNotEmpty()) {
                songDao.insertSongs(songList)
            }
            Result.success(songList.size)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
