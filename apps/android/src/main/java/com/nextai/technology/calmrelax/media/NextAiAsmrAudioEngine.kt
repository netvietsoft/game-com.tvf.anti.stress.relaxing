package com.nextai.technology.calmrelax.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Low-latency PCM AudioTrack ASMR Synthesizer & WAV/BANK Asset Player.
 * Implements pitch modulation in [0.94f, 1.08f], asset-packed PCM16 WAV playback, and harmonic synthesis.
 */
class NextAiAsmrAudioEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun computeRandomPitchMultiplier(randomFloat: Float = Random.nextFloat()): Float {
        val clamped = randomFloat.coerceIn(0f, 1f)
        return 0.94f + clamped * (1.08f - 0.94f)
    }

    @Suppress("DEPRECATION")
    fun triggerHapticPulse(durationMs: Long = 18L) {
        try {
            val vib = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vib.vibrate(durationMs)
            }
        } catch (_: Exception) {
        }
    }

    fun playToyAssetSound(
        wavAssetPath: String,
        fallbackFreqHz: Float = 280f,
        soundEnabled: Boolean = true,
        hapticEnabled: Boolean = true
    ) {
        if (hapticEnabled) triggerHapticPulse(16L)
        if (!soundEnabled) return
        val pitch = computeRandomPitchMultiplier()
        scope.launch {
            try {
                val bytes = context.assets.open(wavAssetPath).use { it.readBytes() }
                if (bytes.size > 44) {
                    val pcmPayloadSize = bytes.size - 44
                    val targetPlaySize = pcmPayloadSize.coerceAtMost(44100) // cap to ~0.5s for snappy ASMR response
                    val sampleRate = (44100 * pitch).toInt().coerceIn(16000, 48000)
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
                        .setBufferSizeInBytes(targetPlaySize)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()
                    track.write(bytes, 44, targetPlaySize)
                    track.play()
                    Thread.sleep(320L)
                    track.release()
                    return@launch
                }
            } catch (_: Exception) {
            }
            playAsmrPop(fallbackFreqHz, soundEnabled = true, hapticEnabled = false)
        }
    }

    fun playAsmrPop(baseFreqHz: Float = 240f, soundEnabled: Boolean = true, hapticEnabled: Boolean = true) {
        if (hapticEnabled) triggerHapticPulse(18L)
        if (!soundEnabled) return
        val pitch = computeRandomPitchMultiplier()
        playSynthesizedToneAsync(
            startFreq = baseFreqHz * pitch,
            endFreq = baseFreqHz * pitch * 0.55f,
            durationSec = 0.09f,
            decayRate = 24f
        )
    }

    fun playSoapCrunch(soundEnabled: Boolean = true, hapticEnabled: Boolean = true) {
        if (hapticEnabled) triggerHapticPulse(10L)
        if (!soundEnabled) return
        val pitch = computeRandomPitchMultiplier()
        playSynthesizedToneAsync(
            startFreq = 580f * pitch,
            endFreq = 320f * pitch,
            durationSec = 0.06f,
            decayRate = 32f,
            noiseMix = 0.45f
        )
    }

    fun playKalimbaNote(freqHz: Float, soundEnabled: Boolean = true, hapticEnabled: Boolean = true) {
        if (hapticEnabled) triggerHapticPulse(22L)
        if (!soundEnabled) return
        playSynthesizedToneAsync(
            startFreq = freqHz,
            endFreq = freqHz,
            durationSec = 0.42f,
            decayRate = 6.5f,
            harmonicMix = 0.35f
        )
    }

    fun playSingingBowl432Hz(soundEnabled: Boolean = true, hapticEnabled: Boolean = true) {
        if (hapticEnabled) triggerHapticPulse(45L)
        if (!soundEnabled) return
        playSynthesizedToneAsync(
            startFreq = 432f,
            endFreq = 432f,
            durationSec = 0.85f,
            decayRate = 2.8f,
            harmonicMix = 0.5f
        )
    }

    private fun playSynthesizedToneAsync(
        startFreq: Float,
        endFreq: Float,
        durationSec: Float,
        decayRate: Float,
        noiseMix: Float = 0.05f,
        harmonicMix: Float = 0.15f
    ) {
        scope.launch {
            try {
                val sampleRate = 22050
                val numSamples = (sampleRate * durationSec).toInt().coerceAtLeast(256)
                val pcm = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val t = i.toFloat() / sampleRate
                    val progress = i.toFloat() / numSamples
                    val freq = startFreq + (endFreq - startFreq) * progress
                    val env = exp((-decayRate * t).toDouble()).toFloat()
                    val fundamental = sin(2.0 * PI * freq * t).toFloat()
                    val harmonic = sin(4.0 * PI * freq * t).toFloat() * harmonicMix
                    val noise = (Random.nextFloat() * 2f - 1f) * noiseMix
                    val value = ((fundamental + harmonic + noise) * env * 22000f)
                        .toInt()
                        .coerceIn(-32767, 32767)
                    pcm[i] = value.toShort()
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                Thread.sleep((durationSec * 1000).toLong() + 40L)
                track.release()
            } catch (_: Exception) {
            }
        }
    }
}
