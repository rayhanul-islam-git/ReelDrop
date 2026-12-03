package com.reeldrop.app.download

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.reeldrop.app.R
import com.reeldrop.app.ReelDropApp
import com.reeldrop.app.data.DownloadItem
import com.reeldrop.app.data.DownloadQuality
import com.reeldrop.app.data.DownloadStatus
import com.reeldrop.app.ui.MainActivity
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

class DownloadService : Service() {

    private data class DownloadTask(
        val id: String,
        val url: String,
        val platform: String,
        val qualityOverride: DownloadQuality?
    )

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val taskQueue = Channel<DownloadTask>(Channel.UNLIMITED)
    private val pendingCount = AtomicInteger(0)
    private var workerJob: Job? = null
    @Volatile
    private var activeProcessId: String? = null

    private lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NotificationManager::class.java)
        startWorker()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                val idToCancel = intent.getStringExtra(EXTRA_DOWNLOAD_ID) ?: activeProcessId
                if (idToCancel != null) {
                    runCatching { YoutubeDL.getInstance().destroyProcessById(idToCancel) }
                    ReelDropApp.instance.historyStore.update(idToCancel) {
                        it.copy(status = DownloadStatus.CANCELLED, errorMessage = "Cancelled by user")
                    }
                }
                return START_NOT_STICKY
            }

            ACTION_ENQUEUE -> {
                val url = intent.getStringExtra(EXTRA_URL)?.trim().orEmpty()
                if (url.isNotBlank()) {
                    val qualityName = intent.getStringExtra(EXTRA_QUALITY)
                    val qualityOverride = qualityName?.let { DownloadQuality.fromName(it) }
                    val taskId = UUID.randomUUID().toString()
                    val platform = UrlExtractor.detectPlatform(url)

                    startForegroundCompat(
                        buildProgressNotification(
                            taskId = taskId,
                            title = "Preparing $platform download...",
                            subText = "Starting background engine",
                            progress = 0,
                            indeterminate = true
                        )
                    )

                    val app = ReelDropApp.instance
                    app.historyStore.upsert(
                        DownloadItem(
                            id = taskId,
                            url = url,
                            platform = platform,
                            title = "$platform Reel",
                            qualityLabel = qualityOverride?.shortLabel ?: "Auto",
                            status = DownloadStatus.QUEUED
                        )
                    )

                    pendingCount.incrementAndGet()
                    taskQueue.trySend(DownloadTask(taskId, url, platform, qualityOverride))
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                FOREGROUND_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(FOREGROUND_NOTIFICATION_ID, notification)
        }
    }

    private fun startWorker() {
        if (workerJob != null) return
        workerJob = serviceScope.launch {
            for (task in taskQueue) {
                try {
                    executeTask(task)
                } finally {
                    if (pendingCount.decrementAndGet() <= 0) {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
            }
        }
    }

    private suspend fun executeTask(task: DownloadTask) {
        val app = ReelDropApp.instance
        val settings = app.settingsRepository.getCurrentSettings()
        val quality = task.qualityOverride ?: settings.quality

        app.historyStore.update(task.id) {
            it.copy(qualityLabel = quality.shortLabel, status = DownloadStatus.DOWNLOADING)
        }

        if (settings.wifiOnly && !isOnWifi()) {
            val msg = "Skipped: Wi-Fi Only mode is enabled in Settings"
            app.historyStore.update(task.id) {
                it.copy(status = DownloadStatus.FAILED, errorMessage = msg)
            }
            postErrorNotification(task.platform, msg)
            return
        }

        if (!app.ensureEngineInitialized()) {
            val msg = "Download engine failed to initialize"
            app.historyStore.update(task.id) {
                it.copy(status = DownloadStatus.FAILED, errorMessage = msg)
            }
            postErrorNotification(task.platform, msg)
            return
        }

        val tempDir = File(cacheDir, "dl_${task.id}").apply { mkdirs() }
        activeProcessId = task.id

        try {
            updateProgressNotification(
                taskId = task.id,
                title = "Fetching ${task.platform} video...",
                subText = quality.label,
                progress = 0,
                indeterminate = true
            )

            // Fetch metadata title best-effort
            val resolvedTitle = runCatching {
                YoutubeDL.getInstance().getInfo(task.url).title
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: "${task.platform} Video"

            app.historyStore.update(task.id) {
                it.copy(title = resolvedTitle)
            }

            val request = YoutubeDLRequest(task.url).apply {
                addOption("-o", "${tempDir.absolutePath}/%(title).60s.%(ext)s")
                addOption("--no-playlist")
                addOption("--no-mtime")
                addOption("-f", quality.formatSelector)
                if (quality.isAudioOnly) {
                    addOption("-x")
                    addOption("--audio-format", "mp3")
                    addOption("--audio-quality", "0")
                } else {
                    addOption("--merge-output-format", "mp4")
                }
            }

            var lastNotifiedProgress = -1
            YoutubeDL.getInstance().execute(request, task.id) { progress, etaInSeconds, _ ->
                val pct = progress.toInt().coerceIn(0, 100)
                if (pct != lastNotifiedProgress && (pct % 4 == 0 || pct == 100)) {
                    lastNotifiedProgress = pct
                    app.historyStore.update(task.id) {
                        it.copy(status = DownloadStatus.DOWNLOADING, progress = pct)
                    }
                    val etaText = if (etaInSeconds > 0) " • ${etaInSeconds}s left" else ""
                    updateProgressNotification(
                        taskId = task.id,
                        title = resolvedTitle,
                        subText = "$pct% (${quality.shortLabel})$etaText",
                        progress = pct,
                        indeterminate = false
                    )
                }
            }

            // Locate downloaded file
            val outputFile = tempDir.listFiles()
                ?.filter { it.isFile && !it.name.endsWith(".part") && !it.name.endsWith(".ytdl") }
                ?.maxByOrNull { it.length() }
                ?: throw IllegalStateException("No downloadable media file was produced")

            app.historyStore.update(task.id) {
                it.copy(status = DownloadStatus.SAVING, progress = 100)
            }
            updateProgressNotification(
                taskId = task.id,
                title = "Saving to Gallery...",
                subText = resolvedTitle,
                progress = 100,
                indeterminate = true
            )

            val saved = MediaStoreSaver.saveToGallery(
                context = this,
                sourceFile = outputFile,
                subfolder = settings.galleryFolder,
                isAudio = quality.isAudioOnly
            )

            app.historyStore.update(task.id) {
                it.copy(
                    status = DownloadStatus.COMPLETED,
                    progress = 100,
                    contentUri = saved.uri.toString(),
                    mimeType = saved.mimeType,
                    errorMessage = null
                )
            }

            postCompletionNotification(
                title = resolvedTitle,
                folder = settings.galleryFolder,
                uri = saved.uri,
                mimeType = saved.mimeType
            )
        } catch (e: Exception) {
            Log.e(TAG, "Download failed for ${task.url}", e)
            val currentItem = app.historyStore.items.value.firstOrNull { it.id == task.id }
            if (currentItem?.status != DownloadStatus.CANCELLED) {
                val friendlyError = e.message?.lines()?.lastOrNull()?.take(120) ?: "Download failed"
                app.historyStore.update(task.id) {
                    it.copy(status = DownloadStatus.FAILED, errorMessage = friendlyError)
                }
                postErrorNotification(task.platform, friendlyError)
            }
        } finally {
            activeProcessId = null
            tempDir.deleteRecursively()
        }
    }

    private fun isOnWifi(): Boolean {
        val cm = getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    private fun updateProgressNotification(
        taskId: String,
        title: String,
        subText: String,
        progress: Int,
        indeterminate: Boolean
    ) {
        notificationManager.notify(
            FOREGROUND_NOTIFICATION_ID,
            buildProgressNotification(taskId, title, subText, progress, indeterminate)
        )
    }

    private fun buildProgressNotification(
        taskId: String,
        title: String,
        subText: String,
        progress: Int,
        indeterminate: Boolean
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val cancelIntent = PendingIntent.getService(
            this,
            taskId.hashCode(),
            Intent(this, DownloadService::class.java).apply {
                action = ACTION_CANCEL
                putExtra(EXTRA_DOWNLOAD_ID, taskId)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, ReelDropApp.CHANNEL_PROGRESS)
            .setSmallIcon(R.drawable.ic_stat_reeldrop)
            .setContentTitle(title)
            .setContentText(subText)
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, progress, indeterminate)
            .addAction(0, "Cancel", cancelIntent)
            .build()
    }

    private fun postCompletionNotification(
        title: String,
        folder: String,
        uri: Uri,
        mimeType: String
    ) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val openPending = PendingIntent.getActivity(
            this,
            uri.hashCode(),
            viewIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, ReelDropApp.CHANNEL_COMPLETE)
            .setSmallIcon(R.drawable.ic_stat_reeldrop)
            .setContentTitle("Saved to Gallery • $folder")
            .setContentText(title)
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .addAction(0, "Open in Gallery", openPending)
            .build()

        notificationManager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }

    private fun postErrorNotification(platform: String, message: String) {
        val openAppIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(this, ReelDropApp.CHANNEL_COMPLETE)
            .setSmallIcon(R.drawable.ic_stat_reeldrop)
            .setContentTitle("ReelDrop • $platform download failed")
            .setContentText(message)
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "DownloadService"
        private const val FOREGROUND_NOTIFICATION_ID = 1001

        const val ACTION_ENQUEUE = "com.reeldrop.app.ACTION_ENQUEUE"
        const val ACTION_CANCEL = "com.reeldrop.app.ACTION_CANCEL"
        const val EXTRA_URL = "extra_url"
        const val EXTRA_QUALITY = "extra_quality"
        const val EXTRA_DOWNLOAD_ID = "extra_download_id"

        fun enqueue(context: Context, url: String, quality: DownloadQuality? = null) {
            val intent = Intent(context, DownloadService::class.java).apply {
                action = ACTION_ENQUEUE
                putExtra(EXTRA_URL, url)
                if (quality != null) {
                    putExtra(EXTRA_QUALITY, quality.name)
                }
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
