package com.example

import android.app.Application
import android.content.Context
import com.example.data.SanitationRepository
import com.example.data.local.LafiaDatabase
import com.example.data.local.PreferencesRepository
import com.example.notifications.NotificationHelper
import com.example.notifications.WorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database = LafiaDatabase.getInstance(context)
    val preferencesRepository = PreferencesRepository(context)
    val repository = SanitationRepository(
        dao = database.dao(),
        prefs = preferencesRepository,
    )
}

class LafiaCleanApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannels(this)
        appScope.launch {
            val prefs = container.preferencesRepository.currentPreferences()
            WorkScheduler.schedulePeriodicCheck(
                context = this@LafiaCleanApp,
                intervalHours = prefs.checkIntervalHours,
                enabled = prefs.autoCheckEnabled,
            )
        }
    }
}
