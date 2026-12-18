package com.ekofebri.nota.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyanSoft
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentRose
import com.ekofebri.nota.ui.theme.CardBorderGradient
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.ekofebri.nota.ui.theme.bottomGlowLine
import com.ekofebri.nota.utils.NotaDateUtils
import java.util.Calendar

enum class DatePickerMode {
    DAY,
    MONTH,
    YEAR
}

private enum class CalendarSubView {
    DAY_GRID,
    MONTH_GRID,
    YEAR_GRID
}

private val INDONESIAN_MONTH_SHORT = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Ags", "Sep", "Okt", "Nov", "Des"
)

private val INDONESIAN_MONTH_FULL = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private val INDONESIAN_DAY_HEADERS = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

/**
 * Dialog kalender kustom penuh sesuai tema Nota Kasir Pro.
 * Mendukung mode pilih Tanggal (DAY), Bulan (MONTH), maupun Tahun (YEAR),
 * serta pintasan cepat Hari Ini / Kemarin.
 */
@Composable
fun ThemedDatePickerDialog(
    initialMillis: Long,
    title: String = "Pilih Tanggal",
    mode: DatePickerMode = DatePickerMode.DAY,
    showYesterdayShortcut: Boolean = false,
    onDismiss: () -> Unit,
    onConfirmMillis: (Long) -> Unit
) {
    val initCal = remember(initialMillis) {
        Calendar.getInstance().apply { timeInMillis = initialMillis }
    }
    val todayCal = remember { Calendar.getInstance() }
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayMonth = todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

    var selectedYear by remember(initialMillis) { mutableIntStateOf(initCal.get(Calendar.YEAR)) }
    var selectedMonth by remember(initialMillis) { mutableIntStateOf(initCal.get(Calendar.MONTH)) }
    var selectedDay by remember(initialMillis) { mutableIntStateOf(initCal.get(Calendar.DAY_OF_MONTH)) }

    var displayedYear by remember(initialMillis) { mutableIntStateOf(initCal.get(Calendar.YEAR)) }
    var displayedMonth by remember(initialMillis) { mutableIntStateOf(initCal.get(Calendar.MONTH)) }
    var yearPageStart by remember(initialMillis) {
        mutableIntStateOf((initCal.get(Calendar.YEAR) / 12) * 12)
    }

    var activeView by remember(mode) {
        mutableStateOf(
            when (mode) {
                DatePickerMode.DAY -> CalendarSubView.DAY_GRID
                DatePickerMode.MONTH -> CalendarSubView.MONTH_GRID
                DatePickerMode.YEAR -> CalendarSubView.YEAR_GRID
            }
        )
    }

    fun buildResultMillis(year: Int, month: Int, day: Int): Long {
        val safeCal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, 1)
            val maxDay = getActualMaximum(Calendar.DAY_OF_MONTH)
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, maxDay))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return safeCal.timeInMillis
    }

    val selectedPreviewMillis = buildResultMillis(selectedYear, selectedMonth, selectedDay)
    val selectedSummaryText = remember(mode, selectedYear, selectedMonth, selectedDay) {
        when (mode) {
            DatePickerMode.DAY -> NotaDateUtils.formatFullIndonesianDate(selectedPreviewMillis)
            DatePickerMode.MONTH -> "${INDONESIAN_MONTH_FULL[selectedMonth]} $selectedYear"
            DatePickerMode.YEAR -> "Tahun $selectedYear"
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .testTag("themed_date_picker_dialog"),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, CardBorderGradient),
                shadowElevation = 20.dp,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Dialog bertema Nota Kasir Pro
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ProCardSurfaceLight.copy(alpha = 0.72f))
                            .bottomGlowLine(alpha = 0.5f)
                            .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AccentBlue.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f)),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            tint = AccentCyanSoft,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = title.uppercase(),
                                        style = NotaTheme.typography.label.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.9.sp
                                        ),
                                        color = TextMuted
                                    )
                                    Text(
                                        text = selectedSummaryText,
                                        style = NotaTheme.typography.heading.copy(
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("date_picker_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup kalender",
                                    tint = TextGray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Bar Navigasi Bulan / Tahun + Pemilih Cepat Mode Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    when (activeView) {
                                        CalendarSubView.DAY_GRID -> {
                                            if (displayedMonth == 0) {
                                                displayedMonth = 11
                                                displayedYear -= 1
                                            } else {
                                                displayedMonth -= 1
                                            }
                                        }
                                        CalendarSubView.MONTH_GRID -> displayedYear -= 1
                                        CalendarSubView.YEAR_GRID -> yearPageStart -= 12
                                    }
                                },
                                modifier = Modifier.testTag("date_picker_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Sebelumnya",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        activeView = when (activeView) {
                                            CalendarSubView.DAY_GRID -> CalendarSubView.MONTH_GRID
                                            CalendarSubView.MONTH_GRID -> CalendarSubView.YEAR_GRID
                                            CalendarSubView.YEAR_GRID -> {
                                                when (mode) {
                                                    DatePickerMode.DAY -> CalendarSubView.DAY_GRID
                                                    DatePickerMode.MONTH -> CalendarSubView.MONTH_GRID
                                                    DatePickerMode.YEAR -> CalendarSubView.YEAR_GRID
                                                }
                                            }
                                        }
                                    }
                                    .testTag("date_picker_header_switcher"),
                                shape = RoundedCornerShape(10.dp),
                                color = ProCardSurfaceLight,
                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val headerLabel = when (activeView) {
                                        CalendarSubView.DAY_GRID -> "${INDONESIAN_MONTH_FULL[displayedMonth]} $displayedYear"
                                        CalendarSubView.MONTH_GRID -> "Tahun $displayedYear"
                                        CalendarSubView.YEAR_GRID -> "$yearPageStart – ${yearPageStart + 11}"
                                    }
                                    Text(
                                        text = headerLabel,
                                        style = NotaTheme.typography.body.copy(
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AccentCyanSoft
                                    )
                                    Icon(
                                        imageVector = if (activeView == CalendarSubView.DAY_GRID) {
                                            Icons.Default.KeyboardArrowDown
                                        } else {
                                            Icons.Default.KeyboardArrowUp
                                        },
                                        contentDescription = "Ubah bulan atau tahun",
                                        tint = AccentCyanSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    when (activeView) {
                                        CalendarSubView.DAY_GRID -> {
                                            if (displayedMonth == 11) {
                                                displayedMonth = 0
                                                displayedYear += 1
                                            } else {
                                                displayedMonth += 1
                                            }
                                        }
                                        CalendarSubView.MONTH_GRID -> displayedYear += 1
                                        CalendarSubView.YEAR_GRID -> yearPageStart += 12
                                    }
                                },
                                modifier = Modifier.testTag("date_picker_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Berikutnya",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Area Isi Kalender (Grid Hari / Grid Bulan / Grid Tahun)
                        AnimatedContent(
                            targetState = activeView,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "calendar_subview_transition"
                        ) { currentSubView ->
                            when (currentSubView) {
                                CalendarSubView.DAY_GRID -> {
                                    DayCalendarGrid(
                                        displayedYear = displayedYear,
                                        displayedMonth = displayedMonth,
                                        selectedYear = selectedYear,
                                        selectedMonth = selectedMonth,
                                        selectedDay = selectedDay,
                                        todayYear = todayYear,
                                        todayMonth = todayMonth,
                                        todayDay = todayDay,
                                        onSelectDay = { day ->
                                            selectedYear = displayedYear
                                            selectedMonth = displayedMonth
                                            selectedDay = day
                                        }
                                    )
                                }

                                CalendarSubView.MONTH_GRID -> {
                                    MonthSelectorGrid(
                                        displayedYear = displayedYear,
                                        selectedYear = selectedYear,
                                        selectedMonth = selectedMonth,
                                        todayYear = todayYear,
                                        todayMonth = todayMonth,
                                        onSelectMonth = { monthIndex ->
                                            displayedMonth = monthIndex
                                            selectedYear = displayedYear
                                            selectedMonth = monthIndex
                                            if (mode == DatePickerMode.MONTH) {
                                                onConfirmMillis(buildResultMillis(displayedYear, monthIndex, 1))
                                            } else {
                                                activeView = CalendarSubView.DAY_GRID
                                            }
                                        }
                                    )
                                }

                                CalendarSubView.YEAR_GRID -> {
                                    YearSelectorGrid(
                                        startYear = yearPageStart,
                                        selectedYear = selectedYear,
                                        todayYear = todayYear,
                                        onSelectYear = { year ->
                                            displayedYear = year
                                            selectedYear = year
                                            if (mode == DatePickerMode.YEAR) {
                                                onConfirmMillis(buildResultMillis(year, selectedMonth, 1))
                                            } else {
                                                activeView = CalendarSubView.MONTH_GRID
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // Pintasan Cepat (Hari Ini / Kemarin)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val todayShortcutLabel = when (mode) {
                                DatePickerMode.DAY -> "Hari Ini"
                                DatePickerMode.MONTH -> "Bulan Ini"
                                DatePickerMode.YEAR -> "Tahun Ini"
                            }
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedYear = todayYear
                                        selectedMonth = todayMonth
                                        selectedDay = todayDay
                                        displayedYear = todayYear
                                        displayedMonth = todayMonth
                                        yearPageStart = (todayYear / 12) * 12
                                        onConfirmMillis(buildResultMillis(todayYear, todayMonth, todayDay))
                                    }
                                    .testTag("date_picker_today_shortcut"),
                                shape = RoundedCornerShape(10.dp),
                                color = AccentEmerald.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Today,
                                        contentDescription = null,
                                        tint = AccentEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = todayShortcutLabel,
                                        style = NotaTheme.typography.label.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = AccentEmerald
                                    )
                                }
                            }

                            if (showYesterdayShortcut && mode == DatePickerMode.DAY) {
                                Surface(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val yCal = Calendar.getInstance().apply {
                                                add(Calendar.DAY_OF_YEAR, -1)
                                            }
                                            val yYear = yCal.get(Calendar.YEAR)
                                            val yMonth = yCal.get(Calendar.MONTH)
                                            val yDay = yCal.get(Calendar.DAY_OF_MONTH)
                                            selectedYear = yYear
                                            selectedMonth = yMonth
                                            selectedDay = yDay
                                            displayedYear = yYear
                                            displayedMonth = yMonth
                                            onConfirmMillis(buildResultMillis(yYear, yMonth, yDay))
                                        }
                                        .testTag("date_picker_yesterday_shortcut"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = ProCardSurfaceLight,
                                    border = BorderStroke(1.dp, ProBorder)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Kemarin",
                                            style = NotaTheme.typography.label.copy(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = TextGray
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = ProBorder.copy(alpha = 0.6f))

                        // Tombol Aksi Bawah
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("date_picker_cancel_button")
                            ) {
                                Text(
                                    text = "Batal",
                                    style = NotaTheme.typography.body.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = TextGray
                                )
                            }

                            Button(
                                onClick = {
                                    onConfirmMillis(buildResultMillis(selectedYear, selectedMonth, selectedDay))
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("date_picker_confirm_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentBlue,
                                    contentColor = Color.White
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    text = "Pilih",
                                    style = NotaTheme.typography.body.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCalendarGrid(
    displayedYear: Int,
    displayedMonth: Int,
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    todayYear: Int,
    todayMonth: Int,
    todayDay: Int,
    onSelectDay: (Int) -> Unit
) {
    val calendarMeta = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        // Ubah Sunday=1..Saturday=7 menjadi Monday-first index (0=Sen .. 6=Min)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val leadingEmptyCells = when (firstDayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
        val totalCells = leadingEmptyCells + daysInMonth
        val rowCount = ((totalCells + 6) / 7).coerceIn(4, 6)
        Triple(leadingEmptyCells, daysInMonth, rowCount)
    }

    val (leadingEmpty, daysInMonth, rowCount) = calendarMeta

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProBackground.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .border(1.dp, ProBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Header Nama Hari
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            INDONESIAN_DAY_HEADERS.forEachIndexed { colIdx, label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = NotaTheme.typography.label.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (colIdx == 6) AccentRose.copy(alpha = 0.85f) else TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Grid Tanggal
        for (row in 0 until rowCount) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                for (col in 0 until 7) {
                    val cellIdx = row * 7 + col
                    val dayNum = cellIdx - leadingEmpty + 1
                    if (dayNum in 1..daysInMonth) {
                        val isSelected = displayedYear == selectedYear &&
                            displayedMonth == selectedMonth &&
                            dayNum == selectedDay
                        val isToday = displayedYear == todayYear &&
                            displayedMonth == todayMonth &&
                            dayNum == todayDay
                        val isSunday = col == 6

                        val bgColor = when {
                            isSelected -> AccentBlue
                            isToday -> AccentEmerald.copy(alpha = 0.16f)
                            else -> Color.Transparent
                        }
                        val borderStroke = when {
                            isSelected -> BorderStroke(1.5.dp, AccentCyanSoft.copy(alpha = 0.8f))
                            isToday -> BorderStroke(1.2.dp, AccentEmerald.copy(alpha = 0.75f))
                            else -> null
                        }
                        val textColor = when {
                            isSelected -> Color.White
                            isToday -> AccentEmerald
                            isSunday -> AccentRose.copy(alpha = 0.9f)
                            else -> Color.White
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .heightIn(min = 42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgColor)
                                .then(
                                    if (borderStroke != null) {
                                        Modifier.border(borderStroke, RoundedCornerShape(10.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { onSelectDay(dayNum) }
                                .testTag("date_picker_day_$dayNum"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = dayNum.toString(),
                                    style = NotaTheme.typography.body.copy(
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = textColor
                                )
                                if (isToday && !isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .background(AccentEmerald, CircleShape)
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthSelectorGrid(
    displayedYear: Int,
    selectedYear: Int,
    selectedMonth: Int,
    todayYear: Int,
    todayMonth: Int,
    onSelectMonth: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProBackground.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .border(1.dp, ProBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (row in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0 until 3) {
                    val monthIdx = row * 3 + col
                    val isSelected = displayedYear == selectedYear && monthIdx == selectedMonth
                    val isCurrentMonth = displayedYear == todayYear && monthIdx == todayMonth
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectMonth(monthIdx) }
                            .testTag("date_picker_month_$monthIdx"),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isSelected -> AccentBlue
                            isCurrentMonth -> AccentEmerald.copy(alpha = 0.16f)
                            else -> ProCardSurfaceLight
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isSelected -> AccentCyanSoft.copy(alpha = 0.8f)
                                isCurrentMonth -> AccentEmerald.copy(alpha = 0.7f)
                                else -> ProBorder
                            }
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = INDONESIAN_MONTH_SHORT[monthIdx],
                                style = NotaTheme.typography.body.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected || isCurrentMonth) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = when {
                                    isSelected -> Color.White
                                    isCurrentMonth -> AccentEmerald
                                    else -> TextGray
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearSelectorGrid(
    startYear: Int,
    selectedYear: Int,
    todayYear: Int,
    onSelectYear: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ProBackground.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
            .border(1.dp, ProBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (row in 0 until 4) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0 until 3) {
                    val year = startYear + row * 3 + col
                    val isSelected = year == selectedYear
                    val isCurrentYear = year == todayYear
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectYear(year) }
                            .testTag("date_picker_year_$year"),
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isSelected -> AccentBlue
                            isCurrentYear -> AccentEmerald.copy(alpha = 0.16f)
                            else -> ProCardSurfaceLight
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isSelected -> AccentCyanSoft.copy(alpha = 0.8f)
                                isCurrentYear -> AccentEmerald.copy(alpha = 0.7f)
                                else -> ProBorder
                            }
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = year.toString(),
                                style = NotaTheme.typography.body.copy(
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected || isCurrentYear) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = when {
                                    isSelected -> Color.White
                                    isCurrentYear -> AccentEmerald
                                    else -> TextGray
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
