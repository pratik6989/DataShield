package com.example.monitor

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Plays an audible alarm sound on the device right before the 3rd-strike
 * automatic emergency call is placed, and stops cleanly when cancelled or called.
 */
class AlertSoundPlayer(private val context: Context) {

    private var activeRingtone: Ringtone? = null
    private var toneGenerator: ToneGenerator? = null
    private var beepLoopJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main.immediate)

    fun startAlarm() {
        stop()
        val startedRingtone = tryPlayRingtoneLoop()
        if (!startedRingtone) {
            startToneFallbackLoop()
        }
    }

    fun playShortWarningBeep() {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_ALARM, 90)
            tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 450)
            scope.launch {
                delay(520L)
                runCatching { tg.release() }
            }
        } catch (_: Exception) {
            // Audio hardware unavailable
        }
    }

    fun stop() {
        beepLoopJob?.cancel()
        beepLoopJob = null

        runCatching {
            activeRingtone?.let { rt ->
                if (rt.isPlaying) rt.stop()
            }
        }
        activeRingtone = null

        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    private fun tryPlayRingtoneLoop(): Boolean {
        return try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return false

            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return false
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone.isLooping = true
            }
            ringtone.play()
            activeRingtone = ringtone

            // On API < 28, keep re-triggering if playback finishes during the countdown
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                beepLoopJob = scope.launch {
                    while (isActive) {
                        delay(1_200L)
                        if (activeRingtone?.isPlaying == false) {
                            runCatching { activeRingtone?.play() }
                        }
                    }
                }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun startToneFallbackLoop() {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_ALARM, 90)
            toneGenerator = tg
            beepLoopJob = scope.launch {
                while (isActive) {
                    runCatching { tg.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 420) }
                    delay(850L)
                }
            }
        } catch (_: Exception) {
            // Device has no audio output available
        }
    }
}
