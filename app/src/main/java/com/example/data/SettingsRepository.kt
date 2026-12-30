package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataGuardDataStore by preferencesDataStore(name = "dataguard_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
        val CONTACT_NAME = stringPreferencesKey("contact_name")
        val CONTACT_PHONE = stringPreferencesKey("contact_phone")
        val CONTACT_RELATION = stringPreferencesKey("contact_relation")
        val CUSTOM_SMS = stringPreferencesKey("custom_sms")
        val STRIKE_COUNT = intPreferencesKey("strike_count")
        val CALL_COUNTDOWN_SECONDS = intPreferencesKey("call_countdown_seconds")
        val SAFE_TEST_MODE = booleanPreferencesKey("safe_test_mode")
        val VIBRATE_ON_ALERT = booleanPreferencesKey("vibrate_on_alert")
        val SOUND_ON_ALERT = booleanPreferencesKey("sound_on_alert")
        val LAST_SCAN_EMAIL = stringPreferencesKey("last_scan_email")
        val BLOCK_SCREENSHOTS = booleanPreferencesKey("block_screenshots")
        val REDACT_LOCK_SCREEN = booleanPreferencesKey("redact_lock_screen")
        val SILENT_DISCREET_MODE = booleanPreferencesKey("silent_discreet_mode")
        val MASK_PHONE_IN_LOGS = booleanPreferencesKey("mask_phone_in_logs")
        val INCLUDE_DETAILS_IN_SMS = booleanPreferencesKey("include_details_in_sms")
        val STRICT_UNKNOWN_APP_WATCH = booleanPreferencesKey("strict_unknown_app_watch")
        val IS_UPGRADE_UNLOCKED = booleanPreferencesKey("is_upgrade_unlocked")
    }

    val settingsFlow: Flow<EmergencySettings> = context.dataGuardDataStore.data.map { prefs ->
        EmergencySettings(
            protectionEnabled = prefs[Keys.PROTECTION_ENABLED] ?: true,
            contactName = prefs[Keys.CONTACT_NAME] ?: "",
            contactPhone = prefs[Keys.CONTACT_PHONE] ?: "",
            contactRelation = prefs[Keys.CONTACT_RELATION] ?: "Family",
            customSmsMessage = prefs[Keys.CUSTOM_SMS]
                ?: "DATASHIELD ALERT: Possible unauthorized access to my personal data detected on {platform}. Please check on me immediately.",
            strikeCount = prefs[Keys.STRIKE_COUNT] ?: 0,
            callCountdownSeconds = prefs[Keys.CALL_COUNTDOWN_SECONDS] ?: 10,
            safeTestMode = prefs[Keys.SAFE_TEST_MODE] ?: false,
            vibrateOnAlert = prefs[Keys.VIBRATE_ON_ALERT] ?: true,
            soundOnAlert = prefs[Keys.SOUND_ON_ALERT] ?: true,
            lastScanEmail = prefs[Keys.LAST_SCAN_EMAIL] ?: "",
            blockScreenshots = prefs[Keys.BLOCK_SCREENSHOTS] ?: false,
            redactLockScreenContent = prefs[Keys.REDACT_LOCK_SCREEN] ?: true,
            silentDiscreetMode = prefs[Keys.SILENT_DISCREET_MODE] ?: false,
            maskPhoneInLogs = prefs[Keys.MASK_PHONE_IN_LOGS] ?: false,
            includeDetailsInSms = prefs[Keys.INCLUDE_DETAILS_IN_SMS] ?: true,
            strictUnknownAppWatch = prefs[Keys.STRICT_UNKNOWN_APP_WATCH] ?: false,
            isUpgradeUnlocked = prefs[Keys.IS_UPGRADE_UNLOCKED] ?: false,
        )
    }

    suspend fun getSettingsOnce(): EmergencySettings = settingsFlow.first()

    suspend fun updateProtectionEnabled(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.PROTECTION_ENABLED] = enabled }
    }

    suspend fun saveEmergencyContact(name: String, phone: String, relation: String) {
        context.dataGuardDataStore.edit { prefs ->
            prefs[Keys.CONTACT_NAME] = name.trim()
            prefs[Keys.CONTACT_PHONE] = phone.trim()
            prefs[Keys.CONTACT_RELATION] = relation.trim().ifEmpty { "Emergency Contact" }
        }
    }

    suspend fun updateCustomSms(template: String) {
        context.dataGuardDataStore.edit { it[Keys.CUSTOM_SMS] = template.trim() }
    }

    suspend fun updateStrikeCount(count: Int) {
        context.dataGuardDataStore.edit { it[Keys.STRIKE_COUNT] = count.coerceIn(0, 3) }
    }

    suspend fun incrementStrikeCount(): Int {
        var nextValue = 1
        context.dataGuardDataStore.edit { prefs ->
            val current = prefs[Keys.STRIKE_COUNT] ?: 0
            nextValue = (current + 1).coerceAtMost(3)
            prefs[Keys.STRIKE_COUNT] = nextValue
        }
        return nextValue
    }

    suspend fun updateCallCountdownSeconds(seconds: Int) {
        context.dataGuardDataStore.edit { it[Keys.CALL_COUNTDOWN_SECONDS] = seconds.coerceIn(0, 30) }
    }

    suspend fun updateSafeTestMode(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.SAFE_TEST_MODE] = enabled }
    }

    suspend fun updateVibrateOnAlert(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.VIBRATE_ON_ALERT] = enabled }
    }

    suspend fun updateSoundOnAlert(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.SOUND_ON_ALERT] = enabled }
    }

    suspend fun updateLastScanEmail(email: String) {
        context.dataGuardDataStore.edit { it[Keys.LAST_SCAN_EMAIL] = email.trim() }
    }

    suspend fun updateBlockScreenshots(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.BLOCK_SCREENSHOTS] = enabled }
    }

    suspend fun updateRedactLockScreenContent(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.REDACT_LOCK_SCREEN] = enabled }
    }

    suspend fun updateSilentDiscreetMode(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.SILENT_DISCREET_MODE] = enabled }
    }

    suspend fun updateMaskPhoneInLogs(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.MASK_PHONE_IN_LOGS] = enabled }
    }

    suspend fun updateIncludeDetailsInSms(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.INCLUDE_DETAILS_IN_SMS] = enabled }
    }

    suspend fun updateStrictUnknownAppWatch(enabled: Boolean) {
        context.dataGuardDataStore.edit { it[Keys.STRICT_UNKNOWN_APP_WATCH] = enabled }
    }

    suspend fun updateUpgradeUnlocked(unlocked: Boolean) {
        context.dataGuardDataStore.edit { prefs ->
            prefs[Keys.IS_UPGRADE_UNLOCKED] = unlocked
            prefs[Keys.STRICT_UNKNOWN_APP_WATCH] = unlocked
        }
    }
}
