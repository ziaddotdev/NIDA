package com.ziadev.nida.download

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

sealed class DownloadOutcome {
    data class Verified(val entry: CachedAdhanEntry, val contentChanged: Boolean) : DownloadOutcome()
    data class Failed(val reasonAr: String, val hasCachedFallback: Boolean) : DownloadOutcome()
}

/**
 * Resumable OkHttp downloader obeying spec §6.3 & §6.4:
 * - Writes to <name>.part, never touches the good cached file until verified.
 * - Uses Range header when resuming a partial file.
 * - Checks Content-Length and MediaMetadataRetriever duration > 10s.
 * - Detects silent content changes via SHA-256.
 */
class AdhanDownloader(private val cache: AdhanCache) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun downloadAndVerify(url: String, extension: String = "mp3"): DownloadOutcome =
        withContext(Dispatchers.IO) {
            val existing = cache.findEntryForUrl(url)
            val fallbackAvailable = cache.resolvePlayableFile(url) != null

            if (!url.startsWith("https://") && !url.startsWith("http://")) {
                return@withContext DownloadOutcome.Failed("الرابط لازم يبدأ بـ https://", fallbackAvailable)
            }

            cache.updateState(SourceDownloadState.DOWNLOADING, progressPercent = 0)
            val key = AdhanCache.sha1Hex(url)
            val partFile = cache.partFileFor(key, extension)
            val finalFile = cache.finalFileFor(key, extension)

            try {
                val existingPartLen = if (partFile.exists()) partFile.length() else 0L
                val requestBuilder = Request.Builder().url(url)
                if (existingPartLen > 0L) {
                    requestBuilder.header("Range", "bytes=$existingPartLen-")
                }

                client.newCall(requestBuilder.build()).execute().use { response ->
                    if (!response.isSuccessful && response.code != 206) {
                        val state = if (fallbackAvailable) {
                            SourceDownloadState.BROKEN_USING_CACHE
                        } else {
                            SourceDownloadState.MISSING
                        }
                        cache.updateState(state, 0, "HTTP ${response.code}")
                        return@withContext DownloadOutcome.Failed(
                            "المصدر رجّع خطأ (${response.code}).",
                            fallbackAvailable
                        )
                    }

                    val body = response.body ?: run {
                        cache.updateState(
                            if (fallbackAvailable) SourceDownloadState.BROKEN_USING_CACHE else SourceDownloadState.MISSING,
                            0,
                            "رد فاضي"
                        )
                        return@withContext DownloadOutcome.Failed("رد السيرفر فاضي.", fallbackAvailable)
                    }

                    val isResumed = response.code == 206
                    val append = isResumed && existingPartLen > 0L
                    val bodyLen = body.contentLength()
                    val expectedTotal = when {
                        bodyLen <= 0L -> -1L
                        append -> existingPartLen + bodyLen
                        else -> bodyLen
                    }

                    if (expectedTotal > AdhanCache.MAX_CACHE_BYTES) {
                        partFile.delete()
                        return@withContext DownloadOutcome.Failed(
                            "حجم الملف أكبر من الحد المسموح (25 ميجا).",
                            fallbackAvailable
                        )
                    }

                    var written = if (append) existingPartLen else 0L
                    body.byteStream().use { input ->
                        FileOutputStream(partFile, append).use { output ->
                            val buf = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buf)
                                if (read <= 0) break
                                written += read
                                if (written > AdhanCache.MAX_CACHE_BYTES) {
                                    partFile.delete()
                                    return@withContext DownloadOutcome.Failed(
                                        "الملف تعدى 25 ميجا.",
                                        fallbackAvailable
                                    )
                                }
                                output.write(buf, 0, read)
                                if (expectedTotal > 0L) {
                                    val pct = ((written * 100L) / expectedTotal).toInt().coerceIn(0, 99)
                                    cache.updateState(SourceDownloadState.DOWNLOADING, pct)
                                }
                            }
                        }
                    }

                    if (expectedTotal > 0L && partFile.length() != expectedTotal) {
                        val state = if (fallbackAvailable) {
                            SourceDownloadState.BROKEN_USING_CACHE
                        } else {
                            SourceDownloadState.MISSING
                        }
                        cache.updateState(state, 0, "الملف غير مكتمل")
                        return@withContext DownloadOutcome.Failed("التنزيل ما اكتملش.", fallbackAvailable)
                    }

                    val durationMs = cache.verifyAudioDurationMs(partFile)
                    if (durationMs == null || durationMs < AdhanCache.MIN_DURATION_MS) {
                        partFile.delete()
                        val state = if (fallbackAvailable) {
                            SourceDownloadState.BROKEN_USING_CACHE
                        } else {
                            SourceDownloadState.MISSING
                        }
                        cache.updateState(state, 0, "ملف غير صالح")
                        return@withContext DownloadOutcome.Failed(
                            "الملف مش صوت صالح أو مدته أقل من 10 ثواني.",
                            fallbackAvailable
                        )
                    }

                    val sha256 = AdhanCache.sha256File(partFile)
                    val changed = existing != null && existing.sha256 != sha256
                    val etag = response.header("ETag")

                    // Atomic promotion only after full integrity verification.
                    val tmpBackup = if (finalFile.exists()) finalFile.resolveSibling("${finalFile.name}.bak") else null
                    if (tmpBackup != null && finalFile.renameTo(tmpBackup)) {
                        // Old file safely held until new file lands
                    }
                    val renamed = partFile.renameTo(finalFile)
                    if (!renamed) {
                        partFile.copyTo(finalFile, overwrite = true)
                        partFile.delete()
                    }
                    tmpBackup?.delete()

                    val entry = CachedAdhanEntry(
                        key = key,
                        urlOrUri = url,
                        fileName = finalFile.name,
                        sha256 = sha256,
                        bytes = finalFile.length(),
                        durationMs = durationMs,
                        fetchedAtMs = System.currentTimeMillis(),
                        etag = etag,
                        isLocalImport = false
                    )
                    cache.recordVerifiedEntry(
                        entry,
                        if (changed) SourceDownloadState.CHANGED_UPDATING else SourceDownloadState.READY
                    )
                    DownloadOutcome.Verified(entry, changed)
                }
            } catch (e: Exception) {
                val state = if (fallbackAvailable) {
                    SourceDownloadState.BROKEN_USING_CACHE
                } else {
                    SourceDownloadState.MISSING
                }
                cache.updateState(state, 0, e.message)
                DownloadOutcome.Failed(
                    "مش قادرين ننزّل الملف دلوقتي. المواقيت شغالة عادي.",
                    fallbackAvailable
                )
            }
        }
}
