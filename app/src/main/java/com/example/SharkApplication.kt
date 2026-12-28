package com.example

import android.app.Application
import com.example.audio.SoundManager
import com.example.data.SharkDatabase
import com.example.data.SharkRepository
import com.example.firebase.CloudRepository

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
        database = SharkDatabase.getInstance(this)
        repository = SharkRepository(database)
        cloudRepository = CloudRepository(this)
        soundManager = SoundManager(this)
    }
}
