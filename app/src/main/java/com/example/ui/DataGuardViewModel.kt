package com.example.ui

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.DataGuardApp
import com.example.data.AlertSeverity
import com.example.data.AlertSource
import com.example.data.AppTab
import com.example.data.BreachCheckResult
import com.example.data.EmergencySettings
import com.example.data.IncidentEntity
import com.example.data.MonitoredAccountEntity
import com.example.data.PendingCallEscalation
import com.example.data.PermissionStatus
import com.example.monitor.PermissionHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class DataGuardUiState(
    val settings: EmergencySettings = EmergencySettings(),
    val incidents: List<IncidentEntity> = emptyList(),
    val accounts: List<MonitoredAccountEntity> = emptyList(),
    val permissions: PermissionStatus = PermissionStatus(),
    val pendingCall: PendingCallEscalation? = null,
    val isScanningEmail: Boolean = false,
    val lastBreachResult: BreachCheckResult? = null,
    val activeTab: AppTab = AppTab.SHIELD,
    val showUpdateSheet: Boolean = false,
) {
    val activeIncidentCount: Int
        get() = incidents.count { !it.resolved }
    val enabledPlatformCount: Int
        get() = accounts.count { it.isEnabled }
}

class DataGuardViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DataGuardApp
    private val repository = app.container.repository
    private val engine = app.container.escalationEngine

    private val _permissions = MutableStateFlow(PermissionHelper.checkStatus(application))
    private val _activeTab = MutableStateFlow(AppTab.SHIELD)
    private val _isScanningEmail = MutableStateFlow(false)
    private val _lastBreachResult = MutableStateFlow<BreachCheckResult?>(null)
    private val _showUpdateSheet = MutableStateFlow(false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var countdownJob: Job? = null

    private data class UiMeta(
        val tab: AppTab,
        val scanning: Boolean,
        val breachResult: BreachCheckResult?,
        val showUpdateSheet: Boolean,
    )

    private val metaFlow = combine(
        _activeTab,
        _isScanningEmail,
        _lastBreachResult,
        _showUpdateSheet,
    ) { tab, scanning, result, showUpdate ->
        UiMeta(tab, scanning, result, showUpdate)
    }

    private val dataFlow = combine(
        repository.settings.distinctUntilChanged(),
        repository.incidents.distinctUntilChanged(),
        repository.accounts.distinctUntilChanged(),
        _permissions,
        engine.pendingCall,
    ) { settings, incidents, accounts, permissions, pendingCall ->
        DataGuardUiState(
            settings = settings,
            incidents = incidents,
            accounts = accounts,
            permissions = permissions,
            pendingCall = pendingCall,
        )
    }

    val uiState: StateFlow<DataGuardUiState> = combine(
        dataFlow,
        metaFlow,
    ) { data, meta ->
        data.copy(
            activeTab = meta.tab,
            isScanningEmail = meta.scanning,
            lastBreachResult = meta.breachResult,
            showUpdateSheet = meta.showUpdateSheet,
        )
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DataGuardUiState(permissions = _permissions.value),
        )

    init {
        viewModelScope.launch {
            engine.pendingCall.collect { pending ->
                if (pending != null && countdownJob?.isActive != true) {
                    startCallCountdownLoop()
                } else if (pending == null) {
                    countdownJob?.cancel()
                    countdownJob = null
                }
            }
        }
    }

    private fun startCallCountdownLoop() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (true) {
                val current = engine.pendingCall.value ?: break
                if (current.remainingSeconds <= 0) {
                    val result = engine.executeEmergencyCall()
                    _messages.tryEmit(result.second)
                    break
                }
                delay(1_000L)
                engine.tickCountdown()
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun refreshPermissions() {
        _permissions.value = PermissionHelper.checkStatus(getApplication())
    }

    fun toggleProtection(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsRepository.updateProtectionEnabled(enabled)
            _messages.tryEmit(if (enabled) "Protection enabled" else "Monitoring paused")
        }
    }

    fun saveEmergencyContact(name: String, phone: String, relation: String) {
        viewModelScope.launch {
            repository.settingsRepository.saveEmergencyContact(name, phone, relation)
            _messages.tryEmit("Emergency contact saved")
        }
    }

    fun updateCustomSms(template: String) {
        viewModelScope.launch {
            repository.settingsRepository.updateCustomSms(template)
            _messages.tryEmit("Warning SMS template updated")
        }
    }

    fun updateCallCountdown(seconds: Int) {
        viewModelScope.launch {
            repository.settingsRepository.updateCallCountdownSeconds(seconds)
        }
    }

    fun updateSafeTestMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsRepository.updateSafeTestMode(enabled)
            _messages.tryEmit(
                if (enabled) "Safe Test Mode on (SMS & calls simulated)"
                else "Live Dispatch Mode active"
            )
        }
    }

    fun updateVibrate(enabled: Boolean) {
        viewModelScope.launch { repository.settingsRepository.updateVibrateOnAlert(enabled) }
    }

    fun updateSound(enabled: Boolean) {
        viewModelScope.launch { repository.settingsRepository.updateSoundOnAlert(enabled) }
    }

    fun updateBlockScreenshots(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsRepository.updateBlockScreenshots(enabled)
            _messages.tryEmit(
                if (enabled) "Screenshots & previews blocked"
                else "Screenshots allowed again"
            )
        }
    }

    fun updateRedactLockScreen(enabled: Boolean) {
        viewModelScope.launch { repository.settingsRepository.updateRedactLockScreenContent(enabled) }
    }

    fun updateSilentDiscreetMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.settingsRepository.updateSilentDiscreetMode(enabled)
            _messages.tryEmit(
                if (enabled) "Silent discreet mode enabled"
                else "Standard alert feedback active"
            )
        }
    }

    fun openUpdateSheet() {
        _showUpdateSheet.value = true
    }

    fun closeUpdateSheet() {
        _showUpdateSheet.value = false
    }

    fun activateUpgradePreview() {
        viewModelScope.launch {
            repository.settingsRepository.updateUpgradeUnlocked(true)
            _showUpdateSheet.value = false
            _messages.tryEmit("₹120 Upgrade active — privacy enabled for every online app")
        }
    }

    fun revertToFreePlan() {
        viewModelScope.launch {
            repository.settingsRepository.updateUpgradeUnlocked(false)
            _showUpdateSheet.value = false
            _messages.tryEmit("Switched back to Free plan")
        }
    }

    fun updateMaskPhoneInLogs(enabled: Boolean) {
        viewModelScope.launch { repository.settingsRepository.updateMaskPhoneInLogs(enabled) }
    }

    fun updateIncludeDetailsInSms(enabled: Boolean) {
        viewModelScope.launch { repository.settingsRepository.updateIncludeDetailsInSms(enabled) }
    }

    fun updateStrictUnknownAppWatch(enabled: Boolean) {
        viewModelScope.launch { repository.settingsRepository.updateStrictUnknownAppWatch(enabled) }
    }

    fun triggerTestStrike(platform: String = "Google / Gmail") {
        viewModelScope.launch {
            val currentStrike = uiState.value.settings.strikeCount
            val nextStrike = (currentStrike + 1).coerceAtMost(3)
            val title = when (nextStrike) {
                1 -> "Unrecognized sign-in attempt"
                2 -> "Repeated personal data access probe"
                else -> "Critical intrusion — 3rd detection"
            }
            val detail = when (nextStrike) {
                1 -> "Test check: unknown device attempted to view account profile on $platform."
                2 -> "Test check: second unauthorized access signal detected on $platform."
                else -> "Test check: third consecutive breach trigger — automatic call escalation."
            }
            val outcome = engine.handleIntrusion(
                platform = platform,
                title = title,
                detail = detail,
                severity = if (nextStrike == 3) AlertSeverity.CRITICAL else AlertSeverity.HIGH,
                source = AlertSource.MANUAL_TEST,
            )
            _messages.tryEmit(outcome.message)
        }
    }

    fun markSafeAndReset() {
        viewModelScope.launch {
            engine.cancelPendingCall()
            repository.settingsRepository.updateStrikeCount(0)
            repository.markAllIncidentsResolved()
            _messages.tryEmit("Marked safe — strike counter reset to 0/3")
        }
    }

    fun callEmergencyNow() {
        viewModelScope.launch {
            countdownJob?.cancel()
            val result = engine.executeEmergencyCall()
            _messages.tryEmit(result.second)
        }
    }

    fun cancelPendingCall() {
        viewModelScope.launch {
            countdownJob?.cancel()
            engine.cancelPendingCall()
            repository.settingsRepository.updateStrikeCount(0)
            _messages.tryEmit("Emergency call cancelled — strike counter reset")
        }
    }

    fun togglePlatform(accountId: Long, enabled: Boolean) {
        viewModelScope.launch { repository.toggleAccount(accountId, enabled) }
    }

    fun addPlatform(name: String, packageName: String, category: String, identifier: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addAccount(name, packageName, category, identifier)
            _messages.tryEmit("Added $name to monitored platforms")
        }
    }

    fun deletePlatform(account: MonitoredAccountEntity) {
        viewModelScope.launch {
            repository.deleteAccount(account)
            _messages.tryEmit("Removed ${account.platformName}")
        }
    }

    fun scanEmailExposure(email: String) {
        if (_isScanningEmail.value) return
        viewModelScope.launch {
            _isScanningEmail.value = true
            repository.settingsRepository.updateLastScanEmail(email)
            val result = repository.breachScanner.checkEmail(email)
            _lastBreachResult.value = result
            _isScanningEmail.value = false

            if (result.errorMessage != null) {
                _messages.tryEmit(result.errorMessage)
            } else if (result.isExposed) {
                val preview = result.breaches.take(3).joinToString(", ")
                val outcome = engine.handleIntrusion(
                    platform = "Email Breach Check",
                    title = "${result.breaches.size} data breach exposure(s) found",
                    detail = "${result.email} appeared in: $preview",
                    severity = AlertSeverity.HIGH,
                    source = AlertSource.BREACH_SCAN,
                )
                _messages.tryEmit("Exposure found! ${outcome.message}")
            } else {
                _messages.tryEmit("No known public breaches found for ${result.email}")
            }
        }
    }

    fun resolveIncident(id: Long) {
        viewModelScope.launch {
            repository.markIncidentResolved(id)
        }
    }

    fun deleteIncident(id: Long) {
        viewModelScope.launch {
            repository.deleteIncident(id)
        }
    }

    fun clearAllIncidents() {
        viewModelScope.launch {
            repository.clearAllIncidents()
            _messages.tryEmit("Alert history cleared")
        }
    }

    override fun onCleared() {
        engine.stopAlertSound()
        super.onCleared()
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DataGuardViewModel(application) as T
        }
    }
}
