package com.zfolderstudio.zhush.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.zfolderstudio.zhush.model.SoundItem
import com.zfolderstudio.zhush.model.SoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.io.File

class SoundMixerEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(10)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .build()

    private val loadedSoundIds = mutableMapOf<String, Int>()
    private val activeStreams = mutableMapOf<String, Int>()
    private val synthesizers = mutableMapOf<String, NoiseSynthesizer>()
    private val trackVolumes = mutableMapOf<String, Float>()

    var masterVolume: Float = 1.0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            updateAllVolumes()
        }

    var fadeMultiplier: Float = 1.0f
        set(value) {
            field = value.coerceIn(0f, 1f)
            updateAllVolumes()
        }

    init {
        soundPool.setOnLoadCompleteListener { pool, sampleId, status ->
            if (status == 0) {
                for ((soundId, poolId) in loadedSoundIds) {
                    if (poolId == sampleId && trackVolumes.containsKey(soundId) && !activeStreams.containsKey(soundId)) {
                        val vol = calculateEffectiveVolume(trackVolumes[soundId] ?: 0.5f)
                        val streamId = pool.play(sampleId, vol, vol, 1, -1, 1.0f)
                        if (streamId != 0) {
                            activeStreams[soundId] = streamId
                        }
                    }
                }
            }
        }
    }

    fun playSound(sound: SoundItem) {
        trackVolumes[sound.id] = sound.volume
        val effectiveVol = calculateEffectiveVolume(sound.volume)

        when (sound.type) {
            SoundType.SYNTHETIC_WHITE,
            SoundType.SYNTHETIC_PINK,
            SoundType.SYNTHETIC_BROWN -> {
                var synth = synthesizers[sound.id]
                if (synth == null) {
                    synth = NoiseSynthesizer(sound.type)
                    synthesizers[sound.id] = synth
                }
                synth.setVolume(effectiveVol)
                synth.start(scope)
            }

            SoundType.AUDIO_RESOURCE -> {
                val resId = sound.resourceId ?: return
                var soundPoolId = loadedSoundIds[sound.id]
                if (soundPoolId == null) {
                    soundPoolId = soundPool.load(context, resId, 1)
                    loadedSoundIds[sound.id] = soundPoolId
                } else {
                    val streamId = soundPool.play(soundPoolId, effectiveVol, effectiveVol, 1, -1, 1.0f)
                    if (streamId != 0) {
                        activeStreams[sound.id] = streamId
                    }
                }
            }

            SoundType.AUDIO_FILE -> {
                val path = sound.filePath ?: return
                val file = File(path)
                if (!file.exists()) return

                var soundPoolId = loadedSoundIds[sound.id]
                if (soundPoolId == null) {
                    soundPoolId = soundPool.load(path, 1)
                    loadedSoundIds[sound.id] = soundPoolId
                } else {
                    val streamId = soundPool.play(soundPoolId, effectiveVol, effectiveVol, 1, -1, 1.0f)
                    if (streamId != 0) {
                        activeStreams[sound.id] = streamId
                    }
                }
            }
        }
    }

    fun stopSound(soundId: String) {
        synthesizers[soundId]?.stop()
        synthesizers.remove(soundId)

        val streamId = activeStreams[soundId]
        if (streamId != null) {
            soundPool.stop(streamId)
            activeStreams.remove(soundId)
        }
        trackVolumes.remove(soundId)
    }

    fun setSoundVolume(soundId: String, volume: Float) {
        trackVolumes[soundId] = volume
        val effective = calculateEffectiveVolume(volume)

        synthesizers[soundId]?.setVolume(effective)
        val streamId = activeStreams[soundId]
        if (streamId != null) {
            soundPool.setVolume(streamId, effective, effective)
        }
    }

    private fun calculateEffectiveVolume(trackVolume: Float): Float {
        return (trackVolume * masterVolume * fadeMultiplier).coerceIn(0f, 1f)
    }

    private fun updateAllVolumes() {
        for ((id, baseVol) in trackVolumes) {
            val effective = calculateEffectiveVolume(baseVol)
            synthesizers[id]?.setVolume(effective)
            val streamId = activeStreams[id]
            if (streamId != null) {
                soundPool.setVolume(streamId, effective, effective)
            }
        }
    }

    fun hasActiveTracks(): Boolean {
        return synthesizers.isNotEmpty() || activeStreams.isNotEmpty()
    }

    fun pauseAll() {
        for ((_, synth) in synthesizers) {
            synth.setVolume(0f)
        }
        for ((_, streamId) in activeStreams) {
            soundPool.pause(streamId)
        }
    }

    fun resumeAll() {
        updateAllVolumes()
        for ((_, streamId) in activeStreams) {
            soundPool.resume(streamId)
        }
    }

    fun stopAll() {
        for ((_, synth) in synthesizers) {
            synth.stop()
        }
        synthesizers.clear()

        for ((_, streamId) in activeStreams) {
            soundPool.stop(streamId)
        }
        activeStreams.clear()
        trackVolumes.clear()
    }
}
