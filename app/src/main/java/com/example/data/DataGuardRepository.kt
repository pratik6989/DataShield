package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class DataGuardRepository(
    private val incidentDao: IncidentDao,
    private val accountDao: MonitoredAccountDao,
    val settingsRepository: SettingsRepository,
    val breachScanner: BreachScanner,
) {
    val incidents: Flow<List<IncidentEntity>> = incidentDao.observeAll()
    val accounts: Flow<List<MonitoredAccountEntity>> = accountDao.observeAll()
    val settings: Flow<EmergencySettings> = settingsRepository.settingsFlow

    suspend fun ensureDefaultPlatformsSeeded() = withContext(Dispatchers.IO) {
        if (accountDao.count() == 0) {
            accountDao.insertAll(DataGuardDatabase.defaultPlatforms)
        }
    }

    suspend fun getEnabledAccounts(): List<MonitoredAccountEntity> = withContext(Dispatchers.IO) {
        accountDao.getEnabledOnce()
    }

    suspend fun addAccount(platformName: String, packageName: String, category: String, identifier: String) {
        withContext(Dispatchers.IO) {
            accountDao.insert(
                MonitoredAccountEntity(
                    platformName = platformName.trim(),
                    packageName = packageName.trim(),
                    category = category.trim().ifEmpty { "Online Platform" },
                    identifier = identifier.trim(),
                    isEnabled = true,
                )
            )
        }
    }

    suspend fun toggleAccount(id: Long, enabled: Boolean) = withContext(Dispatchers.IO) {
        accountDao.setEnabled(id, enabled)
    }

    suspend fun deleteAccount(account: MonitoredAccountEntity) = withContext(Dispatchers.IO) {
        accountDao.delete(account)
    }

    suspend fun touchAccountAlert(platformName: String, timestamp: Long) = withContext(Dispatchers.IO) {
        accountDao.touchLastAlert(platformName, timestamp)
    }

    suspend fun logIncident(incident: IncidentEntity): Long = withContext(Dispatchers.IO) {
        incidentDao.insert(incident)
    }

    suspend fun updateIncidentDispatch(id: Long, action: EscalationAction, status: String) =
        withContext(Dispatchers.IO) {
            incidentDao.updateDispatch(id, action.name, status)
        }

    suspend fun markIncidentResolved(id: Long) = withContext(Dispatchers.IO) {
        incidentDao.markResolved(id)
    }

    suspend fun markAllIncidentsResolved() = withContext(Dispatchers.IO) {
        incidentDao.markAllResolved()
    }

    suspend fun deleteIncident(id: Long) = withContext(Dispatchers.IO) {
        incidentDao.deleteById(id)
    }

    suspend fun clearAllIncidents() = withContext(Dispatchers.IO) {
        incidentDao.clearAll()
    }
}
