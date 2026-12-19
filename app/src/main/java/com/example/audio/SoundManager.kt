package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (value) startAmbientMusic() else stopAmbientMusic()
        }

    @Volatile
    var vibrationEnabled: Boolean = true

    private var lastBounceTimeMs = 0L

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun playClick() {
        if (sfxEnabled) playTone(620f, 820f, 45, 0.16f)
        vibrate(12L)
    }

    fun playBounce(intensity: Float) {
        val now = System.currentTimeMillis()
        if (now - lastBounceTimeMs < 75L) return
        lastBounceTimeMs = now
        if (sfxEnabled) {
            val baseFreq = 180f + intensity * 140f
            playTone(baseFreq, baseFreq * 0.65f, 55, (0.12f + intensity * 0.14f).coerceAtMost(0.28f))
        }
        if (intensity > 0.65f) vibrate(18L)
    }

    fun playCoin() {
        if (sfxEnabled) {
            scope.launch {
                playToneBlocking(880f, 1175f, 65, 0.22f)
                playToneBlocking(1318f, 1568f, 95, 0.20f)
            }
        }
        vibrate(20L)
    }

    fun playTimeBonus() {
        if (sfxEnabled) {
            scope.launch {
                playToneBlocking(659f, 880f, 70, 0.22f)
                playToneBlocking(1046f, 1318f, 110, 0.20f)
            }
        }
        vibrate(24L)
    }

    fun playTeleport() {
        if (sfxEnabled) {
            playTone(420f, 1480f, 170, 0.22f)
        }
        vibrate(32L)
    }

    fun playUnlock() {
        if (sfxEnabled) {
            scope.launch {
                playToneBlocking(523f, 659f, 85, 0.22f)
                playToneBlocking(784f, 1046f, 140, 0.24f)
            }
        }
        vibrate(35L)
    }

    fun playVictory() {
        if (sfxEnabled) {
            scope.launch {
                playToneBlocking(523f, 523f, 90, 0.25f)
                playToneBlocking(659f, 659f, 90, 0.25f)
                playToneBlocking(784f, 784f, 95, 0.26f)
                playToneBlocking(1046f, 1175f, 220, 0.28f)
            }
        }
        vibrate(60L)
    }

    fun playGameOver() {
        if (sfxEnabled) {
            scope.launch {
                playToneBlocking(392f, 294f, 130, 0.26f)
                playToneBlocking(262f, 147f, 240, 0.26f)
            }
        }
        vibrate(85L)
    }

    fun startAmbientMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return
        val arpNotes = listOf(130.8f, 164.8f, 196.0f, 246.9f, 196.0f, 164.8f, 146.8f, 196.0f)
        musicJob = scope.launch {
            var idx = 0
            while (isActive && musicEnabled) {
                val freq = arpNotes[idx % arpNotes.size]
                playToneBlocking(freq, freq * 1.005f, 280, 0.032f)
                delay(240L)
                idx++
            }
        }
    }

    fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun vibrate(ms: Long) {
        if (!vibrationEnabled) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        }
    }

    private fun playTone(startFreq: Float, endFreq: Float, durationMs: Int, volume: Float) {
        scope.launch {
            playToneBlocking(startFreq, endFreq, durationMs, volume)
        }
    }

    private fun playToneBlocking(startFreq: Float, endFreq: Float, durationMs: Int, volume: Float) {
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * (durationMs / 1000f)).toInt().coerceAtLeast(128)
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val progress = i.toFloat() / count
                val freq = startFreq + (endFreq - startFreq) * progress
                val envelope = when {
                    progress < 0.08f -> progress / 0.08f
                    progress > 0.72f -> (1f - progress) / 0.28f
                    else -> 1f
                }.coerceIn(0f, 1f)
                phase += (2.0 * PI * freq) / sampleRate
                samples[i] = (sin(phase) * envelope * volume * Short.MAX_VALUE).toInt().toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 18L)
            track.release()
        }
    }

    fun release() {
        stopAmbientMusic()
    }
}
