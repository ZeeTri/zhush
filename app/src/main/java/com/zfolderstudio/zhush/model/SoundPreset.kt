package com.zfolderstudio.zhush.model

data class SoundPreset(
    val id: String,
    val name: String,
    val soundVolumes: Map<String, Float>,
    val isCustom: Boolean = true
)
