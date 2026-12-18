package com.ekofebri.nota.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Utility pembantu untuk parsing, caching, dan pemformatan tanggal nota serta mata uang
 * agar tidak mengalokasikan objek SimpleDateFormat/NumberFormat berulang di Main Thread.
 */
object NotaDateUtils {

    val LOCALE_ID: Locale = Locale("id", "ID")

    private val parsedDateCache = ConcurrentHashMap<String, Long>(256)

    private val DATE_PATTERNS = arrayOf(
        "dd MMM yyyy",
        "dd MMMM yyyy",
        "d MMM yyyy",
        "d MMMM yyyy",
        "yyyy-MM-dd",
        "dd/MM/yyyy",
        "dd-MM-yyyy"
    )

    private val threadFormatters: ThreadLocal<List<SimpleDateFormat>> = ThreadLocal.withInitial {
        val locales = listOf(LOCALE_ID, Locale.US, Locale.getDefault()).distinct()
        buildList(DATE_PATTERNS.size * locales.size) {
            for (pattern in DATE_PATTERNS) {
                for (locale in locales) {
                    add(SimpleDateFormat(pattern, locale).apply { isLenient = true })
                }
            }
        }
    }

    private val threadShortNotaFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM yyyy", LOCALE_ID)
    }

    private val threadFullIndonesianFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("EEEE, dd MMMM yyyy", LOCALE_ID)
    }

    private val threadDayWithDayNameFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("EEE, dd MMM yyyy", LOCALE_ID)
    }

    private val threadShortMonthYearFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("MMM yyyy", LOCALE_ID)
    }

    private val threadFullMonthYearFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("MMMM yyyy", LOCALE_ID)
    }

    private val threadCurrencyFormatter: ThreadLocal<NumberFormat> = ThreadLocal.withInitial {
        NumberFormat.getInstance(LOCALE_ID)
    }

    fun formatCurrency(amount: Long): String {
        return try {
            threadCurrencyFormatter.get()?.format(amount) ?: amount.toString()
        } catch (_: Exception) {
            amount.toString()
        }
    }

    fun formatShortDate(millis: Long): String {
        return threadShortNotaFormatter.get()!!.format(Date(millis))
    }

    fun formatFullIndonesianDate(millis: Long): String {
        return threadFullIndonesianFormatter.get()!!.format(Date(millis))
    }

    fun formatFullIndonesianDate(dateStr: String): String {
        val millis = parseDateStringToMillis(dateStr) ?: return dateStr
        return formatFullIndonesianDate(millis)
    }

    fun formatDayWithShortName(millis: Long): String {
        return threadDayWithDayNameFormatter.get()!!.format(Date(millis))
    }

    fun formatShortMonthYear(millis: Long): String {
        return threadShortMonthYearFormatter.get()!!.format(Date(millis))
    }

    fun formatFullMonthYear(millis: Long): String {
        return threadFullMonthYearFormatter.get()!!.format(Date(millis))
    }

    fun parseDateStringToMillis(dateStr: String): Long? {
        val clean = dateStr.trim()
        if (clean.isEmpty()) return null

        parsedDateCache[clean]?.let { cached ->
            return if (cached == Long.MIN_VALUE) null else cached
        }

        val formatters = threadFormatters.get()!!
        var parsedTime: Long? = null

        for (sdf in formatters) {
            try {
                val parsed = sdf.parse(clean)
                if (parsed != null) {
                    parsedTime = parsed.time
                    break
                }
            } catch (_: Exception) {
            }
        }

        if (parsedTime == null && clean.contains('.')) {
            val noDot = clean.replace(".", "")
            for (sdf in formatters) {
                try {
                    val parsed = sdf.parse(noDot)
                    if (parsed != null) {
                        parsedTime = parsed.time
                        break
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (parsedDateCache.size > 2000) {
            parsedDateCache.clear()
        }
        parsedDateCache[clean] = parsedTime ?: Long.MIN_VALUE
        return parsedTime
    }

    fun parseNotaDateMillis(dateStr: String, notaId: String = ""): Long? {
        parseDateStringToMillis(dateStr)?.let { return it }
        val timestamp = notaId.removePrefix("NOTA_").toLongOrNull()
        return if (timestamp != null && timestamp > 0L) timestamp else null
    }

    fun parseNotaToCalendar(dateStr: String, notaId: String = ""): Calendar? {
        val millis = parseNotaDateMillis(dateStr, notaId) ?: return null
        return Calendar.getInstance().apply { timeInMillis = millis }
    }

    fun normalizeStartOfDay(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun todayStartMillis(): Long = normalizeStartOfDay(System.currentTimeMillis())

    fun yesterdayStartMillis(): Long {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
