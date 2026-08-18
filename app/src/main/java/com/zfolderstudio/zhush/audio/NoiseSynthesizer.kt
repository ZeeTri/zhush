package com.zfolderstudio.zhush.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.zfolderstudio.zhush.model.SoundType
import kotlinx.coroutines.*
import java.util.Random

class NoiseSynthesizer(private val soundType: SoundType) {

    private var audioTrack: AudioTrack? = null
    private var isPlaying = false
    private var volume = 0.5f
    private var job: Job? = null

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val BUFFER_SIZE = 2048
    }

    fun start(scope: CoroutineScope) {
        if (isPlaying) return
        isPlaying = true

        val minBufferSize = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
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
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBufferSize, BUFFER_SIZE * 2))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        audioTrack?.setVolume(volume)
        audioTrack?.play()

        job = scope.launch(Dispatchers.Default) {
            val random = Random()
            val buffer = ShortArray(BUFFER_SIZE)

            var b0 = 0.0
            var b1 = 0.0
            var b2 = 0.0
            var b3 = 0.0
            var b4 = 0.0
            var b5 = 0.0
            var b6 = 0.0

            var lastBrown = 0.0

            while (isActive && isPlaying) {
                for (i in 0 until BUFFER_SIZE) {
                    val white = random.nextDouble() * 2.0 - 1.0

                    val sample = when (soundType) {
                        SoundType.SYNTHETIC_WHITE -> white * 0.3

                        SoundType.SYNTHETIC_PINK -> {
                            b0 = 0.99886 * b0 + white * 0.0555179
                            b1 = 0.99332 * b1 + white * 0.0750759
                            b2 = 0.96900 * b2 + white * 0.1538520
                            b3 = 0.86650 * b3 + white * 0.3104856
                            b4 = 0.55000 * b4 + white * 0.5329522
                            b5 = -0.7616 * b5 - white * 0.0168980
                            val pink = b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362
                            b6 = white * 0.115926
                            pink * 0.12
                        }

                        SoundType.SYNTHETIC_BROWN -> {
                            lastBrown = (lastBrown + (0.02 * white)) / 1.02
                            lastBrown * 3.5
                        }

                        else -> white * 0.3
                    }

                    val clamped = sample.coerceIn(-1.0, 1.0)
                    buffer[i] = (clamped * 32767.0).toInt().toShort()
                }

                audioTrack?.write(buffer, 0, BUFFER_SIZE)
            }
        }
    }

    fun setVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
        audioTrack?.setVolume(volume)
    }

    fun stop() {
        isPlaying = false
        job?.cancel()
        job = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.stop()
            audioTrack?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        audioTrack = null
    }
}
