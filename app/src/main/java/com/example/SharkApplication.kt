package com.example

import android.app.Application
import com.example.audio.SoundManager
import com.example.data.SharkDatabase
import com.example.data.SharkRepository
import com.example.firebase.CloudRepository

import com.google.firebase.FirebaseApp

class SharkApplication : Application() {
    lateinit var database: SharkDatabase
        private set
    lateinit var repository: SharkRepository
        private set
    lateinit var cloudRepository: CloudRepository
        private set
    lateinit var soundManager: SoundManager
        private set

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            runCatching { FirebaseApp.initializeApp(this) }
        }
        database = SharkDatabase.getInstance(this)
        repository = SharkRepository(database)
        cloudRepository = CloudRepository(this)
        soundManager = SoundManager(this)
    }
}
