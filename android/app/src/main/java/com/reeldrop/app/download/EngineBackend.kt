package com.reeldrop.app.download

import android.content.Context
import android.util.Log
import com.reeldrop.app.data.DownloadQuality
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import java.io.File

object EngineBackend {
    private const val TAG = "EngineBackendFull"

    @Volatile
    private var initialized = false

    @Synchronized
    fun ensureInitialized(context: Context): Boolean {
        if (initialized) return true
        return try {
            YoutubeDL.getInstance().init(context)
            FFmpeg.getInstance().init(context)
            initialized = true
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize yt-dlp/FFmpeg", e)
            false
        }
    }

    fun isReady(context: Context): Boolean = initialized

    fun updateEngine(context: Context): String {
        ensureInitialized(context)
        val status = YoutubeDL.getInstance().updateYoutubeDL(
            context,
            YoutubeDL.UpdateChannel._STABLE
        )
        return "yt-dlp engine: ${status?.name ?: "Up to date"}"
    }

    fun cancel(taskId: String) {
        runCatching { YoutubeDL.getInstance().destroyProcessById(taskId) }
    }

    fun download(
        context: Context,
        taskId: String,
        url: String,
        platform: String,
        quality: DownloadQuality,
        tempDir: File,
        onTitle: (String) -> Unit,
        onProgress: (Int, Long) -> Unit
    ): File {
        val resolvedTitle = runCatching {
            YoutubeDL.getInstance().getInfo(url).title
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "$platform Video"
        onTitle(resolvedTitle)

        val request = YoutubeDLRequest(url).apply {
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

        YoutubeDL.getInstance().execute(request, taskId) { progress, etaInSeconds, _ ->
            onProgress(progress.toInt().coerceIn(0, 100), etaInSeconds)
        }

        return tempDir.listFiles()
            ?.filter { it.isFile && !it.name.endsWith(".part") && !it.name.endsWith(".ytdl") }
            ?.maxByOrNull { it.length() }
            ?: throw IllegalStateException("No downloadable media file was produced")
    }
}
