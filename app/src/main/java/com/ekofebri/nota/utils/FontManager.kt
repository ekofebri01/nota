package com.ekofebri.nota.utils

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.ekofebri.nota.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

@Serializable
data class DownloadedWebFont(
    val id: String,
    val name: String,
    val fileName: String,
    val sourceUrl: String = "",
    val downloadedAt: Long = System.currentTimeMillis()
)

sealed class FontDownloadState {
    object Idle : FontDownloadState()
    data class Downloading(val fontName: String) : FontDownloadState()
    data class Success(val font: DownloadedWebFont) : FontDownloadState()
    data class Error(val message: String) : FontDownloadState()
}

data class BuiltInFontOption(
    val id: String,
    val displayName: String,
    val category: String,
    val description: String,
    val fontFamily: FontFamily
)

data class WebCatalogFont(
    val name: String,
    val category: String,
    val description: String
)

object FontManager {
    const val DEFAULT_FONT_ID = "system_default"
    private const val FONTS_DIR = "custom_fonts"
    private const val LEGACY_ANDROID_UA =
        "Mozilla/5.0 (Linux; U; Android 4.0.3; ko-kr; LG-L160L Build/IML74K) AppleWebkit/534.30 (KHTML, like Gecko) Version/4.0 Mobile Safari/534.30"

    val builtInFonts: List<BuiltInFontOption> = listOf(
        BuiltInFontOption(
            id = DEFAULT_FONT_ID,
            displayName = "Default Sistem",
            category = "Sistem",
            description = "Font bawaan standar perangkat Android",
            fontFamily = FontFamily.SansSerif
        ),
        BuiltInFontOption(
            id = "bundled_plus_jakarta_sans",
            displayName = "Plus Jakarta Sans",
            category = "Modern Sans",
            description = "Modern, bersih, dan sangat nyaman dibaca",
            fontFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
        ),
        BuiltInFontOption(
            id = "bundled_poppins",
            displayName = "Poppins",
            category = "Modern Sans",
            description = "Geometris rapi dengan kesan kasir modern",
            fontFamily = FontFamily(Font(R.font.poppins, FontWeight.Normal))
        ),
        BuiltInFontOption(
            id = "bundled_inter",
            displayName = "Inter",
            category = "UI Tajam",
            description = "Angka & huruf sangat jelas untuk daftar transaksi",
            fontFamily = FontFamily(Font(R.font.inter, FontWeight.Normal))
        ),
        BuiltInFontOption(
            id = "bundled_montserrat",
            displayName = "Montserrat",
            category = "Tegas",
            description = "Karakter huruf kuat dan berwibawa",
            fontFamily = FontFamily(Font(R.font.montserrat, FontWeight.Normal))
        ),
        BuiltInFontOption(
            id = "bundled_roboto_mono",
            displayName = "Roboto Mono",
            category = "Kasir Mono",
            description = "Nuansa mesin kasir dan struk belanja klasik",
            fontFamily = FontFamily(Font(R.font.roboto_mono, FontWeight.Normal))
        ),
        BuiltInFontOption(
            id = "bundled_jetbrains_mono",
            displayName = "JetBrains Mono",
            category = "Tech Mono",
            description = "Monospace presisi dengan gaya futuristik",
            fontFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
        ),
        BuiltInFontOption(
            id = "bundled_playfair_display",
            displayName = "Playfair Display",
            category = "Elegan Serif",
            description = "Gaya serif klasik yang mewah dan berkelas",
            fontFamily = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
        )
    )

    val webCatalogFonts: List<WebCatalogFont> = listOf(
        WebCatalogFont("Outfit", "Modern Sans", "Bulat modern & futuristik"),
        WebCatalogFont("Nunito", "Friendly Sans", "Halus & ramah di mata"),
        WebCatalogFont("Space Grotesk", "Futuristik", "Gaya teknologi tegas"),
        WebCatalogFont("DM Sans", "Minimalis", "Ringkas & proporsional"),
        WebCatalogFont("Quicksand", "Rounded", "Lengkung lembut & ringan"),
        WebCatalogFont("Lora", "Serif", "Elegan & mudah dibaca"),
        WebCatalogFont("Ubuntu", "Humanist", "Khas, hangat & jelas"),
        WebCatalogFont("Fira Code", "Monospace", "Angka sejajar presisi"),
        WebCatalogFont("Oswald", "Condensed", "Tinggi, padat & hemat ruang"),
        WebCatalogFont("Caveat", "Tulisan Tangan", "Nuansa catatan nota manual")
    )

    fun getFontsDir(context: Context): File {
        return File(context.filesDir, FONTS_DIR).apply {
            if (!exists()) mkdirs()
        }
    }

    fun resolveFontFamily(
        context: Context,
        fontId: String,
        downloadedFonts: List<DownloadedWebFont>
    ): FontFamily {
        builtInFonts.find { it.id == fontId }?.let { return it.fontFamily }

        val downloaded = downloadedFonts.find { it.id == fontId } ?: return FontFamily.SansSerif
        return resolveDownloadedFontFamily(context, downloaded) ?: FontFamily.SansSerif
    }

    fun resolveDownloadedFontFamily(context: Context, font: DownloadedWebFont): FontFamily? {
        return try {
            val file = File(getFontsDir(context), font.fileName)
            if (file.exists() && file.length() > 1024L) {
                FontFamily(Font(file, FontWeight.Normal))
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun getFontDisplayName(fontId: String, downloadedFonts: List<DownloadedWebFont>): String {
        builtInFonts.find { it.id == fontId }?.let { return it.displayName }
        downloadedFonts.find { it.id == fontId }?.let { return it.name }
        return "Default Sistem"
    }

    fun deleteFontFile(context: Context, font: DownloadedWebFont) {
        try {
            val file = File(getFontsDir(context), font.fileName)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
            // ignore
        }
    }

    suspend fun downloadFontFromWeb(
        context: Context,
        rawInput: String,
        customName: String = ""
    ): Result<DownloadedWebFont> = withContext(Dispatchers.IO) {
        val input = rawInput.trim()
        if (input.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Masukkan nama font Google Fonts atau URL font (.ttf/.otf)."))
        }

        try {
            val resolvedSpec = resolveDownloadSpec(input, customName)
            val fontBytes: ByteArray
            val effectiveSourceUrl: String

            if (resolvedSpec.isDirectBinaryUrl) {
                effectiveSourceUrl = resolvedSpec.url
                fontBytes = fetchBytesWithRedirects(effectiveSourceUrl)
            } else {
                val cssText = String(fetchBytesWithRedirects(resolvedSpec.url), Charsets.UTF_8)
                val fontUrl = extractFontUrlFromCss(cssText)
                    ?: return@withContext Result.failure(
                        IllegalStateException("Font '${resolvedSpec.displayName}' tidak ditemukan di Google Fonts.")
                    )
                effectiveSourceUrl = fontUrl
                fontBytes = fetchBytesWithRedirects(fontUrl)
            }

            if (!isValidFontBytes(fontBytes)) {
                return@withContext Result.failure(
                    IllegalStateException("File yang diunduh bukan file font .ttf / .otf yang valid.")
                )
            }

            val fontsDir = getFontsDir(context)
            val slug = resolvedSpec.displayName
                .lowercase()
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "font_${System.currentTimeMillis()}" }

            val ext = if (fontBytes.size >= 4 &&
                fontBytes[0] == 'O'.code.toByte() &&
                fontBytes[1] == 'T'.code.toByte() &&
                fontBytes[2] == 'T'.code.toByte() &&
                fontBytes[3] == 'O'.code.toByte()
            ) "otf" else "ttf"

            val fileName = "web_${slug}.$ext"
            val tempFile = File(fontsDir, "tmp_${System.currentTimeMillis()}.$ext")
            val finalFile = File(fontsDir, fileName)

            tempFile.writeBytes(fontBytes)
            val typefaceOk = try {
                Typeface.createFromFile(tempFile) != null
            } catch (_: Exception) {
                false
            }
            if (!typefaceOk) {
                tempFile.delete()
                return@withContext Result.failure(
                    IllegalStateException("File font rusak atau tidak didukung oleh sistem Android.")
                )
            }

            if (finalFile.exists()) finalFile.delete()
            if (!tempFile.renameTo(finalFile)) {
                finalFile.writeBytes(fontBytes)
                tempFile.delete()
            }

            val fontId = "web_$slug"
            Result.success(
                DownloadedWebFont(
                    id = fontId,
                    name = resolvedSpec.displayName,
                    fileName = fileName,
                    sourceUrl = effectiveSourceUrl,
                    downloadedAt = System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            val msg = when {
                e.message?.contains("Unable to resolve host", ignoreCase = true) == true ->
                    "Tidak ada koneksi internet. Periksa jaringan Anda."
                e.message?.contains("HTTP 400") == true || e.message?.contains("HTTP 404") == true ->
                    "Font tidak ditemukan di server web. Periksa ejaan nama atau URL."
                else -> e.localizedMessage ?: "Gagal mengunduh font dari web."
            }
            Result.failure(IllegalStateException(msg))
        }
    }

    private data class DownloadSpec(
        val url: String,
        val displayName: String,
        val isDirectBinaryUrl: Boolean
    )

    private fun resolveDownloadSpec(input: String, customName: String): DownloadSpec {
        val trimmed = input.trim()
        val isHttpUrl = trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)

        if (!isHttpUrl) {
            val familyName = customName.trim().ifBlank { trimmed }
            val encoded = URLEncoder.encode(familyName, "UTF-8")
            return DownloadSpec(
                url = "https://fonts.googleapis.com/css2?family=$encoded&display=swap",
                displayName = familyName,
                isDirectBinaryUrl = false
            )
        }

        // Google Fonts specimen page: https://fonts.google.com/specimen/Space+Grotesk
        val specimenRegex = Regex("fonts\\.google\\.com/specimen/([^/?#]+)", RegexOption.IGNORE_CASE)
        val specimenMatch = specimenRegex.find(trimmed)
        if (specimenMatch != null) {
            val rawFamily = java.net.URLDecoder.decode(specimenMatch.groupValues[1], "UTF-8")
                .replace('+', ' ')
                .trim()
            val displayName = customName.trim().ifBlank { rawFamily }
            val encoded = URLEncoder.encode(rawFamily, "UTF-8")
            return DownloadSpec(
                url = "https://fonts.googleapis.com/css2?family=$encoded&display=swap",
                displayName = displayName,
                isDirectBinaryUrl = false
            )
        }

        // Google Fonts CSS URL
        if (trimmed.contains("fonts.googleapis.com/css", ignoreCase = true)) {
            val familyMatch = Regex("[?&]family=([^&:]+)", RegexOption.IGNORE_CASE).find(trimmed)
            val parsedName = familyMatch?.let {
                java.net.URLDecoder.decode(it.groupValues[1], "UTF-8").replace('+', ' ').trim()
            }.orEmpty()
            val displayName = customName.trim().ifBlank { parsedName.ifBlank { "Google Font" } }
            return DownloadSpec(
                url = trimmed,
                displayName = displayName,
                isDirectBinaryUrl = false
            )
        }

        // Direct .ttf / .otf / raw file URL
        val fileNameGuess = trimmed.substringBefore('?').substringAfterLast('/')
            .removeSuffix(".ttf")
            .removeSuffix(".otf")
            .removeSuffix(".TTF")
            .removeSuffix(".OTF")
            .replace(Regex("[-_]+"), " ")
            .trim()
        val displayName = customName.trim().ifBlank {
            fileNameGuess.ifBlank { "Custom Web Font" }
        }
        return DownloadSpec(
            url = trimmed,
            displayName = displayName,
            isDirectBinaryUrl = true
        )
    }

    private fun extractFontUrlFromCss(cssText: String): String? {
        val ttfRegex = Regex("""url\((['"]?)(https?://[^)'"\s]+\.(?:ttf|otf)(?:\?[^)'"\s]*)?)\1\)""", RegexOption.IGNORE_CASE)
        ttfRegex.find(cssText)?.let { return it.groupValues[2] }

        val anyUrlRegex = Regex("""url\((['"]?)(https?://[^)'"\s]+)\1\)""", RegexOption.IGNORE_CASE)
        return anyUrlRegex.find(cssText)?.groupValues?.get(2)
    }

    private fun fetchBytesWithRedirects(urlString: String): ByteArray {
        var currentUrl = urlString
        var redirects = 0
        while (redirects < 5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15000
                readTimeout = 20000
                requestMethod = "GET"
                setRequestProperty("User-Agent", LEGACY_ANDROID_UA)
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")
                        ?: throw IllegalStateException("Redirect gagal ($code)")
                    currentUrl = URL(URL(currentUrl), location).toString()
                    redirects++
                    continue
                }
                if (code !in 200..299) {
                    throw IllegalStateException("HTTP $code saat mengunduh dari server.")
                }
                val buffer = ByteArrayOutputStream()
                conn.inputStream.use { input ->
                    val chunk = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = input.read(chunk)
                        if (read == -1) break
                        total += read
                        if (total > 15 * 1024 * 1024) {
                            throw IllegalStateException("Ukuran file font terlalu besar (maksimal 15 MB).")
                        }
                        buffer.write(chunk, 0, read)
                    }
                }
                return buffer.toByteArray()
            } finally {
                conn.disconnect()
            }
        }
        throw IllegalStateException("Terlalu banyak pengalihan URL.")
    }

    private fun isValidFontBytes(bytes: ByteArray): Boolean {
        if (bytes.size < 2048) return false
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        val b3 = bytes[3].toInt() and 0xFF

        // TrueType: 00 01 00 00
        if (b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00) return true
        // OpenType CFF: 'OTTO'
        if (b0 == 'O'.code && b1 == 'T'.code && b2 == 'T'.code && b3 == 'O'.code) return true
        // Apple TrueType: 'true'
        if (b0 == 't'.code && b1 == 'r'.code && b2 == 'u'.code && b3 == 'e'.code) return true
        // Type1: 'typ1'
        if (b0 == 't'.code && b1 == 'y'.code && b2 == 'p'.code && b3 == '1'.code) return true
        // TrueType Collection: 'ttcf'
        if (b0 == 't'.code && b1 == 't'.code && b2 == 'c'.code && b3 == 'f'.code) return true

        return false
    }
}
