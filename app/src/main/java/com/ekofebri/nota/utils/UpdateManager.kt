package com.ekofebri.nota.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.Html
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedInputStream
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale

data class AppUpdateInfo(
    val hasUpdate: Boolean,
    val currentVersion: String,
    val latestVersion: String,
    val releaseTitle: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSize: Long = 0L,
    val releasePageUrl: String,
    val publishedAt: String = ""
)

sealed class UpdateDownloadState {
    data object Idle : UpdateDownloadState()
    data class Downloading(
        val progress: Int,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateDownloadState()
    data class Downloaded(val file: File) : UpdateDownloadState()
    data class Installing(val file: File) : UpdateDownloadState()
    data class Error(val message: String) : UpdateDownloadState()
}

object UpdateManager {

    /**
     * Membandingkan dua string versi semantik (misal: "1.5.1" vs "1.5.0", atau "v2.0.0" vs "1.9.9").
     * Mengembalikan true jika [latest] lebih baru dibanding [current].
     */
    fun isNewerVersion(latest: String, current: String): Boolean {
        try {
            val cleanLatest = latest.trim().dropWhile { !it.isDigit() }
            val cleanCurrent = current.trim().dropWhile { !it.isDigit() }

            val latestParts = cleanLatest.split(".")
                .mapNotNull { part -> part.filter { it.isDigit() }.takeIf { it.isNotEmpty() }?.toIntOrNull() }
            val currentParts = cleanCurrent.split(".")
                .mapNotNull { part -> part.filter { it.isDigit() }.takeIf { it.isNotEmpty() }?.toIntOrNull() }

            val maxLen = maxOf(latestParts.size, currentParts.size)
            for (i in 0 until maxLen) {
                val l = latestParts.getOrElse(i) { 0 }
                val c = currentParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }
        } catch (e: Exception) {
            return latest.trim() != current.trim()
        }
        return false
    }

    private data class AtomReleaseEntry(
        val tag: String,
        val title: String,
        val updated: String,
        val notes: String
    )

    private data class WebApkAsset(
        val downloadUrl: String,
        val fileName: String,
        val sizeBytes: Long
    )

    /**
     * Mengecek pembaruan langsung dari halaman Web GitHub Releases (tanpa API GitHub & tanpa batas kuota).
     */
    suspend fun checkUpdateFromGitHub(
        repo: String,
        currentVersion: String
    ): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        val cleanRepo = repo.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removeSuffix("/")
        if (!cleanRepo.contains("/") || cleanRepo.split("/").size != 2) {
            return@withContext Result.failure(
                IllegalArgumentException("Format repository harus 'username/nama-repo' (contoh: ekofebri01/nota)")
            )
        }

        try {
            val atomEntries = fetchAtomReleases(cleanRepo)
            val resolvedTagResult = resolveLatestTagFromWeb(cleanRepo)
            val resolvedTag = resolvedTagResult.getOrElse { err ->
                val atomTag = atomEntries.firstOrNull()?.tag
                if (!atomTag.isNullOrBlank()) {
                    atomTag
                } else {
                    return@withContext Result.failure(err)
                }
            }

            if (resolvedTag.isBlank()) {
                return@withContext Result.failure(
                    IllegalStateException("Belum ada Release publik yang ditemukan di GitHub: $cleanRepo")
                )
            }

            val encodedTag = URLEncoder.encode(resolvedTag, "UTF-8").replace("+", "%20")
            val releasePageUrl = "https://github.com/$cleanRepo/releases/tag/$encodedTag"

            val matchingAtom = atomEntries.firstOrNull {
                it.tag.equals(resolvedTag, ignoreCase = true)
            } ?: atomEntries.firstOrNull()

            val apkAsset = fetchApkAssetFromWeb(cleanRepo, encodedTag)

            val releaseTitle = matchingAtom?.title?.takeIf { it.isNotBlank() }
                ?: "Nota Kasir Pro $resolvedTag"
            val releaseNotes = matchingAtom?.notes?.takeIf { it.isNotBlank() }
                ?: "Pembaruan versi $resolvedTag tersedia di GitHub Releases."
            val publishedAt = matchingAtom?.updated.orEmpty()

            val hasUpdate = isNewerVersion(resolvedTag, currentVersion)

            val updateInfo = AppUpdateInfo(
                hasUpdate = hasUpdate,
                currentVersion = currentVersion,
                latestVersion = resolvedTag,
                releaseTitle = releaseTitle,
                releaseNotes = releaseNotes,
                apkDownloadUrl = apkAsset?.downloadUrl,
                apkFileName = apkAsset?.fileName,
                apkSize = apkAsset?.sizeBytes ?: 0L,
                releasePageUrl = releasePageUrl,
                publishedAt = publishedAt
            )

            Result.success(updateInfo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun resolveLatestTagFromWeb(cleanRepo: String): Result<String> {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL("https://github.com/$cleanRepo/releases/latest")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                setRequestProperty("Accept", "text/html,application/xhtml+xml")
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) NotaKasirPro")
                connectTimeout = 10000
                readTimeout = 10000
            }

            val responseCode = connection.responseCode
            if (responseCode == 404) {
                return Result.failure(
                    IllegalStateException("Belum ada Release publik yang ditemukan di GitHub: $cleanRepo")
                )
            }
            if (responseCode !in 200..399) {
                return Result.failure(
                    IllegalStateException("Gagal menghubungi GitHub Releases (Kode: $responseCode)")
                )
            }

            val finalUrl = connection.url?.toString().orEmpty()
            val tagFromUrl = extractTagFromReleaseUrl(finalUrl)
            if (tagFromUrl.isNotBlank()) {
                return Result.success(tagFromUrl)
            }

            val html = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            val tagRegex = Regex("""/${Regex.escape(cleanRepo)}/releases/tag/([^"'?#<\s]+)""")
            val tagFromHtml = tagRegex.find(html)?.groupValues?.getOrNull(1)
                ?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrDefault(it) }
                ?.trim()
                .orEmpty()

            if (tagFromHtml.isNotBlank()) {
                Result.success(tagFromHtml)
            } else {
                Result.failure(
                    IllegalStateException("Belum ada Release publik yang ditemukan di GitHub: $cleanRepo")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    private fun extractTagFromReleaseUrl(url: String): String {
        val marker = "/releases/tag/"
        val idx = url.indexOf(marker)
        if (idx < 0) return ""
        val raw = url.substring(idx + marker.length)
            .substringBefore("?")
            .substringBefore("#")
            .trim()
        return if (raw.isBlank()) "" else runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
    }

    private fun fetchApkAssetFromWeb(cleanRepo: String, encodedTag: String): WebApkAsset? {
        val urlsToTry = listOf(
            "https://github.com/$cleanRepo/releases/expanded_assets/$encodedTag",
            "https://github.com/$cleanRepo/releases/tag/$encodedTag"
        )
        for (targetUrl in urlsToTry) {
            val html = fetchWebText(targetUrl, "text/html,application/xhtml+xml") ?: continue
            val parsed = parseApkAssetFromHtml(html, cleanRepo)
            if (parsed != null) return parsed
        }
        return null
    }

    private fun parseApkAssetFromHtml(html: String, cleanRepo: String): WebApkAsset? {
        val linkRegex = Regex(
            pattern = """href=["']([^"']*?/releases/download/[^"']+\.apk)["']""",
            option = RegexOption.IGNORE_CASE
        )
        val match = linkRegex.find(html) ?: return null
        val rawHref = match.groupValues.getOrNull(1)?.replace("&amp;", "&")?.trim().orEmpty()
        if (rawHref.isBlank()) return null

        val fullUrl = when {
            rawHref.startsWith("http://", ignoreCase = true) ||
                rawHref.startsWith("https://", ignoreCase = true) -> rawHref
            rawHref.startsWith("/") -> "https://github.com$rawHref"
            else -> "https://github.com/$cleanRepo/$rawHref"
        }

        val rawName = fullUrl.substringAfterLast("/").substringBefore("?")
        val fileName = runCatching { URLDecoder.decode(rawName, "UTF-8") }.getOrDefault(rawName)
            .ifBlank { "Nota-Kasir-Pro.apk" }

        // Perkiraan ukuran file dari potongan HTML setelah tautan aset (misal: "12.4 MB")
        val snippetAfterLink = html.substring(match.range.first, (match.range.last + 500).coerceAtMost(html.length))
        val sizeBytes = parseApproximateAssetSize(snippetAfterLink)

        return WebApkAsset(
            downloadUrl = fullUrl,
            fileName = fileName,
            sizeBytes = sizeBytes
        )
    }

    private fun parseApproximateAssetSize(snippet: String): Long {
        val sizeRegex = Regex("""(\d+(?:[.,]\d+)?)\s*(GB|MB|KB|Bytes)\b""", RegexOption.IGNORE_CASE)
        val match = sizeRegex.find(snippet) ?: return 0L
        val num = match.groupValues[1].replace(",", ".").toDoubleOrNull() ?: return 0L
        return when (match.groupValues[2].uppercase(Locale.US)) {
            "GB" -> (num * 1024.0 * 1024.0 * 1024.0).toLong()
            "MB" -> (num * 1024.0 * 1024.0).toLong()
            "KB" -> (num * 1024.0).toLong()
            else -> num.toLong()
        }
    }

    private fun fetchAtomReleases(cleanRepo: String): List<AtomReleaseEntry> {
        val xmlText = fetchWebText(
            "https://github.com/$cleanRepo/releases.atom",
            "application/atom+xml,application/xml,text/xml"
        ) ?: return emptyList()

        return try {
            val entries = mutableListOf<AtomReleaseEntry>()
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(StringReader(xmlText))

            var inEntry = false
            var currentTag = ""
            var entryId = ""
            var entryLink = ""
            var entryTitle = ""
            var entryUpdated = ""
            var entryContent = ""

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        currentTag = parser.name.orEmpty().lowercase(Locale.US)
                        if (currentTag == "entry") {
                            inEntry = true
                            entryId = ""
                            entryLink = ""
                            entryTitle = ""
                            entryUpdated = ""
                            entryContent = ""
                        } else if (inEntry && currentTag == "link") {
                            val href = parser.getAttributeValue(null, "href").orEmpty()
                            if (href.isNotBlank()) entryLink = href
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inEntry) {
                            val text = parser.text.orEmpty()
                            when (currentTag) {
                                "id" -> entryId += text
                                "title" -> entryTitle += text
                                "updated" -> entryUpdated += text
                                "content" -> entryContent += text
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        val closed = parser.name.orEmpty().lowercase(Locale.US)
                        if (closed == "entry" && inEntry) {
                            val tagFromLink = extractTagFromReleaseUrl(entryLink)
                            val tagFromId = entryId.trim().substringAfterLast("/").trim()
                            val resolved = tagFromLink.ifBlank { tagFromId }
                            if (resolved.isNotBlank()) {
                                entries += AtomReleaseEntry(
                                    tag = resolved,
                                    title = entryTitle.trim(),
                                    updated = entryUpdated.trim(),
                                    notes = cleanHtmlToReleaseNotes(entryContent)
                                )
                            }
                            inEntry = false
                        }
                        currentTag = ""
                    }
                }
                eventType = parser.next()
            }
            entries
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun cleanHtmlToReleaseNotes(rawHtml: String): String {
        if (rawHtml.isBlank()) return ""
        val structured = rawHtml
            .replace(Regex("(?i)<li[^>]*>"), "\n• ")
            .replace(Regex("(?i)<br\\s*/?>"), "\n")
            .replace(Regex("(?i)</(p|div|li|h[1-6]|tr)>"), "\n")
        val plain = Html.fromHtml(structured, Html.FROM_HTML_MODE_LEGACY).toString()
        return plain
            .lines()
            .map { it.trimEnd() }
            .joinToString("\n")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun fetchWebText(targetUrl: String, acceptHeader: String): String? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(targetUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                setRequestProperty("Accept", acceptHeader)
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) NotaKasirPro")
                connectTimeout = 10000
                readTimeout = 10000
            }
            if (connection.responseCode !in 200..299) return null
            BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    /**
     * Mengunduh APK secara penuh di dalam aplikasi dengan dukungan progress real-time & pembatalan.
     */
    suspend fun downloadApkToInternalStorage(
        context: Context,
        downloadUrl: String,
        fileName: String,
        expectedSize: Long = 0L,
        onProgress: (progress: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        val updatesDir = File(context.cacheDir, "updates").apply { if (!exists()) mkdirs() }
        val safeFileName = if (fileName.endsWith(".apk", ignoreCase = true)) fileName else "$fileName.apk"
        val tempFile = File(updatesDir, "$safeFileName.tmp")
        val targetFile = File(updatesDir, safeFileName)

        try {
            cleanupOldApks(context)
            updatesDir.mkdirs()

            val url = URL(downloadUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "NotaKasirPro-Android-App")
                connectTimeout = 15000
                readTimeout = 30000
                connect()
            }

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Gagal mengunduh file (HTTP $responseCode)")
                )
            }

            val contentLength = connection.contentLength.toLong().let {
                if (it > 0L) it else expectedSize
            }

            BufferedInputStream(connection.inputStream).use { input ->
                FileOutputStream(tempFile).use { output ->
                    val data = ByteArray(8192)
                    var total = 0L
                    var count: Int
                    var lastProgress = -1
                    var lastBytesEmit = 0L

                    while (input.read(data).also { count = it } != -1) {
                        currentCoroutineContext().ensureActive()
                        total += count.toLong()
                        output.write(data, 0, count)

                        val progress = if (contentLength > 0L) {
                            ((total * 100L) / contentLength).toInt().coerceIn(0, 100)
                        } else {
                            0
                        }
                        if (progress != lastProgress || (total - lastBytesEmit) >= 65536L) {
                            lastProgress = progress
                            lastBytesEmit = total
                            onProgress(progress, total, contentLength)
                        }
                    }
                    output.flush()
                    onProgress(100, total, if (contentLength > 0L) contentLength else total)
                }
            }

            if (!tempFile.exists() || tempFile.length() < 100_000L) {
                tempFile.delete()
                return@withContext Result.failure(
                    IllegalStateException("File APK yang diunduh tidak valid atau korup.")
                )
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            Result.success(targetFile)
        } catch (e: kotlinx.coroutines.CancellationException) {
            tempFile.delete()
            targetFile.delete()
            throw e
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    fun cleanupOldApks(context: Context) {
        try {
            val updatesDir = File(context.cacheDir, "updates")
            if (updatesDir.exists()) {
                updatesDir.listFiles()?.forEach { it.delete() }
            }
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".apk", ignoreCase = true) ||
                        file.name.endsWith(".bin", ignoreCase = true) ||
                        file.name.endsWith(".tmp", ignoreCase = true))
                ) {
                    file.delete()
                }
            }
            context.getExternalFilesDir(null)?.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".apk", ignoreCase = true) ||
                        file.name.endsWith(".bin", ignoreCase = true))
                ) {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Buka Pengaturan > Aplikasi > Nota Kasir Pro > Instal apl yang tidak dikenal",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun installApk(context: Context, file: File): Boolean {
        return try {
            if (!file.exists() || file.length() == 0L) {
                Toast.makeText(context, "File APK tidak ditemukan. Silakan unduh ulang.", Toast.LENGTH_SHORT).show()
                return false
            }
            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            // Tandai file agar otomatis dibersihkan saat aplikasi keluar / dibuka ulang setelah update
            file.deleteOnExit()
            true
        } catch (e: Exception) {
            Toast.makeText(context, "Gagal memulai instalasi: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            false
        }
    }

    /**
     * Membuka URL di browser eksternal (hanya fallback jika rilis GitHub tidak melampirkan APK).
     */
    fun openBrowser(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Tidak dapat membuka browser: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
