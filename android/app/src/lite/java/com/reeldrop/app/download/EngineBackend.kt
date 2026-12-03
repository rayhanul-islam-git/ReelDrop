package com.reeldrop.app.download

import android.content.Context
import android.util.Log
import com.reeldrop.app.data.DownloadQuality
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

/**
 * Lite Edition On-Demand Engine:
 * Keeps APK ultra-small (~3-5 MB) by avoiding bundled Python/FFmpeg binaries.
 * On first run, downloads & caches extractor rules on demand, then resolves direct HD MP4/MP3
 * media streams for Facebook Reels, Instagram, TikTok, YouTube Shorts, and X, streaming
 * straight into Android Gallery via MediaStoreSaver.
 */
object EngineBackend {
    private const val TAG = "EngineBackendLite"
    private const val CONFIG_FILE = "reeldrop_lite_engine.json"
    private const val REMOTE_RULES_URL =
        "https://raw.githubusercontent.com/rayhanul-islam-git/ReelDrop/main/assets/lite-engine-config.json"

    private val cancelledTasks = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    private var initialized = false

    private data class ResolvedStream(
        val title: String,
        val mediaUrl: String,
        val extension: String
    )

    @Synchronized
    fun ensureInitialized(context: Context): Boolean {
        val cfg = File(context.filesDir, CONFIG_FILE)
        if (!cfg.exists()) {
            // First-run on-demand engine setup
            val fetched = runCatching { fetchText(REMOTE_RULES_URL, timeoutMs = 8000) }.getOrNull()
            val content = fetched?.takeIf { it.trim().startsWith("{") } ?: defaultConfigJson()
            runCatching { cfg.writeText(content) }
        }
        initialized = true
        return true
    }

    fun isReady(context: Context): Boolean {
        return initialized || File(context.filesDir, CONFIG_FILE).exists()
    }

    fun updateEngine(context: Context): String {
        val fetched = runCatching { fetchText(REMOTE_RULES_URL, timeoutMs = 10000) }.getOrNull()
        val cfg = File(context.filesDir, CONFIG_FILE)
        return if (!fetched.isNullOrBlank() && fetched.trim().startsWith("{")) {
            cfg.writeText(fetched)
            initialized = true
            "Lite On-Demand engine updated!"
        } else {
            if (!cfg.exists()) cfg.writeText(defaultConfigJson())
            initialized = true
            "Lite engine ready (using built-in rules)"
        }
    }

    fun cancel(taskId: String) {
        cancelledTasks.add(taskId)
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
        cancelledTasks.remove(taskId)
        ensureInitialized(context)

        val resolved = resolveMediaStream(context, url, platform, quality)
        onTitle(resolved.title)

        val safeName = resolved.title
            .replace(Regex("[^a-zA-Z0-9_\\- ]"), "_")
            .take(55)
            .ifBlank { "${platform}_Reel" }
        val outputFile = File(tempDir, "$safeName.${resolved.extension}")

        streamToFile(
            taskId = taskId,
            mediaUrl = resolved.mediaUrl,
            dest = outputFile,
            onProgress = onProgress
        )

        if (!outputFile.exists() || outputFile.length() < 1024) {
            throw IllegalStateException("Downloaded media was empty or blocked")
        }
        return outputFile
    }

    private fun resolveMediaStream(
        context: Context,
        url: String,
        platform: String,
        quality: DownloadQuality
    ): ResolvedStream {
        val lower = url.lowercase()

        // 1. TikTok fast direct API (no watermark HD)
        if (lower.contains("tiktok.com")) {
            runCatching { resolveTikTok(url, quality) }.getOrNull()?.let { return it }
        }

        // 2. Direct page HD video extractor (Facebook Reels / Instagram public posts / direct MP4)
        if (lower.endsWith(".mp4") || lower.contains(".mp4?")) {
            return ResolvedStream("$platform Video", url, "mp4")
        }

        if (lower.contains("facebook.com") || lower.contains("fb.watch") || lower.contains("instagram.com")) {
            runCatching { resolveMetaDirect(url, platform) }.getOrNull()?.let { return it }
        }

        // 3. On-Demand Cobalt-compatible extractor endpoints from cached config
        val endpoints = loadCobaltEndpoints(context)
        for (endpoint in endpoints) {
            val result = runCatching { resolveViaCobalt(endpoint, url, platform, quality) }.getOrNull()
            if (result != null) return result
        }

        throw IllegalStateException(
            "Could not extract stream in Lite mode. Try updating Lite engine or use ReelDrop Full Edition."
        )
    }

    private fun resolveTikTok(url: String, quality: DownloadQuality): ResolvedStream? {
        val encoded = URLEncoder.encode(url, "UTF-8")
        val jsonText = fetchText("https://www.tikwm.com/api/?url=$encoded&hd=1", timeoutMs = 12000)
        val root = JSONObject(jsonText)
        val data = root.optJSONObject("data") ?: return null
        val title = data.optString("title").takeIf { it.isNotBlank() } ?: "TikTok Reel"

        if (quality.isAudioOnly) {
            val music = data.optString("music").takeIf { it.startsWith("http") }
            if (music != null) return ResolvedStream(title, music, "mp3")
        }
        val hdPlay = data.optString("hdplay").takeIf { it.startsWith("http") }
        val play = data.optString("play").takeIf { it.startsWith("http") }
        val mediaUrl = hdPlay ?: play ?: return null
        return ResolvedStream(title, mediaUrl, "mp4")
    }

    private fun resolveMetaDirect(url: String, platform: String): ResolvedStream? {
        val html = fetchText(
            url,
            timeoutMs = 12000,
            userAgent = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
        )

        val patterns = listOf(
            Regex(""""browser_native_hd_url"\s*:\s*"([^"]+)""""),
            Regex(""""playable_url_quality_hd"\s*:\s*"([^"]+)""""),
            Regex(""""browser_native_sd_url"\s*:\s*"([^"]+)""""),
            Regex(""""playable_url"\s*:\s*"([^"]+)""""),
            Regex(""""video_url"\s*:\s*"([^"]+)""""),
            Regex("""<meta[^>]+property="og:video"[^>]+content="([^"]+)"""")
        )

        for (pattern in patterns) {
            val match = pattern.find(html)?.groupValues?.getOrNull(1) ?: continue
            val clean = unescapeUrl(match)
            if (clean.startsWith("http")) {
                val title = Regex("""<title>([^<]+)</title>""").find(html)?.groupValues?.getOrNull(1)
                    ?.replace("&amp;", "&")
                    ?.take(60)
                    ?.ifBlank { "$platform Reel" } ?: "$platform Reel"
                return ResolvedStream(title, clean, "mp4")
            }
        }
        return null
    }

    private fun resolveViaCobalt(
        endpoint: String,
        url: String,
        platform: String,
        quality: DownloadQuality
    ): ResolvedStream? {
        val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10000
            readTimeout = 15000
            doOutput = true
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("User-Agent", "ReelDrop-Lite/1.0")
        }

        val qualityValue = when (quality) {
            DownloadQuality.BEST -> "max"
            DownloadQuality.P1080 -> "1080"
            DownloadQuality.P720 -> "720"
            DownloadQuality.P480 -> "480"
            DownloadQuality.AUDIO_MP3 -> "1080"
        }

        val payload = JSONObject().apply {
            put("url", url)
            put("videoQuality", qualityValue)
            put("downloadMode", if (quality.isAudioOnly) "audio" else "auto")
            put("audioFormat", "mp3")
        }.toString()

        conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }

        if (conn.responseCode !in 200..299) return null
        val respText = conn.inputStream.bufferedReader().use { it.readText() }
        val json = JSONObject(respText)
        val directUrl = json.optString("url").takeIf { it.startsWith("http") } ?: return null
        val filename = json.optString("filename").takeIf { it.isNotBlank() } ?: "$platform Reel"
        val ext = if (quality.isAudioOnly) "mp3" else "mp4"
        return ResolvedStream(filename.substringBeforeLast('.'), directUrl, ext)
    }

    private fun streamToFile(
        taskId: String,
        mediaUrl: String,
        dest: File,
        onProgress: (Int, Long) -> Unit
    ) {
        val conn = (URL(mediaUrl).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 15000
            readTimeout = 30000
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
            )
        }

        val totalBytes = conn.contentLengthLong
        var downloaded = 0L
        val startMs = System.currentTimeMillis()
        var lastPct = -1

        BufferedInputStream(conn.inputStream).use { input ->
            FileOutputStream(dest).use { output ->
                val buffer = ByteArray(32 * 1024)
                while (true) {
                    if (cancelledTasks.contains(taskId)) {
                        throw InterruptedException("Download cancelled")
                    }
                    val read = input.read(buffer)
                    if (read == -1) break
                    output.write(buffer, 0, read)
                    downloaded += read

                    if (totalBytes > 0) {
                        val pct = ((downloaded * 100) / totalBytes).toInt().coerceIn(0, 100)
                        if (pct != lastPct && (pct % 4 == 0 || pct == 100)) {
                            lastPct = pct
                            val elapsedSec = ((System.currentTimeMillis() - startMs) / 1000.0).coerceAtLeast(0.2)
                            val bytesPerSec = downloaded / elapsedSec
                            val eta = if (bytesPerSec > 0) ((totalBytes - downloaded) / bytesPerSec).toLong() else 0L
                            onProgress(pct, eta)
                        }
                    }
                }
            }
        }
        onProgress(100, 0L)
    }

    private fun fetchText(
        targetUrl: String,
        timeoutMs: Int,
        userAgent: String = "ReelDrop-Lite/1.0"
    ): String {
        val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("User-Agent", userAgent)
            setRequestProperty("Accept", "text/html,application/json,*/*")
        }
        return conn.inputStream.bufferedReader().use { it.readText() }
    }

    private fun unescapeUrl(raw: String): String {
        return raw
            .replace("\\/", "/")
            .replace("\\u0026", "&")
            .replace("&amp;", "&")
    }

    private fun loadCobaltEndpoints(context: Context): List<String> {
        return runCatching {
            val file = File(context.filesDir, CONFIG_FILE)
            val json = JSONObject(if (file.exists()) file.readText() else defaultConfigJson())
            val arr = json.optJSONArray("extractors") ?: return emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val ep = arr.optString(i)
                    if (ep.startsWith("http")) add(ep)
                }
            }
        }.getOrElse {
            Log.w(TAG, "Using fallback extractor config", it)
            emptyList()
        }
    }

    private fun defaultConfigJson(): String {
        return """
            {
              "version": 1,
              "extractors": [
                "https://api.cobalt.tools/"
              ]
            }
        """.trimIndent()
    }
}
