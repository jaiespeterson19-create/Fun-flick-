package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

class AudioPlayerController(private val context: Context) {
    private var isMuted = false
    private var isPlaying = false
    private var audioJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun isMuted(): Boolean = isMuted

    fun startPlayback(tuneStyle: String) {
        isPlaying = true
        if (audioJob?.isActive == true) return

        audioJob = scope.launch {
            // Melodic pitch sequences for different vibes
            val melody = when (tuneStyle) {
                "dance" -> listOf(440.0, 554.37, 659.25, 554.37, 440.0, 493.88, 659.25, 493.88) // A major synth
                "cooking" -> listOf(329.63, 392.00, 440.0, 523.25, 493.88, 440.0, 392.00, 329.63) // Chill lo-fi
                "synthwave" -> listOf(220.0, 261.63, 329.63, 392.0, 329.63, 261.63, 196.0, 220.0) // Deep bass retro
                else -> listOf(261.63, 329.63, 392.00, 523.25, 392.00, 329.63, 293.66, 349.23) // Upbeat groove
            }

            val sampleRate = 22050
            val noteDurationMs = 280
            val numSamples = (sampleRate * (noteDurationMs / 1000.0)).toInt()

            var audioTrack: AudioTrack? = null
            try {
                val minBufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufferSize.coerceAtLeast(numSamples * 2))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack.play()

                var noteIndex = 0
                while (isActive && isPlaying) {
                    if (isMuted) {
                        delay(250)
                        continue
                    }

                    val freq = melody[noteIndex % melody.size]
                    noteIndex++

                    val buffer = ShortArray(numSamples)
                    val attackSamples = (sampleRate * 0.02).toInt()
                    val decaySamples = (sampleRate * 0.08).toInt()

                    for (i in 0 until numSamples) {
                        val t = 2.0 * Math.PI * i / (sampleRate / freq)
                        // Warm synth harmonic
                        val sampleVal = 0.7 * sin(t) + 0.25 * sin(2.0 * t) + 0.1 * sin(3.0 * t)

                        // ADSR envelope
                        val envelope = when {
                            i < attackSamples -> i.toDouble() / attackSamples
                            i > numSamples - decaySamples -> (numSamples - i).toDouble() / decaySamples
                            else -> 0.85
                        }

                        buffer[i] = (sampleVal * envelope * 4500.0).toInt().toShort()
                    }

                    audioTrack.write(buffer, 0, buffer.size)
                    delay((noteDurationMs * 0.85).toLong())
                }
            } catch (e: Exception) {
                // Audio fallback gracefully handled
            } finally {
                try {
                    audioTrack?.stop()
                    audioTrack?.release()
                } catch (e: Exception) {}
            }
        }
    }

    fun pausePlayback() {
        isPlaying = false
        audioJob?.cancel()
        audioJob = null
    }

    fun stop() {
        pausePlayback()
    }
}
