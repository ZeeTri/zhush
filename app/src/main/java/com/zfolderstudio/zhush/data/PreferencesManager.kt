package com.zfolderstudio.zhush.data

import android.content.Context
import android.content.SharedPreferences
import com.zfolderstudio.zhush.model.SoundPreset
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("zhush_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PREFIX_VOLUME = "vol_"
        private const val KEY_ACTIVE_MIX_JSON = "active_mix_json"
        private const val KEY_CUSTOM_PRESETS_JSON = "custom_presets_json"
        private const val KEY_LAST_TIMER_MINS = "last_timer_mins"
    }

    fun saveSoundVolume(soundId: String, volume: Float) {
        prefs.edit().putFloat(KEY_PREFIX_VOLUME + soundId, volume).apply()
    }

    fun getSoundVolume(soundId: String, defaultVolume: Float): Float {
        return prefs.getFloat(KEY_PREFIX_VOLUME + soundId, defaultVolume)
    }

    fun saveActiveMix(soundVolumes: Map<String, Float>) {
        try {
            val json = JSONObject()
            for ((id, vol) in soundVolumes) {
                json.put(id, vol.toDouble())
            }
            prefs.edit().putString(KEY_ACTIVE_MIX_JSON, json.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getActiveMix(): Map<String, Float> {
        val result = mutableMapOf<String, Float>()
        val raw = prefs.getString(KEY_ACTIVE_MIX_JSON, null) ?: return result
        try {
            val json = JSONObject(raw)
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = json.getDouble(key).toFloat()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    fun getDefaultPresets(): List<SoundPreset> {
        return listOf(
            SoundPreset(
                id = "preset_hearth",
                name = "Cozy Fire",
                soundVolumes = mapOf("rain" to 0.75f, "campfire" to 0.50f),
                isCustom = false
            ),
            SoundPreset(
                id = "preset_sleep",
                name = "Deep Sleep",
                soundVolumes = mapOf("brown_noise" to 0.65f, "fan" to 0.40f),
                isCustom = false
            ),
            SoundPreset(
                id = "preset_focus",
                name = "Warm Focus",
                soundVolumes = mapOf("pink_noise" to 0.55f, "rain" to 0.40f),
                isCustom = false
            )
        )
    }

    fun saveCustomPresets(presets: List<SoundPreset>) {
        try {
            val array = JSONArray()
            for (p in presets.filter { it.isCustom }) {
                val obj = JSONObject()
                obj.put("id", p.id)
                obj.put("name", p.name)
                val volObj = JSONObject()
                for ((soundId, vol) in p.soundVolumes) {
                    volObj.put(soundId, vol.toDouble())
                }
                obj.put("volumes", volObj)
                array.put(obj)
            }
            prefs.edit().putString(KEY_CUSTOM_PRESETS_JSON, array.toString()).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCustomPresets(): List<SoundPreset> {
        val list = mutableListOf<SoundPreset>()
        val raw = prefs.getString(KEY_CUSTOM_PRESETS_JSON, null) ?: return list
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.getString("id")
                val name = obj.getString("name")
                val volObj = obj.getJSONObject("volumes")
                val volMap = mutableMapOf<String, Float>()
                val keys = volObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    volMap[k] = volObj.getDouble(k).toFloat()
                }
                list.add(SoundPreset(id = id, name = name, soundVolumes = volMap, isCustom = true))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    fun saveLastTimerMinutes(minutes: Int) {
        prefs.edit().putInt(KEY_LAST_TIMER_MINS, minutes).apply()
    }

    fun getLastTimerMinutes(): Int {
        return prefs.getInt(KEY_LAST_TIMER_MINS, 30)
    }
}
