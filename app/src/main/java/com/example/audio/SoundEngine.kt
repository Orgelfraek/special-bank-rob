package com.example.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class SoundEngine {
    private val scope = CoroutineScope(Dispatchers.Default)
    private var musicJob: Job? = null
    private var isMusicOn = false
    private val sampleRate = 22050

    fun toggleMusic(enabled: Boolean) {
        isMusicOn = enabled
        if (enabled) {
            if (musicJob == null || musicJob?.isActive == false) {
                startMusicLoop()
            }
        } else {
            musicJob?.cancel()
            musicJob = null
        }
    }

    fun isMusicEnabled(): Boolean = isMusicOn

    private fun startMusicLoop() {
        musicJob = scope.launch {
            Log.d("SoundEngine", "Starting Heist Suspense Soundtrack Loop...")
            var beatCount = 0
            while (isActive && isMusicOn) {
                try {
                    // Procedural sound synth generator for Heist / Casino Suspense
                    // Alternates between A1 (55Hz) heart, G1 (49Hz), or C2 (65Hz) for dramatic effect
                    val hz = when (beatCount % 8) {
                        0, 1 -> 55.0  // Key note
                        2, 3 -> 48.99 // Low Tension
                        4, 5 -> 65.41 // High Tension
                        else -> 55.0
                    }
                    
                    // Beat rhythm generator
                    // First beat is a deep sub pulse, second is a quiet double-pulse, fourth has a little noise snip
                    if (beatCount % 2 == 0) {
                        playPulse(hz, durationMs = 120, volume = 0.2f)
                    } else {
                        playPulse(hz * 1.5, durationMs = 60, volume = 0.1f)
                    }
                    
                    // Soft high hat click on odd beats
                    if (beatCount % 4 == 2) {
                        delay(200)
                        playWhiteNoise(durationMs = 15, volume = 0.05f)
                        delay(200)
                    } else {
                        delay(400)
                    }
                    
                    beatCount++
                } catch (e: Exception) {
                    Log.e("SoundEngine", "Music synth error: ${e.message}")
                    delay(1000)
                }
            }
        }
    }

    fun playBeep(frequency: Float, durationMs: Int, volume: Float = 0.5f) {
        scope.launch {
            try {
                val numSamples = (durationMs * sampleRate) / 1000
                val samples = DoubleArray(numSamples)
                val buffer = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    samples[i] = sin(2 * Math.PI * i / (sampleRate / frequency))
                    buffer[i] = (samples[i] * 32767 * volume).toInt().toShort()
                }
                val audioTrack = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    buffer.size * 2,
                    AudioTrack.MODE_STATIC
                )
                audioTrack.write(buffer, 0, buffer.size)
                audioTrack.play()
                // Auto release
                delay(durationMs + 100L)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                Log.e("SoundEngine", "Error playing beep: ${e.message}")
            }
        }
    }

    fun playPulse(frequency: Double, durationMs: Int, volume: Float = 0.3f) {
        try {
            val numSamples = (durationMs * sampleRate) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                // Sine wave pulse with exponential decay envelope
                val envelope = 1.0 - (i.toDouble() / numSamples)
                val t = i.toDouble() / sampleRate
                val sample = sin(2 * Math.PI * frequency * t) * envelope
                buffer[i] = (sample * 32767 * volume).toInt().toShort()
            }
            val audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                buffer.size * 2,
                AudioTrack.MODE_STATIC
            )
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            // Release is asynchronous
            scope.launch {
                delay(durationMs + 150L)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (ignored: Exception) {}
            }
        } catch (e: Exception) {
            Log.e("SoundEngine", "Error playing pulse: ${e.message}")
        }
    }

    fun playWhiteNoise(durationMs: Int, volume: Float = 0.3f) {
        try {
            val numSamples = (durationMs * sampleRate) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val sample = java.util.Random().nextFloat() * 2.0f - 1.0f
                val envelope = 1.0f - (i.toFloat() / numSamples)
                buffer[i] = (sample * 32767 * volume * envelope).toInt().toShort()
            }
            val audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                buffer.size * 2,
                AudioTrack.MODE_STATIC
            )
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            scope.launch {
                delay(durationMs + 150L)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (ignored: Exception) {}
            }
        } catch (e: Exception) {
            Log.e("SoundEngine", "Error playing white noise: ${e.message}")
        }
    }

    fun playHeistClick() {
        playBeep(880f, 60, 0.4f)
    }

    fun playAlarmAlert() {
        scope.launch {
            for (i in 0..2) {
                playPulse(800.0, 150, 0.6f)
                delay(200)
                playPulse(600.0, 150, 0.6f)
                delay(200)
            }
        }
    }

    fun playEngineRev() {
        scope.launch {
            for (i in 0..4) {
                val f = 100.0 + (i * 80.0)
                playPulse(f, 80, 0.4f)
                delay(50)
            }
        }
    }

    fun playSlotSpin(reelIndex: Int) {
        val baseFreq = 300f + (reelIndex * 150f)
        playBeep(baseFreq, 100, 0.4f)
    }

    fun playSlotWin() {
        scope.launch {
            val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f) // C-E-G-C major
            for (n in notes) {
                playBeep(n, 120, 0.6f)
                delay(120)
            }
        }
    }

    fun playSlotLose() {
        scope.launch {
            playBeep(220f, 200, 0.5f)
            delay(150)
            playBeep(147f, 300, 0.5f)
        }
    }
}
