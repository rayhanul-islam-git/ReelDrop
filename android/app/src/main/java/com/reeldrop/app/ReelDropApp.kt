package com.reeldrop.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.util.Log
import com.reeldrop.app.data.DownloadHistoryStore
import com.reeldrop.app.data.SettingsRepository
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ReelDropApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var settingsRepository: SettingsRepository
        private set

    lateinit var historyStore: DownloadHistoryStore
        private set

    @Volatile
    var engineInitialized: Boolean = false
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        settingsRepository = SettingsRepository(this)
        historyStore = DownloadHistoryStore(this)
        createNotificationChannels()
        appScope.launch {
            ensureEngineInitialized()
        }
    }

    @Synchronized
    fun ensureEngineInitialized(): Boolean {
        if (engineInitialized) return true
        return try {
            YoutubeDL.getInstance().init(this)
            FFmpeg.getInstance().init(this)
            engineInitialized = true
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize yt-dlp / FFmpeg", e)
            false
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return

            val progressChannel = NotificationChannel(
                CHANNEL_PROGRESS,
                "Active Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live download progress for shared Reels and videos"
                setShowBadge(false)
            }

            val completeChannel = NotificationChannel(
                CHANNEL_COMPLETE,
                "Completed Downloads",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifies when a video has been saved to your Gallery"
            }

            manager.createNotificationChannel(progressChannel)
            manager.createNotificationChannel(completeChannel)
        }
    }

    companion object {
        private const val TAG = "ReelDropApp"
        const val CHANNEL_PROGRESS = "reeldrop_progress"
        const val CHANNEL_COMPLETE = "reeldrop_complete"

        lateinit var instance: ReelDropApp
            private set
    }
}
