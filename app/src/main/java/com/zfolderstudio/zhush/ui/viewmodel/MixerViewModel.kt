package com.zfolderstudio.zhush.ui.viewmodel

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zfolderstudio.zhush.audio.AudioPlaybackService
import com.zfolderstudio.zhush.data.PreferencesManager
import com.zfolderstudio.zhush.data.SoundRepository
import com.zfolderstudio.zhush.model.SoundItem
import com.zfolderstudio.zhush.model.SoundPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MixerUiState(
    val sounds: List<SoundItem> = emptyList(),
    val presets: List<SoundPreset> = emptyList(),
    val activePresetId: String? = null,
    val masterVolume: Float = 1.0f,
    val isPlaying: Boolean = false,
    val isAmoled: Boolean = true,
    val remainingTimerSeconds: Long? = null,
    val showTimerDialog: Boolean = false,
    val showSavePresetDialog: Boolean = false,
    val presetToDelete: SoundPreset? = null
)

class MixerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SoundRepository(application)
    private val prefs = PreferencesManager(application)
    private var service: AudioPlaybackService? = null
    private var isBound = false

    private val _uiState = MutableStateFlow(
        MixerUiState(
            sounds = loadSavedSounds(),
            presets = loadAllPresets()
        )
    )
    val uiState = _uiState.asStateFlow()

    private fun loadSavedSounds(): List<SoundItem> {
        val defaults = repository.getDefaultSounds()
        val activeMix = prefs.getActiveMix()

        return defaults.map { sound ->
            val savedVol = prefs.getSoundVolume(sound.id, sound.volume)
            sound.copy(
                volume = activeMix[sound.id] ?: savedVol,
                isPlaying = false
            )
        }
    }

    private fun loadAllPresets(): List<SoundPreset> {
        val defaults = prefs.getDefaultPresets()
        val custom = prefs.getCustomPresets().reversed()
        return custom + defaults
    }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            val localBinder = binder as? AudioPlaybackService.LocalBinder
            service = localBinder?.getService()
            isBound = true

            viewModelScope.launch {
                service?.timerManager?.remainingSeconds?.collect { remaining ->
                    _uiState.update { it.copy(remainingTimerSeconds = remaining) }
                    if (remaining == null && !service!!.engine.hasActiveTracks()) {
                        _uiState.update { state ->
                            state.copy(
                                isPlaying = false,
                                sounds = state.sounds.map { it.copy(isPlaying = false) }
                            )
                        }
                    }
                }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            isBound = false
        }
    }

    init {
        bindService()
    }

    private fun bindService() {
        val intent = Intent(getApplication(), AudioPlaybackService::class.java)
        getApplication<Application>().startService(intent)
        getApplication<Application>().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    fun toggleSound(soundId: String) {
        _uiState.update { state ->
            val updated = state.sounds.map { sound ->
                if (sound.id == soundId) {
                    val willPlay = !sound.isPlaying
                    if (willPlay) {
                        service?.startSound(sound.copy(isPlaying = true))
                    } else {
                        service?.stopSound(sound.id)
                    }
                    sound.copy(isPlaying = willPlay)
                } else {
                    sound
                }
            }
            val anyPlaying = updated.any { it.isPlaying }
            persistActiveMix(updated)
            state.copy(sounds = updated, isPlaying = anyPlaying, activePresetId = null)
        }
    }

    fun updateVolume(soundId: String, volume: Float) {
        prefs.saveSoundVolume(soundId, volume)
        _uiState.update { state ->
            val updated = state.sounds.map { sound ->
                if (sound.id == soundId) {
                    service?.setSoundVolume(soundId, volume)
                    sound.copy(volume = volume)
                } else {
                    sound
                }
            }
            persistActiveMix(updated)
            state.copy(sounds = updated)
        }
    }

    private fun persistActiveMix(sounds: List<SoundItem>) {
        val activeMap = sounds.filter { it.isPlaying }.associate { it.id to it.volume }
        if (activeMap.isNotEmpty()) {
            prefs.saveActiveMix(activeMap)
        }
    }

    fun loadPreset(preset: SoundPreset) {
        service?.engine?.stopAll()

        _uiState.update { state ->
            val updated = state.sounds.map { sound ->
                val targetVol = preset.soundVolumes[sound.id]
                if (targetVol != null) {
                    val activatedSound = sound.copy(volume = targetVol, isPlaying = true)
                    service?.startSound(activatedSound)
                    prefs.saveSoundVolume(sound.id, targetVol)
                    activatedSound
                } else {
                    sound.copy(isPlaying = false)
                }
            }
            persistActiveMix(updated)
            state.copy(sounds = updated, isPlaying = true, activePresetId = preset.id)
        }
    }

    fun saveCurrentAsPreset(name: String) {
        val activeSounds = _uiState.value.sounds.filter { it.isPlaying }
        if (activeSounds.isEmpty()) return

        val newPreset = SoundPreset(
            id = "custom_" + UUID.randomUUID().toString().take(8),
            name = name,
            soundVolumes = activeSounds.associate { it.id to it.volume },
            isCustom = true
        )

        val updatedCustom = prefs.getCustomPresets() + newPreset
        prefs.saveCustomPresets(updatedCustom)

        _uiState.update { state ->
            state.copy(
                presets = loadAllPresets(),
                activePresetId = newPreset.id,
                showSavePresetDialog = false
            )
        }
    }

    fun requestDeletePreset(preset: SoundPreset) {
        if (!preset.isCustom) return
        _uiState.update { it.copy(presetToDelete = preset) }
    }

    fun cancelDeletePreset() {
        _uiState.update { it.copy(presetToDelete = null) }
    }

    fun confirmDeletePreset() {
        val preset = _uiState.value.presetToDelete ?: return
        val updatedCustom = prefs.getCustomPresets().filter { it.id != preset.id }
        prefs.saveCustomPresets(updatedCustom)
        _uiState.update { state ->
            state.copy(
                presets = loadAllPresets(),
                activePresetId = if (state.activePresetId == preset.id) null else state.activePresetId,
                presetToDelete = null
            )
        }
    }

    fun toggleMasterPlayPause() {
        val currentState = _uiState.value
        if (currentState.isPlaying) {
            service?.pausePlayback()
            _uiState.update { it.copy(isPlaying = false) }
        } else {
            val activeSounds = currentState.sounds.filter { it.isPlaying }
            if (activeSounds.isEmpty()) {
                val activeMix = prefs.getActiveMix()
                if (activeMix.isNotEmpty()) {
                    for ((id, _) in activeMix) {
                        toggleSound(id)
                    }
                } else {
                    toggleSound("brown_noise")
                }
            } else {
                service?.resumePlayback()
                _uiState.update { it.copy(isPlaying = true) }
            }
        }
    }

    fun stopAll() {
        service?.stopPlayback()
        _uiState.update { state ->
            val turnedOff = state.sounds.map { it.copy(isPlaying = false) }
            state.copy(
                isPlaying = false,
                sounds = turnedOff,
                activePresetId = null
            )
        }
    }

    fun toggleAmoled() {
        _uiState.update { it.copy(isAmoled = !it.isAmoled) }
    }

    fun openTimerDialog() {
        _uiState.update { it.copy(showTimerDialog = true) }
    }

    fun closeTimerDialog() {
        _uiState.update { it.copy(showTimerDialog = false) }
    }

    fun openSavePresetDialog() {
        _uiState.update { it.copy(showSavePresetDialog = true) }
    }

    fun closeSavePresetDialog() {
        _uiState.update { it.copy(showSavePresetDialog = false) }
    }

    fun setTimer(minutes: Int) {
        prefs.saveLastTimerMinutes(minutes)
        service?.timerManager?.startTimer(minutes)
        closeTimerDialog()
    }

    fun cancelTimer() {
        service?.timerManager?.cancelTimer()
        closeTimerDialog()
    }

    override fun onCleared() {
        super.onCleared()
        if (isBound) {
            getApplication<Application>().unbindService(serviceConnection)
            isBound = false
        }
    }
}
