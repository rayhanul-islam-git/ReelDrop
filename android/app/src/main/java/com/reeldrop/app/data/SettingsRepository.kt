package com.reeldrop.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "reeldrop_settings")

enum class DownloadQuality(
    val label: String,
    val shortLabel: String,
    val description: String,
    val formatSelector: String,
    val isAudioOnly: Boolean = false
) {
    BEST(
        label = "Best Quality (Auto)",
        shortLabel = "Best",
        description = "Highest available resolution & audio (MP4)",
        formatSelector = "bestvideo[ext=mp4]+bestaudio[ext=m4a]/best[ext=mp4]/best"
    ),
    P1080(
        label = "1080p Full HD",
        shortLabel = "1080p",
        description = "Crisp Full HD up to 1080p",
        formatSelector = "bestvideo[height<=1080][ext=mp4]+bestaudio[ext=m4a]/best[height<=1080][ext=mp4]/best[height<=1080]/best"
    ),
    P720(
        label = "720p HD",
        shortLabel = "720p",
        description = "Balanced quality and fast downloads",
        formatSelector = "bestvideo[height<=720][ext=mp4]+bestaudio[ext=m4a]/best[height<=720][ext=mp4]/best[height<=720]/best"
    ),
    P480(
        label = "480p Data Saver",
        shortLabel = "480p",
        description = "Smaller file size for mobile data",
        formatSelector = "bestvideo[height<=480][ext=mp4]+bestaudio[ext=m4a]/best[height<=480][ext=mp4]/best[height<=480]/best"
    ),
    AUDIO_MP3(
        label = "Audio Only (MP3)",
        shortLabel = "MP3",
        description = "Extracts clean audio track as MP3",
        formatSelector = "bestaudio/best",
        isAudioOnly = true
    );

    companion object {
        fun fromName(name: String?): DownloadQuality {
            return entries.firstOrNull { it.name == name } ?: BEST
        }
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Night");

    companion object {
        fun fromName(name: String?): ThemeMode {
            return entries.firstOrNull { it.name == name } ?: SYSTEM
        }
    }
}

data class UserSettings(
    val quality: DownloadQuality = DownloadQuality.BEST,
    val autoDownloadOnShare: Boolean = true,
    val wifiOnly: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val galleryFolder: String = "ReelDrop"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val QUALITY = stringPreferencesKey("download_quality")
        val AUTO_DOWNLOAD = booleanPreferencesKey("auto_download_on_share")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val GALLERY_FOLDER = stringPreferencesKey("gallery_folder")
    }

    val settingsFlow: Flow<UserSettings> = context.settingsDataStore.data.map { prefs ->
        UserSettings(
            quality = DownloadQuality.fromName(prefs[Keys.QUALITY]),
            autoDownloadOnShare = prefs[Keys.AUTO_DOWNLOAD] ?: true,
            wifiOnly = prefs[Keys.WIFI_ONLY] ?: false,
            themeMode = ThemeMode.fromName(prefs[Keys.THEME_MODE]),
            galleryFolder = prefs[Keys.GALLERY_FOLDER]?.takeIf { it.isNotBlank() } ?: "ReelDrop"
        )
    }

    suspend fun getCurrentSettings(): UserSettings = settingsFlow.first()

    suspend fun setQuality(quality: DownloadQuality) {
        context.settingsDataStore.edit { it[Keys.QUALITY] = quality.name }
    }

    suspend fun setAutoDownloadOnShare(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_DOWNLOAD] = enabled }
    }

    suspend fun setWifiOnly(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.WIFI_ONLY] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setGalleryFolder(folder: String) {
        val sanitized = folder.trim().replace(Regex("[^a-zA-Z0-9_\\- ]"), "").ifBlank { "ReelDrop" }
        context.settingsDataStore.edit { it[Keys.GALLERY_FOLDER] = sanitized }
    }
}
