package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class TempleChimePlayer(private val scope: CoroutineScope) {

    fun playGentleChime(isGift: Boolean) {
        scope.launch(Dispatchers.Default) {
            try {
                val sampleRate = 22050
                val freqs = if (isGift) {
                    listOf(523.25, 659.25, 783.99, 1046.50)
                } else {
                    listOf(528.0, 792.0)
                }
                val noteStepSec = 0.11
                val tailSec = 1.35
                val totalDurationSec = (freqs.size - 1) * noteStepSec + tailSec
                val totalSamples = (totalDurationSec * sampleRate).toInt()
                val pcm = ShortArray(totalSamples)

                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / sampleRate
                    var mix = 0.0
                    for (idx in freqs.indices) {
                        val start = idx * noteStepSec
                        if (t >= start) {
                            val localT = t - start
                            val env = exp(-localT * 3.1) * (1.0 - exp(-localT * 60.0))
                            mix += sin(2.0 * PI * freqs[idx] * localT) * env * 0.22
                        }
                    }
                    val clamped = (mix * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    pcm[i] = clamped.toShort()
                }

                val bufferSize = maxOf(
                    AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ),
                    pcm.size * 2
                )

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay((totalDurationSec * 1000).toLong() + 120L)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Safely ignore if audio hardware is unavailable (e.g., headless tests)
            }
        }
    }
}
