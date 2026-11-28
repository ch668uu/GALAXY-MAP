package com.galaxymap.app

import android.content.Context
import com.galaxymap.app.data.repository.GalaxyRepository
import com.galaxymap.app.data.repository.UserPreferencesRepository
import com.galaxymap.app.domain.navigation.JourneyStore
import com.galaxymap.app.domain.navigation.SpeechAnnouncer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {

    private val applicationContext = context.applicationContext
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val repository = GalaxyRepository(applicationContext)
    val userPreferences = UserPreferencesRepository(applicationContext)
    val journeyStore = JourneyStore()
    val speechAnnouncer = SpeechAnnouncer(applicationContext)

    init {
        reload()
    }

    fun reload() {
        applicationScope.launch {
            repository.ensureLoaded()
        }
    }
}
