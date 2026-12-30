package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.sin

/**
 * Original, zero-asset procedural synthesizer for soothing casual puzzle SFX & ambient music.
 * Generates warm harmonic chimes on background coroutines with zero copyrighted audio files.
 */
class SoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var sfxEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            field = value
            if (!value) stopAmbientMusic() else if (isForeground) startAmbientMusic()
        }

    @Volatile
    private var isForeground: Boolean = true

    private var musicJob: Job? = null

    private val pentatonicHz = doubleArrayOf(
        261.63, 293.66, 329.63, 392.00, 440.00,
        523.25, 587.33, 659.25, 783.99, 880.00, 1046.50
    )

    fun onForeground() {
        isForeground = true
        if (musicEnabled) startAmbientMusic()
    }

    fun onBackground() {
        isForeground = false
        stopAmbientMusic()
    }

    fun playButton() {
        if (!sfxEnabled) return
        playNotes(listOf(Tone(520.0, 0.055, 0.14)))
    }

    fun playSlide() {
        if (!sfxEnabled) return
        playNotes(listOf(Tone(240.0, 0.05, 0.08, endFreq = 310.0)))
    }

    fun playMerge(tileValue: Int) {
        if (!sfxEnabled) return
        val step = (ln(tileValue.coerceAtLeast(2).toDouble()) / ln(2.0)).toInt() - 1
        val freq = pentatonicHz[step.coerceIn(0, pentatonicHz.lastIndex)]
        playNotes(
            listOf(
                Tone(freq, 0.16, 0.22),
                Tone(freq * 1.5, 0.14, 0.08, delaySec = 0.025)
            )
        )
    }

    fun playBooster() {
        if (!sfxEnabled) return
        playNotes(
            listOf(
                Tone(523.25, 0.11, 0.16, delaySec = 0.0),
                Tone(659.25, 0.11, 0.16, delaySec = 0.06),
                Tone(783.99, 0.18, 0.18, delaySec = 0.12)
            )
        )
    }

    fun playReward() {
        if (!sfxEnabled) return
        playNotes(
            listOf(
                Tone(659.25, 0.12, 0.18, delaySec = 0.0),
                Tone(987.77, 0.24, 0.20, delaySec = 0.08)
            )
        )
    }

    fun playVictory() {
        if (!sfxEnabled) return
        playNotes(
            listOf(
                Tone(523.25, 0.16, 0.22, delaySec = 0.0),
                Tone(659.25, 0.16, 0.22, delaySec = 0.11),
                Tone(783.99, 0.16, 0.22, delaySec = 0.22),
                Tone(1046.50, 0.36, 0.24, delaySec = 0.33)
            )
        )
    }

    fun playGameOver() {
        if (!sfxEnabled) return
        playNotes(
            listOf(
                Tone(392.00, 0.18, 0.16, delaySec = 0.0),
                Tone(329.63, 0.18, 0.15, delaySec = 0.14),
                Tone(261.63, 0.32, 0.15, delaySec = 0.28)
            )
        )
    }

    private fun startAmbientMusic() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            val chords = listOf(
                doubleArrayOf(196.00, 246.94, 293.66), // G major calm pad
                doubleArrayOf(174.61, 220.00, 261.63), // F major
                doubleArrayOf(164.81, 196.00, 246.94), // E minor
                doubleArrayOf(130.81, 196.00, 246.94)  // Cmaj7
            )
            var idx = 0
            while (isActive && musicEnabled && isForeground) {
                val chord = chords[idx % chords.size]
                idx++
                playAmbientChord(chord, durationSec = 2.6, volume = 0.028)
                delay(2800L)
            }
        }
    }

    private fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun playAmbientChord(freqs: DoubleArray, durationSec: Double, volume: Double) {
        val numSamples = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val env = sin(PI * (i.toDouble() / numSamples)).coerceAtLeast(0.0)
            var sample = 0.0
            for (f in freqs) {
                sample += sin(2.0 * PI * f * t)
            }
            sample = (sample / freqs.size) * env * volume
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(buffer)
    }

    private data class Tone(
        val freq: Double,
        val durationSec: Double,
        val volume: Double,
        val delaySec: Double = 0.0,
        val endFreq: Double = freq
    )

    private fun playNotes(tones: List<Tone>) {
        scope.launch {
            val totalSec = tones.maxOfOrNull { it.delaySec + it.durationSec } ?: return@launch
            val totalSamples = (sampleRate * totalSec).toInt().coerceAtLeast(1)
            val mix = DoubleArray(totalSamples)

            for (tone in tones) {
                val startIdx = (tone.delaySec * sampleRate).toInt()
                val len = (tone.durationSec * sampleRate).toInt().coerceAtLeast(1)
                var phase = 0.0
                for (j in 0 until len) {
                    val outIdx = startIdx + j
                    if (outIdx >= totalSamples) break
                    val progress = j.toDouble() / len
                    val f = tone.freq + (tone.endFreq - tone.freq) * progress
                    phase += 2.0 * PI * f / sampleRate
                    val attack = (j.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
                    val decay = exp(-progress * 4.2)
                    val wave = 0.78 * sin(phase) + 0.22 * sin(2.0 * phase)
                    mix[outIdx] += wave * attack * decay * tone.volume
                }
            }

            val pcm = ShortArray(totalSamples) { idx ->
                (mix[idx].coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }
            writePcm(pcm)
        }
    }

    private fun writePcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        runCatching {
            val byteSize = pcm.size * 2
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
                .setBufferSizeInBytes(maxOf(byteSize, AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size.toDouble() / sampleRate) * 1000).toLong() + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }
    }

    fun release() {
        stopAmbientMusic()
        scope.cancel()
    }
}
