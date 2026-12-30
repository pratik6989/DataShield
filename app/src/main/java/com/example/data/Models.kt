package com.example.data

import androidx.compose.runtime.Immutable

enum class AppTab(val label: String) {
    SHIELD("Shield"),
    MONITOR("Monitor"),
    ALERTS("Alerts"),
    SETTINGS("Settings"),
}

enum class AlertSeverity(val label: String) {
    LOW("Notice"),
    MEDIUM("Warning"),
    HIGH("Urgent"),
    CRITICAL("Critical"),
}

enum class AlertSource(val label: String) {
    NOTIFICATION("Live Alert"),
    BREACH_SCAN("Breach Scan"),
    MANUAL_TEST("Test Check"),
}

enum class EscalationAction(val label: String) {
    SMS_1("Warning SMS #1"),
    SMS_2("Warning SMS #2"),
    AUTO_CALL("Auto-Call Contact"),
    DIALER_OPENED("Dialer Opened"),
    LOGGED_ONLY("Alert Logged"),
}

@Immutable
data class EmergencySettings(
    val protectionEnabled: Boolean = true,
    val contactName: String = "",
    val contactPhone: String = "",
    val contactRelation: String = "Family",
    val customSmsMessage: String = "DATASHIELD ALERT: Possible unauthorized access to my personal data detected on {platform}. Please check on me immediately.",
    val strikeCount: Int = 0,
    val callCountdownSeconds: Int = 10,
    val safeTestMode: Boolean = false,
    val vibrateOnAlert: Boolean = true,
    val soundOnAlert: Boolean = true,
    val lastScanEmail: String = "",
    // Privacy settings
    val blockScreenshots: Boolean = false,
    val redactLockScreenContent: Boolean = true,
    val silentDiscreetMode: Boolean = false,
    val maskPhoneInLogs: Boolean = false,
    val includeDetailsInSms: Boolean = true,
    val strictUnknownAppWatch: Boolean = false,
    val isUpgradeUnlocked: Boolean = false,
) {
    val hasEmergencyContact: Boolean
        get() = contactPhone.trim().isNotEmpty()

    fun displayPhone(rawPhone: String = contactPhone): String {
        val cleaned = rawPhone.trim()
        if (cleaned.isEmpty()) return ""
        if (!maskPhoneInLogs || cleaned.length <= 4) return cleaned
        return "•••• ${cleaned.takeLast(4)}"
    }
}

@Immutable
data class BreachCheckResult(
    val email: String,
    val breaches: List<String>,
    val checkedAtMillis: Long,
    val isExposed: Boolean,
    val errorMessage: String? = null,
)

@Immutable
data class PermissionStatus(
    val smsGranted: Boolean = false,
    val callGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val listenerEnabled: Boolean = false,
) {
    val grantedCount: Int
        get() = listOf(smsGranted, callGranted, notificationsGranted, listenerEnabled).count { it }
    val allReady: Boolean
        get() = smsGranted && callGranted && notificationsGranted && listenerEnabled
}

@Immutable
data class PendingCallEscalation(
    val incidentId: Long,
    val platform: String,
    val reason: String,
    val contactName: String,
    val contactPhone: String,
    val totalSeconds: Int,
    val remainingSeconds: Int,
)
