package com.example.auramusic.di

import android.content.Context
import com.example.auramusic.data.db.AuraDatabase
import com.example.auramusic.data.playback.PlaybackConnection
import com.example.auramusic.data.repository.MusicRepository

class AuraContainer(private val context: Context) {
    val database: AuraDatabase by lazy {
        AuraDatabase.getInstance(context)
    }

    val musicRepository: MusicRepository by lazy {
        MusicRepository(context, database)
    }

    val playbackConnection: PlaybackConnection by lazy {
        PlaybackConnection(context)
    }
}
