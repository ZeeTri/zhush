package com.zfolderstudio.zhush.audio

import android.app.*
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.zfolderstudio.zhush.ZHushApp
import com.zfolderstudio.zhush.MainActivity
import com.zfolderstudio.zhush.R
import com.zfolderstudio.zhush.model.SoundItem

class AudioPlaybackService : Service() {

    private val binder = LocalBinder()
    lateinit var engine: SoundMixerEngine
        private set
    lateinit var timerManager: SleepTimerManager
        private set

    private var isPlaying = false

    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_PLAY = "com.zfolderstudio.zhush.ACTION_PLAY"
        const val ACTION_PAUSE = "com.zfolderstudio.zhush.ACTION_PAUSE"
        const val ACTION_STOP = "com.zfolderstudio.zhush.ACTION_STOP"
    }

    inner class LocalBinder : Binder() {
        fun getService(): AudioPlaybackService = this@AudioPlaybackService
    }

    override fun onCreate() {
        super.onCreate()
        engine = SoundMixerEngine(this)
        timerManager = SleepTimerManager(
            onFadeUpdate = { ratio -> engine.fadeMultiplier = ratio },
            onTimerFinished = {
                stopPlayback()
            }
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> resumePlayback()
            ACTION_PAUSE -> pausePlayback()
            ACTION_STOP -> stopPlayback()
        }
        return START_NOT_STICKY
    }

    fun startSound(sound: SoundItem) {
        engine.playSound(sound)
        isPlaying = true
        updateForegroundNotification()
    }

    fun stopSound(soundId: String) {
        engine.stopSound(soundId)
        if (!engine.hasActiveTracks()) {
            if (!timerManager.isTimerActive()) {
                stopPlayback()
            } else {
                isPlaying = false
                updateForegroundNotification()
            }
        } else {
            updateForegroundNotification()
        }
    }

    fun setSoundVolume(soundId: String, volume: Float) {
        engine.setSoundVolume(soundId, volume)
    }

    fun setMasterVolume(volume: Float) {
        engine.masterVolume = volume
    }

    fun pausePlayback() {
        isPlaying = false
        engine.pauseAll()
        updateForegroundNotification()
    }

    fun resumePlayback() {
        isPlaying = true
        engine.resumeAll()
        updateForegroundNotification()
    }

    fun stopPlayback() {
        isPlaying = false
        engine.stopAll()
        timerManager.cancelTimer()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun updateForegroundNotification() {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingOpenApp = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val pauseIntent = Intent(this, AudioPlaybackService::class.java).apply { action = ACTION_PAUSE }
        val pendingPause = PendingIntent.getService(this, 1, pauseIntent, PendingIntent.FLAG_IMMUTABLE)

        val playIntent = Intent(this, AudioPlaybackService::class.java).apply { action = ACTION_PLAY }
        val pendingPlay = PendingIntent.getService(this, 2, playIntent, PendingIntent.FLAG_IMMUTABLE)

        val stopIntent = Intent(this, AudioPlaybackService::class.java).apply { action = ACTION_STOP }
        val pendingStop = PendingIntent.getService(this, 3, stopIntent, PendingIntent.FLAG_IMMUTABLE)

        val contentText = when {
            isPlaying -> getString(R.string.notification_playing)
            timerManager.isTimerActive() -> "Sleep timer active"
            else -> getString(R.string.notification_paused)
        }

        val builder = NotificationCompat.Builder(this, ZHushApp.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(contentText)
            .setContentIntent(pendingOpenApp)
            .setOngoing(isPlaying || timerManager.isTimerActive())
            .setSilent(true)

        if (isPlaying) {
            builder.addAction(android.R.drawable.ic_media_pause, "Pause", pendingPause)
        } else {
            builder.addAction(android.R.drawable.ic_media_play, "Play", pendingPlay)
        }
        builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", pendingStop)

        startForeground(NOTIFICATION_ID, builder.build())
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        super.onDestroy()
        engine.stopAll()
        timerManager.cancelTimer()
    }
}
