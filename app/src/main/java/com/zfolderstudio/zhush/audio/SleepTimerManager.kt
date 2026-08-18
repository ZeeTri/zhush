package com.zfolderstudio.zhush.audio

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SleepTimerManager(
    private val onFadeUpdate: (Float) -> Unit,
    private val onTimerFinished: () -> Unit
) {
    private var timerJob: Job? = null
    private val _remainingSeconds = MutableStateFlow<Long?>(null)
    val remainingSeconds = _remainingSeconds.asStateFlow()

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    fun startTimer(durationMinutes: Int) {
        cancelTimer()

        val totalSeconds = durationMinutes * 60L
        _remainingSeconds.value = totalSeconds
        onFadeUpdate(1.0f)

        timerJob = scope.launch {
            var current = totalSeconds
            val fadeWindowSeconds = minOf(60L, totalSeconds)

            while (current > 0) {
                delay(1000)
                current--
                _remainingSeconds.value = current

                if (current <= fadeWindowSeconds) {
                    val fadeRatio = current.toFloat() / fadeWindowSeconds.toFloat()
                    onFadeUpdate(fadeRatio.coerceIn(0f, 1f))
                } else {
                    onFadeUpdate(1.0f)
                }
            }

            _remainingSeconds.value = null
            onFadeUpdate(0f)
            onTimerFinished()
        }
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        _remainingSeconds.value = null
        onFadeUpdate(1.0f)
    }

    fun isTimerActive(): Boolean {
        return timerJob?.isActive == true
    }
}
