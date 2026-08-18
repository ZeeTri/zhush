package com.zfolderstudio.zhush.data

import android.content.Context
import com.zfolderstudio.zhush.R
import com.zfolderstudio.zhush.model.SoundCategory
import com.zfolderstudio.zhush.model.SoundItem
import com.zfolderstudio.zhush.model.SoundType
import java.io.File

class SoundRepository(private val context: Context) {

    private val soundsDirectory = File(context.filesDir, "ambient_sounds").apply {
        if (!exists()) mkdirs()
    }

    fun getDefaultSounds(): List<SoundItem> {
        return listOf(
            SoundItem(
                id = "brown_noise",
                name = "Brown Noise",
                iconName = "GraphicEq",
                category = SoundCategory.NOISE,
                type = SoundType.SYNTHETIC_BROWN,
                volume = 0.6f
            ),
            SoundItem(
                id = "pink_noise",
                name = "Pink Noise",
                iconName = "Waves",
                category = SoundCategory.NOISE,
                type = SoundType.SYNTHETIC_PINK,
                volume = 0.5f
            ),
            SoundItem(
                id = "white_noise",
                name = "White Noise",
                iconName = "Tune",
                category = SoundCategory.NOISE,
                type = SoundType.SYNTHETIC_WHITE,
                volume = 0.4f
            ),
            SoundItem(
                id = "rain",
                name = "Gentle Rain",
                iconName = "WaterDrop",
                category = SoundCategory.NATURE,
                type = SoundType.AUDIO_RESOURCE,
                resourceId = R.raw.rain,
                volume = 0.7f
            ),
            SoundItem(
                id = "campfire",
                name = "Campfire",
                iconName = "LocalFireDepartment",
                category = SoundCategory.NATURE,
                type = SoundType.AUDIO_RESOURCE,
                resourceId = R.raw.campfire,
                volume = 0.5f
            ),
            SoundItem(
                id = "fan",
                name = "Room Fan",
                iconName = "Air",
                category = SoundCategory.RELAXATION,
                type = SoundType.AUDIO_RESOURCE,
                resourceId = R.raw.fan,
                volume = 0.6f
            )
        )
    }

    fun getDownloadedSoundPath(fileName: String): String {
        return File(soundsDirectory, fileName).absolutePath
    }

    fun isSoundDownloaded(fileName: String): Boolean {
        return File(soundsDirectory, fileName).exists()
    }
}
