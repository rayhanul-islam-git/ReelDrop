package com.reeldrop.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private val Context.historyDataStore: DataStore<Preferences> by preferencesDataStore(name = "reeldrop_history")

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    SAVING,
    COMPLETED,
    FAILED,
    CANCELLED
}

data class DownloadItem(
    val id: String,
    val url: String,
    val platform: String,
    val title: String,
    val qualityLabel: String,
    val status: DownloadStatus,
    val progress: Int = 0,
    val contentUri: String? = null,
    val mimeType: String = "video/mp4",
    val errorMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

class DownloadHistoryStore(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val keyItems = stringPreferencesKey("items_json")

    private val _items = MutableStateFlow<List<DownloadItem>>(emptyList())
    val items: StateFlow<List<DownloadItem>> = _items.asStateFlow()

    init {
        scope.launch {
            val prefs = context.historyDataStore.data.first()
            val raw = prefs[keyItems]
            if (!raw.isNullOrBlank()) {
                _items.value = deserialize(raw)
            }
        }
    }

    fun upsert(item: DownloadItem) {
        val current = _items.value.toMutableList()
        val index = current.indexOfFirst { it.id == item.id }
        if (index >= 0) {
            current[index] = item
        } else {
            current.add(0, item)
        }
        val trimmed = current.take(100)
        _items.value = trimmed
        persist(trimmed)
    }

    fun update(id: String, transform: (DownloadItem) -> DownloadItem) {
        val current = _items.value.toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index >= 0) {
            current[index] = transform(current[index])
            _items.value = current
            if (current[index].status != DownloadStatus.DOWNLOADING) {
                persist(current)
            }
        }
    }

    fun remove(id: String) {
        val updated = _items.value.filterNot { it.id == id }
        _items.value = updated
        persist(updated)
    }

    fun clearHistory() {
        val activeOnly = _items.value.filter {
            it.status == DownloadStatus.QUEUED || it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.SAVING
        }
        _items.value = activeOnly
        persist(activeOnly)
    }

    private fun persist(list: List<DownloadItem>) {
        scope.launch {
            context.historyDataStore.edit { prefs ->
                prefs[keyItems] = serialize(list)
            }
        }
    }

    private fun serialize(list: List<DownloadItem>): String {
        val arr = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("url", item.url)
                put("platform", item.platform)
                put("title", item.title)
                put("qualityLabel", item.qualityLabel)
                put("status", item.status.name)
                put("progress", item.progress)
                put("contentUri", item.contentUri ?: "")
                put("mimeType", item.mimeType)
                put("errorMessage", item.errorMessage ?: "")
                put("createdAt", item.createdAt)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserialize(raw: String): List<DownloadItem> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val savedStatus = runCatching {
                        DownloadStatus.valueOf(obj.optString("status", "FAILED"))
                    }.getOrDefault(DownloadStatus.FAILED)
                    // Any in-flight item from a killed process becomes CANCELLED on cold start
                    val cleanStatus = when (savedStatus) {
                        DownloadStatus.QUEUED, DownloadStatus.DOWNLOADING, DownloadStatus.SAVING -> DownloadStatus.CANCELLED
                        else -> savedStatus
                    }
                    add(
                        DownloadItem(
                            id = obj.optString("id"),
                            url = obj.optString("url"),
                            platform = obj.optString("platform", "Video"),
                            title = obj.optString("title", "Reel"),
                            qualityLabel = obj.optString("qualityLabel", "Best"),
                            status = cleanStatus,
                            progress = obj.optInt("progress", 0),
                            contentUri = obj.optString("contentUri").takeIf { it.isNotBlank() },
                            mimeType = obj.optString("mimeType", "video/mp4"),
                            errorMessage = obj.optString("errorMessage").takeIf { it.isNotBlank() },
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
