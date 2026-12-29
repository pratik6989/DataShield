package com.example

import android.app.Application
import com.example.data.BreachScanner
import com.example.data.DataGuardDatabase
import com.example.data.DataGuardRepository
import com.example.data.SettingsRepository
import com.example.monitor.EscalationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    private val database = DataGuardDatabase.getInstance(application)
    val settingsRepository = SettingsRepository(application)
    val breachScanner = BreachScanner()
    val repository = DataGuardRepository(
        incidentDao = database.incidentDao(),
        accountDao = database.monitoredAccountDao(),
        settingsRepository = settingsRepository,
        breachScanner = breachScanner,
    )
    val escalationEngine = EscalationEngine(application, repository)
}

class DataGuardApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.escalationEngine.ensureNotificationChannels()
        appScope.launch {
            container.repository.ensureDefaultPlatformsSeeded()
        }
    }
}
