package com.example.auramusic

import android.app.Application
import com.example.auramusic.di.AuraContainer

class AuraApplication : Application() {

    lateinit var container: AuraContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AuraContainer(this)
    }

    override fun onTerminate() {
        container.playbackConnection.cleanUp()
        super.onTerminate()
    }
}
