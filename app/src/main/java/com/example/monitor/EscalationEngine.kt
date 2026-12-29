package com.example.monitor

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AlertSeverity
import com.example.data.AlertSource
import com.example.data.DataGuardRepository
import com.example.data.EmergencySettings
import com.example.data.EscalationAction
import com.example.data.IncidentEntity
import com.example.data.PendingCallEscalation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EscalationOutcome(
    val incidentId: Long,
    val strikeNumber: Int,
    val action: EscalationAction,
    val deliveryStatus: String,
    val message: String,
    val triggeredCallCountdown: Boolean = false,
)

/**
 * Core 3-strike emergency escalation engine:
 * - Strike 1: Sends Warning SMS #1 to the emergency contact.
 * - Strike 2: Sends Warning SMS #2 (Urgent) to the emergency contact.
 * - Strike 3: Triggers automatic voice call to the emergency contact.
 */
class EscalationEngine(
    private val context: Context,
    private val repository: DataGuardRepository,
) {
    private val _pendingCall = MutableStateFlow<PendingCallEscalation?>(null)
    val pendingCall: StateFlow<PendingCallEscalation?> = _pendingCall.asStateFlow()

    private val alertSoundPlayer = AlertSoundPlayer(context.applicationContext)

    fun stopAlertSound() {
        alertSoundPlayer.stop()
    }

    companion object {
        const val CHANNEL_INTRUSION = "dataguard_intrusion_alerts"
        const val CHANNEL_ESCALATION = "dataguard_escalation_alerts"
        private const val NOTIFICATION_ID_BASE = 4100
    }

    fun ensureNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val intrusionChannel = NotificationChannel(
                CHANNEL_INTRUSION,
                context.getString(R.string.channel_intrusion_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.channel_intrusion_desc)
                enableVibration(true)
            }
            val escalationChannel = NotificationChannel(
                CHANNEL_ESCALATION,
                context.getString(R.string.channel_escalation_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.channel_escalation_desc)
                enableVibration(true)
            }
            manager.createNotificationChannel(intrusionChannel)
            manager.createNotificationChannel(escalationChannel)
        }
    }

    suspend fun handleIntrusion(
        platform: String,
        title: String,
        detail: String,
        severity: AlertSeverity,
        source: AlertSource,
        forceImmediateCallOnStrike3: Boolean = false,
    ): EscalationOutcome {
        val settings = repository.settingsRepository.getSettingsOnce()
        val strike = repository.settingsRepository.incrementStrikeCount()
        val now = System.currentTimeMillis()
        repository.touchAccountAlert(platform, now)

        val formattedSms = buildSmsBody(settings, platform, detail, strike)

        return when (strike) {
            1 -> {
                val dispatch = dispatchSms(settings, formattedSms)
                val id = repository.logIncident(
                    IncidentEntity(
                        platform = platform,
                        title = title,
                        detail = detail,
                        severity = severity.name,
                        source = source.name,
                        strikeNumber = 1,
                        actionTaken = EscalationAction.SMS_1.name,
                        deliveryStatus = dispatch.second,
                        timestampMillis = now,
                    )
                )
                postAlertNotification(
                    id = NOTIFICATION_ID_BASE + 1,
                    channelId = CHANNEL_INTRUSION,
                    title = "Warning 1/3: $platform",
                    body = "Possible unauthorized access. ${dispatch.second}",
                    redactLockScreen = settings.redactLockScreenContent,
                    silent = settings.silentDiscreetMode,
                )
                if (settings.vibrateOnAlert && !settings.silentDiscreetMode) triggerVibration(strong = false)
                EscalationOutcome(
                    incidentId = id,
                    strikeNumber = 1,
                    action = EscalationAction.SMS_1,
                    deliveryStatus = dispatch.second,
                    message = "Strike 1/3 — Warning SMS #1: ${dispatch.second}",
                )
            }

            2 -> {
                val dispatch = dispatchSms(settings, formattedSms)
                val id = repository.logIncident(
                    IncidentEntity(
                        platform = platform,
                        title = title,
                        detail = detail,
                        severity = AlertSeverity.HIGH.name,
                        source = source.name,
                        strikeNumber = 2,
                        actionTaken = EscalationAction.SMS_2.name,
                        deliveryStatus = dispatch.second,
                        timestampMillis = now,
                    )
                )
                postAlertNotification(
                    id = NOTIFICATION_ID_BASE + 2,
                    channelId = CHANNEL_ESCALATION,
                    title = "Urgent Warning 2/3: $platform",
                    body = "Next intrusion will auto-call your emergency contact. ${dispatch.second}",
                    redactLockScreen = settings.redactLockScreenContent,
                    silent = settings.silentDiscreetMode,
                )
                if (settings.vibrateOnAlert && !settings.silentDiscreetMode) triggerVibration(strong = true)
                EscalationOutcome(
                    incidentId = id,
                    strikeNumber = 2,
                    action = EscalationAction.SMS_2,
                    deliveryStatus = dispatch.second,
                    message = "Strike 2/3 — Warning SMS #2: ${dispatch.second}",
                )
            }

            else -> {
                val id = repository.logIncident(
                    IncidentEntity(
                        platform = platform,
                        title = title,
                        detail = detail,
                        severity = AlertSeverity.CRITICAL.name,
                        source = source.name,
                        strikeNumber = 3,
                        actionTaken = EscalationAction.AUTO_CALL.name,
                        deliveryStatus = "Countdown Active",
                        timestampMillis = now,
                    )
                )
                postAlertNotification(
                    id = NOTIFICATION_ID_BASE + 3,
                    channelId = CHANNEL_ESCALATION,
                    title = "CRITICAL 3/3: Auto-Calling Contact",
                    body = "3rd intrusion detected on $platform. Initiating emergency call.",
                    redactLockScreen = settings.redactLockScreenContent,
                    silent = settings.silentDiscreetMode,
                )
                if (settings.vibrateOnAlert && !settings.silentDiscreetMode) triggerVibration(strong = true)

                val shouldPlaySound = settings.soundOnAlert && !settings.silentDiscreetMode

                if (forceImmediateCallOnStrike3 || settings.callCountdownSeconds == 0) {
                    if (shouldPlaySound) {
                        alertSoundPlayer.playShortWarningBeep()
                        delay(480L)
                    }
                    val callResult = executeEmergencyCall(id)
                    EscalationOutcome(
                        incidentId = id,
                        strikeNumber = 3,
                        action = callResult.first,
                        deliveryStatus = callResult.second,
                        message = "Strike 3/3 — ${callResult.second}",
                        triggeredCallCountdown = false,
                    )
                } else {
                    if (shouldPlaySound) alertSoundPlayer.startAlarm()
                    _pendingCall.value = PendingCallEscalation(
                        incidentId = id,
                        platform = platform,
                        reason = title,
                        contactName = settings.contactName.ifBlank { "Emergency Contact" },
                        contactPhone = settings.displayPhone(settings.contactPhone),
                        totalSeconds = settings.callCountdownSeconds,
                        remainingSeconds = settings.callCountdownSeconds,
                    )
                    EscalationOutcome(
                        incidentId = id,
                        strikeNumber = 3,
                        action = EscalationAction.AUTO_CALL,
                        deliveryStatus = "Calling in ${settings.callCountdownSeconds}s",
                        message = if (shouldPlaySound) {
                            "Strike 3/3 — Alert sound playing, calling in ${settings.callCountdownSeconds}s"
                        } else {
                            "Strike 3/3 — Emergency call starting in ${settings.callCountdownSeconds}s"
                        },
                        triggeredCallCountdown = true,
                    )
                }
            }
        }
    }

    fun tickCountdown() {
        val current = _pendingCall.value ?: return
        if (current.remainingSeconds > 0) {
            _pendingCall.value = current.copy(remainingSeconds = current.remainingSeconds - 1)
        }
    }

    suspend fun cancelPendingCall() {
        alertSoundPlayer.stop()
        val current = _pendingCall.value ?: return
        _pendingCall.value = null
        repository.updateIncidentDispatch(
            current.incidentId,
            EscalationAction.LOGGED_ONLY,
            "Cancelled by User (Safe)",
        )
    }

    suspend fun executeEmergencyCall(incidentIdOverride: Long? = null): Pair<EscalationAction, String> {
        alertSoundPlayer.stop()
        val pending = _pendingCall.value
        val targetIncidentId = incidentIdOverride ?: pending?.incidentId
        _pendingCall.value = null

        val settings = repository.settingsRepository.getSettingsOnce()
        val phone = settings.contactPhone.trim()

        val result: Pair<EscalationAction, String> = when {
            phone.isEmpty() -> {
                EscalationAction.LOGGED_ONLY to "No emergency phone saved"
            }

            settings.safeTestMode -> {
                EscalationAction.AUTO_CALL to "Simulated Call (Test Mode) to ${settings.displayPhone(phone)}"
            }

            ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
                PackageManager.PERMISSION_GRANTED -> {
                try {
                    val callIntent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$phone")).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(callIntent)
                    EscalationAction.AUTO_CALL to "Auto-Call Placed to ${settings.displayPhone(phone)}"
                } catch (e: Exception) {
                    openDialerFallback(phone)
                }
            }

            else -> {
                openDialerFallback(phone)
            }
        }

        if (targetIncidentId != null) {
            repository.updateIncidentDispatch(targetIncidentId, result.first, result.second)
        }
        return result
    }

    private fun openDialerFallback(phone: String): Pair<EscalationAction, String> {
        return try {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(dialIntent)
            EscalationAction.DIALER_OPENED to "Dialer Opened (Grant Call Permission for auto-call)"
        } catch (e: Exception) {
            EscalationAction.LOGGED_ONLY to "Unable to open dialer on this device"
        }
    }

    private fun dispatchSms(settings: EmergencySettings, body: String): Pair<Boolean, String> {
        val phone = settings.contactPhone.trim()
        if (phone.isEmpty()) {
            return false to "No emergency contact set"
        }
        val displayed = settings.displayPhone(phone)
        if (settings.safeTestMode) {
            return true to "Simulated SMS (Test Mode) to $displayed"
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.SEND_SMS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            return false to "SMS permission required"
        }

        return try {
            val smsManager: SmsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            val parts = smsManager.divideMessage(body)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(phone, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(phone, null, body, null, null)
            }
            true to "Sent to $displayed"
        } catch (e: Exception) {
            false to "SMS dispatch unavailable (${e.localizedMessage ?: "no cellular"})"
        }
    }

    private fun buildSmsBody(
        settings: EmergencySettings,
        platform: String,
        detail: String,
        strike: Int,
    ): String {
        val base = settings.customSmsMessage.replace("{platform}", platform)
        val prefix = if (strike == 1) "[WARNING 1/2]" else "[URGENT WARNING 2/2]"
        if (!settings.includeDetailsInSms) {
            return "$prefix $base"
        }
        val trimmedDetail = detail.take(90)
        return "$prefix $base Detail: $trimmedDetail"
    }

    @SuppressLint("MissingPermission")
    private fun postAlertNotification(
        id: Int,
        channelId: String,
        title: String,
        body: String,
        redactLockScreen: Boolean = true,
        silent: Boolean = false,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val publicNotification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("DataShield Alert")
            .setContentText("Unlock device to review a privacy notice.")
            .build()

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(if (silent) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSilent(silent)
            .setVisibility(
                if (redactLockScreen) NotificationCompat.VISIBILITY_PRIVATE
                else NotificationCompat.VISIBILITY_PUBLIC
            )
            .setPublicVersion(publicNotification)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked mid-flight
        }
    }

    private fun triggerVibration(strong: Boolean) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = if (strong) longArrayOf(0, 220, 120, 260, 120, 320) else longArrayOf(0, 180, 100, 180)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (strong) 500L else 250L)
            }
        } catch (_: Exception) {
            // Ignore on devices without vibrator
        }
    }
}
