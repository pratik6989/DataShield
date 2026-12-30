package com.example.monitor

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.DataGuardApp
import com.example.data.AlertSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Watches real incoming security alerts from monitored online platforms and
 * routes detected unauthorized-access warnings into the 3-strike EscalationEngine.
 */
class IntrusionNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var lastSignature = ""
    private var lastTriggerTime = 0L

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val posted = sbn ?: return
        val pkg = posted.packageName ?: return
        if (pkg == packageName) return

        val extras = posted.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()

        val threat = IntrusionDetector.analyze(title, text) ?: return

        // Deduplicate rapid repeated notifications from the same platform
        val signature = "$pkg|${title.take(40)}|${threat.keyword}"
        val now = System.currentTimeMillis()
        if (signature == lastSignature && (now - lastTriggerTime) < 15_000L) {
            return
        }

        val app = applicationContext as? DataGuardApp ?: return
        scope.launch {
            val settings = app.container.repository.settingsRepository.getSettingsOnce()
            if (!settings.protectionEnabled) return@launch

            val enabledPlatforms = app.container.repository.getEnabledAccounts()
            val matchedPlatform = enabledPlatforms.firstOrNull {
                it.packageName.isNotBlank() && it.packageName.equals(pkg, ignoreCase = true)
            }
            val bankingMatch = enabledPlatforms.firstOrNull {
                it.packageName.isBlank() && it.category.equals("Finance", ignoreCase = true) &&
                    (pkg.contains("bank", ignoreCase = true) || pkg.contains("pay", ignoreCase = true) || pkg.contains("wallet", ignoreCase = true))
            }

            val strictAllApps = settings.isUpgradeUnlocked && settings.strictUnknownAppWatch
            val matchedKnown = matchedPlatform != null || bankingMatch != null
            if (!matchedKnown && !strictAllApps && threat.severity != com.example.data.AlertSeverity.CRITICAL) {
                return@launch
            }

            val platformLabel = matchedPlatform?.platformName
                ?: bankingMatch?.platformName
                ?: resolveReadableAppName(pkg)

            lastSignature = signature
            lastTriggerTime = now

            app.container.escalationEngine.handleIntrusion(
                platform = platformLabel,
                title = title.ifBlank { "Suspicious Security Alert" },
                detail = text.ifBlank { threat.summary },
                severity = threat.severity,
                source = AlertSource.NOTIFICATION,
            )
        }
    }

    private fun resolveReadableAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: Exception) {
            packageName.substringAfterLast(".").replaceFirstChar { it.uppercase() }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
