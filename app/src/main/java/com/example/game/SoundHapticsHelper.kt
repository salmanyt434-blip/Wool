package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.HapticFeedbackConstants
import android.view.View
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundHapticsHelper {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun playSpoolPick(view: View?, soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            view?.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (soundEnabled) {
            playTone(freqHz = 520.0, durationMs = 55, gain = 0.22)
        }
    }

    fun playStitchTick(soundEnabled: Boolean) {
        if (soundEnabled) {
            playTone(freqHz = 740.0, durationMs = 24, gain = 0.10)
        }
    }

    fun playSpoolComplete(view: View?, soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            view?.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
        }
        if (soundEnabled) {
            scope.launch {
                playToneBlocking(659.25, 65, 0.22)
                playToneBlocking(880.0, 95, 0.25)
            }
        }
    }

    fun playLevelWin(view: View?, soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            view?.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        if (soundEnabled) {
            scope.launch {
                playToneBlocking(523.25, 80, 0.24)
                playToneBlocking(659.25, 80, 0.24)
                playToneBlocking(783.99, 90, 0.25)
                playToneBlocking(1046.5, 180, 0.28)
            }
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, gain: Double) {
        scope.launch {
            playToneBlocking(freqHz, durationMs, gain)
        }
    }

    private fun playToneBlocking(freqHz: Double, durationMs: Int, gain: Double) {
        runCatching {
            val sampleRate = 22050
            val numSamples = (sampleRate * durationMs) / 1000
            val samples = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-5.0 * i / numSamples)
                val wave = sin(2.0 * PI * freqHz * t) * env * gain
                samples[i] = (wave * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
            track.release()
        }
    }
}
