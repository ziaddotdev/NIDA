package com.ziadev.nida.download

import android.content.Context
import androidx.compose.runtime.Immutable
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

data class CachedAdhanEntry(
    val key: String,
    val urlOrUri: String,
    val fileName: String,
    val sha256: String,
    val bytes: Long,
    val durationMs: Long,
    val fetchedAtMs: Long,
    val etag: String? = null,
    val isLocalImport: Boolean = false
)

enum class SourceDownloadState {
    READY,
    DOWNLOADING,
    MISSING,
    BROKEN_USING_CACHE,
    CHANGED_UPDATING
}

@Immutable
data class AdhanCacheSnapshot(
    val entries: List<CachedAdhanEntry> = emptyList(),
    val activeState: SourceDownloadState = SourceDownloadState.MISSING,
    val progressPercent: Int = 0,
    val lastError: String? = null
) {
    val totalBytes: Long get() = entries.sumOf { it.bytes }
}

/**
 * Manages cached adhan audio files in filesDir/adhan/.
 * Enforces max 25 MB / 3 files LRU eviction (§6.3) and integrity verification (> 10s duration).
 */
class AdhanCache(private val context: Context) {

    val cacheDir: File = File(context.filesDir, "adhan").apply { mkdirs() }
    private val indexFile: File = File(cacheDir, "index.json")

    private val _snapshot = MutableStateFlow(loadSnapshot())
    val snapshot: StateFlow<AdhanCacheSnapshot> = _snapshot.asStateFlow()

    companion object {
        const val MAX_CACHE_BYTES = 25L * 1024L * 1024L
        const val MAX_CACHED_FILES = 3
        const val MIN_DURATION_MS = 10_000L

        fun sha1Hex(input: String): String {
            val md = MessageDigest.getInstance("SHA-1")
            return md.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
        }

        fun sha256File(file: File): String {
            val md = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    md.update(buf, 0, read)
                }
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }
    }

    fun fileFor(entry: CachedAdhanEntry): File = File(cacheDir, entry.fileName)

    fun partFileFor(key: String, ext: String): File = File(cacheDir, "$key.$ext.part")

    fun finalFileFor(key: String, ext: String): File = File(cacheDir, "$key.$ext")

    fun findEntryForUrl(urlOrUri: String): CachedAdhanEntry? {
        val key = sha1Hex(urlOrUri)
        return _snapshot.value.entries.firstOrNull { it.key == key && fileFor(it).exists() }
    }

    /**
     * Fixed fallback chain per §6.5:
     * 1. Cached file for the selected source
     * 2. Last good cached file
     * 3. Caller falls back to bundled 4s takbir_fallback.wav in res/raw
     */
    fun resolvePlayableFile(preferredUrlOrUri: String?): File? {
        val entries = _snapshot.value.entries.filter { fileFor(it).exists() && fileFor(it).length() > 0 }
        if (!preferredUrlOrUri.isNullOrBlank()) {
            val preferred = entries.firstOrNull { it.key == sha1Hex(preferredUrlOrUri) }
            if (preferred != null) return fileFor(preferred)
        }
        val mostRecent = entries.maxByOrNull { it.fetchedAtMs }
        return mostRecent?.let { fileFor(it) }
    }

    fun updateState(state: SourceDownloadState, progressPercent: Int = 0, error: String? = null) {
        _snapshot.value = _snapshot.value.copy(
            activeState = state,
            progressPercent = progressPercent.coerceIn(0, 100),
            lastError = error
        )
    }

    fun verifyAudioDurationMs(file: File): Long? {
        if (!file.exists() || file.length() == 0L) return null
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durStr?.toLongOrNull()
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    @Synchronized
    fun recordVerifiedEntry(entry: CachedAdhanEntry, state: SourceDownloadState = SourceDownloadState.READY) {
        val current = _snapshot.value.entries.toMutableList()
        current.removeAll { it.key == entry.key }
        current.add(entry)
        val evicted = evictIfNeeded(current, protectKey = entry.key)
        saveEntries(evicted)
        _snapshot.value = AdhanCacheSnapshot(
            entries = evicted,
            activeState = state,
            progressPercent = 100,
            lastError = null
        )
    }

    private fun evictIfNeeded(entries: List<CachedAdhanEntry>, protectKey: String): List<CachedAdhanEntry> {
        val list = entries.sortedByDescending { it.fetchedAtMs }.toMutableList()
        while (list.size > MAX_CACHED_FILES || list.sumOf { it.bytes } > MAX_CACHE_BYTES) {
            val candidate = list.lastOrNull { it.key != protectKey } ?: break
            runCatching { fileFor(candidate).delete() }
            list.remove(candidate)
        }
        return list
    }

    @Synchronized
    fun clearAll() {
        _snapshot.value.entries.forEach { entry ->
            runCatching { fileFor(entry).delete() }
        }
        cacheDir.listFiles()?.forEach { f ->
            if (f.name != "index.json") runCatching { f.delete() }
        }
        saveEntries(emptyList())
        _snapshot.value = AdhanCacheSnapshot(
            entries = emptyList(),
            activeState = SourceDownloadState.MISSING,
            progressPercent = 0,
            lastError = null
        )
    }

    /**
     * Imports a user-selected audio document via ACTION_OPEN_DOCUMENT into private cache (§6.6).
     */
    suspend fun importLocalAudio(uri: Uri): Result<CachedAdhanEntry> = withContext(Dispatchers.IO) {
        runCatching {
            val key = sha1Hex("local:$uri")
            val part = partFileFor(key, "audio")
            val dest = finalFileFor(key, "audio")

            val resolver = context.contentResolver
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(part).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_CACHE_BYTES) {
                            throw IllegalStateException("حجم الملف أكبر من 25 ميجا.")
                        }
                        output.write(buf, 0, read)
                    }
                }
            } ?: throw IllegalStateException("مش قادرين نقرا الملف.")

            val durationMs = verifyAudioDurationMs(part)
            if (durationMs == null || durationMs < MIN_DURATION_MS) {
                part.delete()
                throw IllegalStateException("الملف مش صوت صالح أو مدته أقل من 10 ثواني.")
            }

            val sha256 = sha256File(part)
            if (dest.exists()) dest.delete()
            if (!part.renameTo(dest)) {
                part.copyTo(dest, overwrite = true)
                part.delete()
            }

            val entry = CachedAdhanEntry(
                key = key,
                urlOrUri = uri.toString(),
                fileName = dest.name,
                sha256 = sha256,
                bytes = dest.length(),
                durationMs = durationMs,
                fetchedAtMs = System.currentTimeMillis(),
                isLocalImport = true
            )
            recordVerifiedEntry(entry, SourceDownloadState.READY)
            entry
        }
    }

    private fun loadSnapshot(): AdhanCacheSnapshot {
        if (!indexFile.exists()) return AdhanCacheSnapshot()
        return runCatching {
            val json = JSONArray(indexFile.readText())
            val list = buildList {
                for (i in 0 until json.length()) {
                    val obj = json.getJSONObject(i)
                    val entry = CachedAdhanEntry(
                        key = obj.getString("key"),
                        urlOrUri = obj.getString("urlOrUri"),
                        fileName = obj.getString("fileName"),
                        sha256 = obj.getString("sha256"),
                        bytes = obj.getLong("bytes"),
                        durationMs = obj.optLong("durationMs", 0L),
                        fetchedAtMs = obj.getLong("fetchedAtMs"),
                        etag = obj.optString("etag").takeIf { it.isNotBlank() },
                        isLocalImport = obj.optBoolean("isLocalImport", false)
                    )
                    if (File(cacheDir, entry.fileName).exists()) add(entry)
                }
            }
            AdhanCacheSnapshot(
                entries = list,
                activeState = if (list.isNotEmpty()) SourceDownloadState.READY else SourceDownloadState.MISSING
            )
        }.getOrDefault(AdhanCacheSnapshot())
    }

    private fun saveEntries(entries: List<CachedAdhanEntry>) {
        val arr = JSONArray()
        for (e in entries) {
            arr.put(
                JSONObject().apply {
                    put("key", e.key)
                    put("urlOrUri", e.urlOrUri)
                    put("fileName", e.fileName)
                    put("sha256", e.sha256)
                    put("bytes", e.bytes)
                    put("durationMs", e.durationMs)
                    put("fetchedAtMs", e.fetchedAtMs)
                    put("etag", e.etag ?: "")
                    put("isLocalImport", e.isLocalImport)
                }
            )
        }
        runCatching { indexFile.writeText(arr.toString()) }
    }
}
