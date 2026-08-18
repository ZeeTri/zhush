package com.zfolderstudio.zhush.model

enum class SoundCategory {
    NATURE,
    NOISE,
    ATMOSPHERE,
    RELAXATION
}

enum class SoundType {
    SYNTHETIC_WHITE,
    SYNTHETIC_PINK,
    SYNTHETIC_BROWN,
    AUDIO_RESOURCE,
    AUDIO_FILE
}

data class SoundItem(
    val id: String,
    val name: String,
    val iconName: String,
    val category: SoundCategory,
    val type: SoundType,
    val resourceId: Int? = null,
    val filePath: String? = null,
    val volume: Float = 0.5f,
    val isPlaying: Boolean = false
)
