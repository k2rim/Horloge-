package com.example.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object HapticAndToneHelper {

    fun performClickHaptic(context: Context, enabled: Boolean) {
        if (!enabled) return
        val vibrator = getVibrator(context) ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(18L)
            }
        }
    }

    fun playTimerFinishedAlert(context: Context, hapticEnabled: Boolean) {
        if (hapticEnabled) {
            val vibrator = getVibrator(context)
            runCatching {
                if (vibrator != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val timings = longArrayOf(0L, 280L, 140L, 280L, 140L, 420L)
                    val amplitudes = intArrayOf(0, 220, 0, 220, 0, 255)
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else if (vibrator != null) {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(longArrayOf(0L, 280L, 140L, 280L), -1)
                }
            }
        }
        runCatching {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 75)
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 550)
        }
    }

    private fun getVibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            mgr?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
