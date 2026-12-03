package com.reeldrop.app.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.reeldrop.app.ReelDropApp
import com.reeldrop.app.download.DownloadService
import com.reeldrop.app.download.UrlExtractor
import kotlinx.coroutines.runBlocking

/**
 * Transparent zero-UI activity triggered from Android's Share Sheet (Facebook, Instagram, TikTok, YouTube, etc.).
 * Immediately starts a background foreground-service download into the Gallery and closes itself so the user
 * never leaves their social app.
 */
class ShareReceiverActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sharedText = intent?.getStringExtra(Intent.EXTRA_TEXT)
            ?: intent?.getStringExtra(Intent.EXTRA_SUBJECT)
            ?: intent?.dataString

        val extractedUrl = UrlExtractor.extractFirstUrl(sharedText)

        if (extractedUrl.isNullOrBlank()) {
            Toast.makeText(this, "ReelDrop: No valid video link found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val settings = runBlocking {
            ReelDropApp.instance.settingsRepository.getCurrentSettings()
        }

        if (settings.autoDownloadOnShare) {
            val platform = UrlExtractor.detectPlatform(extractedUrl)
            DownloadService.enqueue(this, extractedUrl, settings.quality)
            Toast.makeText(
                this,
                "ReelDrop: Downloading $platform (${settings.quality.shortLabel}) to Gallery...",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            val openMain = Intent(this, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_PREFILL_URL, extractedUrl)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(openMain)
        }

        finish()
    }
}
