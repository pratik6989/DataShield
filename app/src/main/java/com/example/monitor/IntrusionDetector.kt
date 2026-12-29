package com.example.monitor

import com.example.data.AlertSeverity

data class DetectedThreat(
    val keyword: String,
    val severity: AlertSeverity,
    val summary: String,
)

/**
 * Classifies incoming platform notifications for signals of unauthorized access
 * or personal data exposure attempts.
 */
object IntrusionDetector {

    private val criticalKeywords = listOf(
        "unauthorized access",
        "account compromised",
        "data breach",
        "password changed",
        "someone tried to sign in",
        "suspicious activity detected",
        "security breach",
        "unknown device signed in",
        "blocked a sign-in attempt",
        "hijacked",
    )

    private val highKeywords = listOf(
        "new sign-in",
        "new login",
        "unrecognized device",
        "unknown device",
        "login attempt",
        "sign-in attempt",
        "suspicious sign-in",
        "suspicious login",
        "verification code",
        "2-step verification",
        "two-factor",
        "someone else",
        "unusual activity",
        "access request",
        "security alert",
        "critical security",
        "reset your password",
        "device added",
        "new browser",
    )

    private val bankingKeywords = listOf(
        "fraud alert",
        "unusual transaction",
        "blocked transaction",
        "unauthorized payment",
        "pin changed",
        "card used",
    )

    fun analyze(title: String, text: String): DetectedThreat? {
        val combined = "$title $text".lowercase()
        if (combined.isBlank()) return null

        criticalKeywords.firstOrNull { combined.contains(it) }?.let { kw ->
            return DetectedThreat(
                keyword = kw,
                severity = AlertSeverity.CRITICAL,
                summary = "Critical intrusion indicator detected: \"$kw\".",
            )
        }

        bankingKeywords.firstOrNull { combined.contains(it) }?.let { kw ->
            return DetectedThreat(
                keyword = kw,
                severity = AlertSeverity.CRITICAL,
                summary = "Financial security warning detected: \"$kw\".",
            )
        }

        highKeywords.firstOrNull { combined.contains(it) }?.let { kw ->
            return DetectedThreat(
                keyword = kw,
                severity = AlertSeverity.HIGH,
                summary = "Suspicious access alert detected: \"$kw\".",
            )
        }

        return null
    }
}
