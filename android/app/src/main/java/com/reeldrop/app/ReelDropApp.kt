package com.reeldrop.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.reeldrop.app.data.DownloadHistoryStore
import com.reeldrop.app.data.SettingsRepository
import com.reeldrop.app.download.EngineBackend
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

    fun ensureEngineInitialized(): Boolean {
        return EngineBackend.ensureInitialized(this)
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
        const val CHANNEL_PROGRESS = "reeldrop_progress"
        const val CHANNEL_COMPLETE = "reeldrop_complete"

        lateinit var instance: ReelDropApp
            private set
    }
}
