package com.example

import android.app.Application
import com.example.data.local.IPigeonDatabase
import com.example.data.preferences.LoftPreferencesRepository
import com.example.data.repository.LoftRepository

class AppContainer(application: Application) {
    val database: IPigeonDatabase by lazy { IPigeonDatabase.getInstance(application) }
    val loftRepository: LoftRepository by lazy { LoftRepository(application, database) }
    val preferencesRepository: LoftPreferencesRepository by lazy { LoftPreferencesRepository(application) }
}

class IPigeonApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
