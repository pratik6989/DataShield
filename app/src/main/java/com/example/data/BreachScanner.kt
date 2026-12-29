package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Checks public data breach exposure using the free, no-API-key XposedOrNot v1 endpoint.
 */
class BreachScanner {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    suspend fun checkEmail(rawEmail: String): BreachCheckResult = withContext(Dispatchers.IO) {
        val email = rawEmail.trim().lowercase()
        val now = System.currentTimeMillis()
        if (email.isEmpty() || !email.contains("@") || !email.contains(".")) {
            return@withContext BreachCheckResult(
                email = rawEmail,
                breaches = emptyList(),
                checkedAtMillis = now,
                isExposed = false,
                errorMessage = "Enter a valid email address to scan.",
            )
        }

        try {
            val encoded = URLEncoder.encode(email, "UTF-8")
            val request = Request.Builder()
                .url("https://api.xposedornot.com/v1/check-email/$encoded")
                .header("Accept", "application/json")
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.code == 404) {
                    return@withContext BreachCheckResult(
                        email = email,
                        breaches = emptyList(),
                        checkedAtMillis = now,
                        isExposed = false,
                    )
                }
                if (!response.isSuccessful) {
                    return@withContext BreachCheckResult(
                        email = email,
                        breaches = emptyList(),
                        checkedAtMillis = now,
                        isExposed = false,
                        errorMessage = "Breach service returned HTTP ${response.code}. Try again shortly.",
                    )
                }

                val json = JSONObject(body)
                if (json.has("Error") && json.optString("Error").contains("Not found", ignoreCase = true)) {
                    return@withContext BreachCheckResult(
                        email = email,
                        breaches = emptyList(),
                        checkedAtMillis = now,
                        isExposed = false,
                    )
                }

                val parsedBreaches = mutableListOf<String>()
                val breachesArray = json.optJSONArray("breaches")
                if (breachesArray != null && breachesArray.length() > 0) {
                    val first = breachesArray.optJSONArray(0)
                    if (first != null) {
                        for (i in 0 until first.length()) {
                            first.optString(i).takeIf { it.isNotBlank() }?.let { parsedBreaches.add(it) }
                        }
                    } else {
                        for (i in 0 until breachesArray.length()) {
                            breachesArray.optString(i).takeIf { it.isNotBlank() }?.let { parsedBreaches.add(it) }
                        }
                    }
                }

                BreachCheckResult(
                    email = email,
                    breaches = parsedBreaches.distinct(),
                    checkedAtMillis = now,
                    isExposed = parsedBreaches.isNotEmpty(),
                )
            }
        } catch (e: Exception) {
            BreachCheckResult(
                email = email,
                breaches = emptyList(),
                checkedAtMillis = now,
                isExposed = false,
                errorMessage = "Could not reach breach database. Check internet connection.",
            )
        }
    }
}
