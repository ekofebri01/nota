package com.ekofebri.nota.ui.screens

import com.ekofebri.nota.ui.theme.neonGlow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.models.Nota
import com.ekofebri.nota.models.NotaCategoryRule
import com.ekofebri.nota.models.Product
import com.ekofebri.nota.models.calculateItemSubtotal
import com.ekofebri.nota.models.formatQuantityAmount
import com.ekofebri.nota.models.formatQuantityDisplay
import com.ekofebri.nota.models.isFullyDone
import com.ekofebri.nota.models.isPartiallyDone
import com.ekofebri.nota.models.parsedTotalQty
import com.ekofebri.nota.models.resolvedDoneQty
import com.ekofebri.nota.ui.components.DatePickerMode
import com.ekofebri.nota.ui.components.NotaChecklistItemRow
import com.ekofebri.nota.ui.components.ThemedDatePickerDialog
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyan
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentPurple
import com.ekofebri.nota.ui.theme.AccentRose
import com.ekofebri.nota.ui.theme.CardBorderGradient
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.PrimaryGradient
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.ekofebri.nota.utils.NotaCategoryBreakdown
import com.ekofebri.nota.utils.NotaCategoryEngine
import com.ekofebri.nota.utils.NotaDateUtils

private val HOME_WHITESPACE_REGEX = Regex("\\s+")
private val HOME_DIGITS_ONLY_REGEX = Regex("[^0-9]")

private data class CategoryRevenueSummary(
    val category: String,
    val count: Int,
    val omzetLunas: Long,
    val tagihan: Long
)

@Composable
fun HomeScreen(
    notas: List<Nota>,
    products: List<Product> = emptyList(),
    categoryRules: List<NotaCategoryRule> = NotaCategoryEngine.defaultRules(),
    onNotaClick: (Nota) -> Unit,
    onCreateNotaClick: () -> Unit,
    defaultDateFilter: String = "All Time",
    updateInfo: com.ekofebri.nota.utils.AppUpdateInfo? = null,
    downloadState: com.ekofebri.nota.utils.UpdateDownloadState = com.ekofebri.nota.utils.UpdateDownloadState.Idle,
    onUpdateClick: () -> Unit = {},
    onDismissUpdate: () -> Unit = {},
    onToggleItemDone: (notaId: String, itemIndex: Int) -> Unit = { _, _ -> },
    onSetItemDoneQuantity: (notaId: String, itemIndex: Int, doneQty: Double) -> Unit = { _, _, _ -> },
    onSetAllItemsDone: (notaId: String, allDone: Boolean) -> Unit = { _, _ -> },
    onTogglePickedUp: (notaId: String, isPickedUp: Boolean) -> Unit = { _, _ -> },
    onTogglePaymentStatus: (notaId: String, newStatus: String) -> Unit = { _, _ -> }
) {
    var selectedDateFilter by remember { mutableStateOf(defaultDateFilter) }
    var dateOffset by remember { mutableIntStateOf(0) }
    var selectedStatusFilter by remember { mutableStateOf("Semua") }
    var selectedPaymentFilter by remember { mutableStateOf("Semua") }
    var selectedCategoryFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var expandedChecklistNotaIds by remember { mutableStateOf(setOf<String>()) }
    var isSalesChartExpanded by remember { mutableStateOf(false) }
    var chartMonthCount by remember { mutableIntStateOf(6) }
    var showPeriodDatePicker by remember { mutableStateOf(false) }
    var selectedChartCategoryFilter by remember {
        mutableStateOf(com.ekofebri.nota.ui.components.CHART_FILTER_ALL_CATEGORIES)
    }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val monthlySalesPoints = remember(isSalesChartExpanded, notas, chartMonthCount) {
        if (!isSalesChartExpanded) emptyList()
        else buildMonthlySalesPoints(notas = notas, monthCount = chartMonthCount)
    }

    LaunchedEffect(selectedCategoryFilter) {
        selectedChartCategoryFilter = if (selectedCategoryFilter == "Semua") {
            com.ekofebri.nota.ui.components.CHART_FILTER_ALL_CATEGORIES
        } else {
            selectedCategoryFilter
        }
    }

    LaunchedEffect(defaultDateFilter) {
        selectedDateFilter = defaultDateFilter
        dateOffset = 0
    }

    val targetCalendar = remember(selectedDateFilter, dateOffset) {
        java.util.Calendar.getInstance().apply {
            when (selectedDateFilter) {
                "Harian" -> add(java.util.Calendar.DAY_OF_YEAR, dateOffset)
                "Bulanan" -> add(java.util.Calendar.MONTH, dateOffset)
                "Tahunan" -> add(java.util.Calendar.YEAR, dateOffset)
            }
        }
    }

    val periodLabel = remember(selectedDateFilter, dateOffset, targetCalendar) {
        val millis = targetCalendar.timeInMillis
        when (selectedDateFilter) {
            "Harian" -> {
                val formatted = NotaDateUtils.formatShortDate(millis)
                when (dateOffset) {
                    0 -> "Hari Ini ($formatted)"
                    -1 -> "Kemarin ($formatted)"
                    1 -> "Besok ($formatted)"
                    else -> NotaDateUtils.formatDayWithShortName(millis)
                }
            }
            "Bulanan" -> {
                val formatted = NotaDateUtils.formatShortMonthYear(millis)
                when (dateOffset) {
                    0 -> "Bulan Ini ($formatted)"
                    -1 -> "Bulan Kemarin ($formatted)"
                    1 -> "Bulan Depan ($formatted)"
                    else -> NotaDateUtils.formatFullMonthYear(millis)
                }
            }
            "Tahunan" -> {
                val yearStr = targetCalendar.get(java.util.Calendar.YEAR).toString()
                when (dateOffset) {
                    0 -> "Tahun Ini ($yearStr)"
                    -1 -> "Tahun Kemarin ($yearStr)"
                    1 -> "Tahun Depan ($yearStr)"
                    else -> "Tahun $yearStr"
                }
            }
            else -> "Semua Waktu"
        }
    }

    val queryTokens = remember(searchQuery) {
        searchQuery.trim().lowercase().split(HOME_WHITESPACE_REGEX).filter { it.isNotEmpty() }
    }

    val targetYear = targetCalendar.get(java.util.Calendar.YEAR)
    val targetDayOfYear = targetCalendar.get(java.util.Calendar.DAY_OF_YEAR)
    val targetMonth = targetCalendar.get(java.util.Calendar.MONTH)

    val sortedCategoryRules = remember(categoryRules) {
        NotaCategoryEngine.sortedRules(categoryRules)
    }
    val fallbackCategory = remember(sortedCategoryRules) {
        NotaCategoryEngine.getFallbackCategory(sortedCategoryRules)
    }
    val productCategoryMap = remember(products) {
        NotaCategoryEngine.buildProductCategoryLookup(products)
    }
    val canonicalCategoryMap = remember(sortedCategoryRules) {
        NotaCategoryEngine.buildCanonicalCategoryMap(sortedCategoryRules)
    }
    val notaBreakdownMap = remember(notas, productCategoryMap, sortedCategoryRules, fallbackCategory, canonicalCategoryMap) {
        notas.associate { nota ->
            nota.id to NotaCategoryEngine.breakdownNotaRevenueByCategory(
                nota = nota,
                productCategoryMap = productCategoryMap,
                sortedRules = sortedCategoryRules,
                fallbackCategory = fallbackCategory,
                notaFallbackSubtotal = nota.calculateSubtotal(),
                canonicalCategoryMap = canonicalCategoryMap
            )
        }
    }

    val periodNotas = remember(selectedDateFilter, dateOffset, queryTokens, notas, notaBreakdownMap, targetCalendar.timeInMillis) {
        notas.filter { nota ->
            val matchesDate = if (selectedDateFilter == "All Time") true else {
                val notaCal = parseNotaToCalendar(nota.date, nota.id)
                if (notaCal == null) false
                else {
                    when (selectedDateFilter) {
                        "Harian" -> notaCal.get(java.util.Calendar.DAY_OF_YEAR) == targetDayOfYear &&
                            notaCal.get(java.util.Calendar.YEAR) == targetYear
                        "Bulanan" -> notaCal.get(java.util.Calendar.MONTH) == targetMonth &&
                            notaCal.get(java.util.Calendar.YEAR) == targetYear
                        "Tahunan" -> notaCal.get(java.util.Calendar.YEAR) == targetYear
                        else -> true
                    }
                }
            }

            val matchesSearch = if (queryTokens.isEmpty()) true else {
                val itemKeywords = nota.items.joinToString(" ") { "${it.name} ${it.unit}" }
                val itemCats = notaBreakdownMap[nota.id]?.orderedCategories?.joinToString(" ") ?: nota.resolvedCategory()
                val searchableText = buildString {
                    append(nota.customerName).append(' ')
                    append(itemKeywords).append(' ')
                    append(nota.referenceCode).append(' ')
                    append(nota.phoneNumber).append(' ')
                    append(nota.address).append(' ')
                    append(nota.customerLabel).append(' ')
                    append(nota.notes).append(' ')
                    append(nota.date).append(' ')
                    append(nota.paymentMethod).append(' ')
                    append(nota.status).append(' ')
                    append(itemCats).append(' ')
                    append(if (nota.isPickedUp) "sudah diambil" else "belum diambil")
                }.lowercase()
                queryTokens.all { token -> searchableText.contains(token) }
            }

            matchesDate && matchesSearch
        }
    }

    val availableCategories = remember(categoryRules, notas, products) {
        NotaCategoryEngine.collectAvailableCategories(categoryRules, notas, products)
    }

    val categoryMonthlySalesSeries = remember(isSalesChartExpanded, notas, notaBreakdownMap, availableCategories, chartMonthCount) {
        if (!isSalesChartExpanded) emptyList()
        else buildCategoryMonthlySalesSeries(
            notas = notas,
            notaBreakdownMap = notaBreakdownMap,
            categories = availableCategories,
            monthCount = chartMonthCount
        )
    }

    // Context notas menyesuaikan filter pembayaran bila difilter
    val contextNotas = remember(periodNotas, selectedPaymentFilter) {
        if (selectedPaymentFilter == "Semua") {
            periodNotas
        } else {
            periodNotas.filter { getPaymentCategory(it.paymentMethod).equals(selectedPaymentFilter, ignoreCase = true) }
        }
    }

    // Ringkasan omzet per kategori dihitung per item barang agar kategori dalam nota campuran tidak tercampur
    val categoryRevenueStats = remember(contextNotas, notaBreakdownMap, availableCategories, selectedCategoryFilter) {
        val orderMap = availableCategories.mapIndexed { idx, name -> name.lowercase() to idx }.toMap()
        val displayNameByKey = linkedMapOf<String, String>()
        val countByKey = linkedMapOf<String, Int>()
        val omzetByKey = linkedMapOf<String, Long>()
        val tagihanByKey = linkedMapOf<String, Long>()

        contextNotas.forEach { nota ->
            val breakdown = notaBreakdownMap[nota.id]
            val isLunas = nota.status.equals("Lunas", ignoreCase = true)
            val isTagihan = nota.status.equals("Tagihan", ignoreCase = true) || nota.status.equals("Piutang", ignoreCase = true)

            if (breakdown != null && breakdown.categorySubtotals.isNotEmpty()) {
                breakdown.categorySubtotals.forEach { (catName, itemSubtotal) ->
                    val key = catName.lowercase()
                    displayNameByKey.putIfAbsent(key, catName)
                    countByKey[key] = (countByKey[key] ?: 0) + 1
                    if (isLunas) {
                        omzetByKey[key] = (omzetByKey[key] ?: 0L) + itemSubtotal
                    }
                    if (isTagihan) {
                        tagihanByKey[key] = (tagihanByKey[key] ?: 0L) + itemSubtotal
                    }
                }
            } else {
                val catName = nota.resolvedCategory()
                val key = catName.lowercase()
                val sub = nota.calculateSubtotal()
                displayNameByKey.putIfAbsent(key, catName)
                countByKey[key] = (countByKey[key] ?: 0) + 1
                if (isLunas) omzetByKey[key] = (omzetByKey[key] ?: 0L) + sub
                if (isTagihan) tagihanByKey[key] = (tagihanByKey[key] ?: 0L) + sub
            }
        }

        val stats = displayNameByKey.entries.map { (key, displayName) ->
            CategoryRevenueSummary(
                category = displayName,
                count = countByKey[key] ?: 0,
                omzetLunas = omzetByKey[key] ?: 0L,
                tagihan = tagihanByKey[key] ?: 0L
            )
        }

        stats.let { list ->
            if (selectedCategoryFilter != "Semua" && list.none { it.category.equals(selectedCategoryFilter, ignoreCase = true) }) {
                list + CategoryRevenueSummary(selectedCategoryFilter, 0, 0L, 0L)
            } else {
                list
            }
        }.sortedWith(
            compareBy<CategoryRevenueSummary> { orderMap[it.category.lowercase()] ?: Int.MAX_VALUE }
                .thenByDescending { it.omzetLunas }
        )
    }

    val categoryContextNotas = remember(contextNotas, notaBreakdownMap, selectedCategoryFilter) {
        if (selectedCategoryFilter == "Semua") {
            contextNotas
        } else {
            contextNotas.filter { nota ->
                notaBreakdownMap[nota.id]?.containsCategory(selectedCategoryFilter)
                    ?: nota.resolvedCategory().equals(selectedCategoryFilter, ignoreCase = true)
            }
        }
    }

    val totalOmzet = remember(categoryContextNotas, notaBreakdownMap, selectedCategoryFilter) {
        val lunasNotas = categoryContextNotas.filter { it.status.equals("Lunas", ignoreCase = true) }
        if (selectedCategoryFilter == "Semua") {
            lunasNotas.sumOf { it.calculateSubtotal() }
        } else {
            lunasNotas.sumOf { nota ->
                notaBreakdownMap[nota.id]?.subtotalFor(selectedCategoryFilter) ?: 0L
            }
        }
    }

    val totalPiutang = remember(categoryContextNotas, notaBreakdownMap, selectedCategoryFilter) {
        val tagihanNotas = categoryContextNotas.filter {
            it.status.equals("Tagihan", ignoreCase = true) || it.status.equals("Piutang", ignoreCase = true)
        }
        if (selectedCategoryFilter == "Semua") {
            tagihanNotas.sumOf { it.calculateSubtotal() }
        } else {
            tagihanNotas.sumOf { nota ->
                notaBreakdownMap[nota.id]?.subtotalFor(selectedCategoryFilter) ?: 0L
            }
        }
    }

    val countNotaDibuat = remember(categoryContextNotas) { categoryContextNotas.size }
    val countSudahDiambil = remember(categoryContextNotas) { categoryContextNotas.count { it.isPickedUp } }
    val countSudahLunas = remember(categoryContextNotas) { categoryContextNotas.count { it.status.equals("Lunas", ignoreCase = true) } }

    val filteredNotas = remember(categoryContextNotas, selectedStatusFilter) {
        val list = categoryContextNotas.filter { nota ->
            when (selectedStatusFilter) {
                "Lunas" -> nota.status.equals("Lunas", ignoreCase = true)
                "Tagihan" -> nota.status.equals("Tagihan", ignoreCase = true) || nota.status.equals("Piutang", ignoreCase = true)
                "Belum Diambil" -> !nota.isPickedUp
                "Sudah Diambil" -> nota.isPickedUp
                else -> true
            }
        }

        list.sortedWith(
            compareByDescending<Nota> { nota ->
                val cal = parseNotaToCalendar(nota.date, nota.id)
                cal?.timeInMillis ?: 0L
            }.thenByDescending { it.id }
        )
    }

    val omzetLabel = remember(selectedDateFilter, dateOffset) {
        when (selectedDateFilter) {
            "Harian" -> when (dateOffset) {
                0 -> "Omzet Hari Ini"
                -1 -> "Omzet Kemarin"
                else -> "Omzet Harian"
            }
            "Bulanan" -> when (dateOffset) {
                0 -> "Omzet Bulan Ini"
                -1 -> "Omzet Bulan Lalu"
                else -> "Omzet Bulanan"
            }
            "Tahunan" -> when (dateOffset) {
                0 -> "Omzet Tahun Ini"
                -1 -> "Omzet Tahun Lalu"
                else -> "Omzet Tahunan"
            }
            else -> "Total Omzet Lunas"
        }
    }

    val tagihanLabel = remember(selectedDateFilter, dateOffset) {
        when (selectedDateFilter) {
            "Harian" -> when (dateOffset) {
                0 -> "Tagihan Hari Ini"
                -1 -> "Tagihan Kemarin"
                else -> "Tagihan Harian"
            }
            "Bulanan" -> when (dateOffset) {
                0 -> "Tagihan Bulan Ini"
                -1 -> "Tagihan Bulan Lalu"
                else -> "Tagihan Bulanan"
            }
            "Tahunan" -> when (dateOffset) {
                0 -> "Tagihan Tahun Ini"
                -1 -> "Tagihan Tahun Lalu"
                else -> "Tagihan Tahunan"
            }
            else -> "Total Tagihan"
        }
    }

    val activeFilterBadge = remember(selectedDateFilter, dateOffset, periodLabel, selectedPaymentFilter, selectedCategoryFilter, queryTokens) {
        if (queryTokens.isNotEmpty()) {
            "Hasil Cari"
        } else {
            val base = when (selectedDateFilter) {
                "Harian" -> when (dateOffset) {
                    0 -> "Hari Ini"
                    -1 -> "Kemarin"
                    1 -> "Besok"
                    else -> periodLabel
                }
                "Bulanan" -> when (dateOffset) {
                    0 -> "Bulan Ini"
                    -1 -> "Bulan Lalu"
                    1 -> "Bulan Depan"
                    else -> periodLabel
                }
                "Tahunan" -> when (dateOffset) {
                    0 -> "Tahun Ini"
                    -1 -> "Tahun Lalu"
                    1 -> "Tahun Depan"
                    else -> periodLabel
                }
                else -> "Semua Waktu"
            }
            val extras = listOfNotNull(
                selectedPaymentFilter.takeIf { it != "Semua" },
                selectedCategoryFilter.takeIf { it != "Semua" }
            )
            if (extras.isNotEmpty()) "$base • ${extras.joinToString(" • ")}" else base
        }
    }

    Scaffold(
        containerColor = ProBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateNotaClick,
                containerColor = AccentBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .neonGlow(AccentBlue, RoundedCornerShape(16.dp))
                    .testTag("create_nota_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text("Buat Nota", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Compact Fixed Top Header, Financial Summary, Search & Filters
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ProBackground)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HomeHeader(totalNotas = notas.size)

                if (updateInfo?.hasUpdate == true) {
                    com.ekofebri.nota.ui.components.UpdateBannerCard(
                        updateInfo = updateInfo,
                        downloadState = downloadState,
                        onClick = onUpdateClick,
                        onDismiss = onDismissUpdate
                    )
                }

                // Compact Financial & Activity Summary Card (Fixed)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                    border = BorderStroke(1.dp, CardBorderGradient)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "RINGKASAN KEUANGAN",
                                style = NotaTheme.typography.label.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp),
                                color = TextMuted
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            val next = !isSalesChartExpanded
                                            isSalesChartExpanded = next
                                            if (next) {
                                                coroutineScope.launch { listState.animateScrollToItem(0) }
                                            }
                                        }
                                        .testTag("summary_chart_quick_toggle"),
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSalesChartExpanded) AccentBlue.copy(alpha = 0.25f) else ProCardSurfaceLight,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSalesChartExpanded) AccentBlue.copy(alpha = 0.65f) else ProBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.BarChart,
                                            contentDescription = "Grafik Bulanan",
                                            tint = if (isSalesChartExpanded) Color(0xFF93C5FD) else TextGray,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = "Grafik",
                                            style = NotaTheme.typography.label.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                                            color = if (isSalesChartExpanded) Color(0xFF93C5FD) else TextGray
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = AccentEmerald.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        activeFilterBadge,
                                        style = NotaTheme.typography.label.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                                        color = AccentEmerald,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(omzetLabel, style = NotaTheme.typography.label.copy(fontSize = 10.sp), color = TextGray)
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    "Rp ${formatCurrency(totalOmzet)}",
                                    style = NotaTheme.typography.title.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFF10C48C)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(tagihanLabel, style = NotaTheme.typography.label.copy(fontSize = 10.sp), color = TextGray)
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    "Rp ${formatCurrency(totalPiutang)}",
                                    style = NotaTheme.typography.title.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFFFFB020)
                                )
                            }
                        }

                        // Garis pemisah tipis
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            thickness = 0.7.dp,
                            color = ProBorder.copy(alpha = 0.6f)
                        )

                        // 3 Kolom Sejajar Padat: Nota Dibuat (Biru), Sudah Diambil (Hijau), Sudah Lunas (Kuning)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // 1. Nota Dibuat (Biru)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedStatusFilter = "Semua" }
                                    .padding(vertical = 1.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$countNotaDibuat",
                                    style = NotaTheme.typography.heading.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFF60A5FA)
                                )
                                Text(
                                    text = "Nota Dibuat",
                                    style = NotaTheme.typography.label.copy(fontSize = 9.5.sp),
                                    color = TextGray
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(ProBorder.copy(alpha = 0.5f))
                            )

                            // 2. Sudah Diambil (Hijau)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedStatusFilter = if (selectedStatusFilter == "Sudah Diambil") "Semua" else "Sudah Diambil"
                                    }
                                    .padding(vertical = 1.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$countSudahDiambil",
                                    style = NotaTheme.typography.heading.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFF10C48C)
                                )
                                Text(
                                    text = "Sudah Diambil",
                                    style = NotaTheme.typography.label.copy(fontSize = 9.5.sp),
                                    color = TextGray
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(ProBorder.copy(alpha = 0.5f))
                            )

                            // 3. Sudah Lunas (Kuning)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedStatusFilter = if (selectedStatusFilter == "Lunas") "Semua" else "Lunas"
                                    }
                                    .padding(vertical = 1.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$countSudahLunas",
                                    style = NotaTheme.typography.heading.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFFFFD166)
                                )
                                Text(
                                    text = "Sudah Lunas",
                                    style = NotaTheme.typography.label.copy(fontSize = 9.5.sp),
                                    color = TextGray
                                )
                            }
                        }

                        if (categoryRevenueStats.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 6.dp, bottom = 5.dp),
                                thickness = 0.7.dp,
                                color = ProBorder.copy(alpha = 0.55f)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                categoryRevenueStats.forEach { stat ->
                                    val isCatSelected = selectedCategoryFilter.equals(stat.category, ignoreCase = true)
                                    val catColor = NotaCategoryEngine.getCategoryAccentColor(stat.category)
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                selectedCategoryFilter = if (isCatSelected) "Semua" else stat.category
                                            }
                                            .testTag("summary_category_pill_${stat.category.lowercase().replace(" ", "_")}"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isCatSelected) catColor.copy(alpha = 0.2f) else ProCardSurfaceLight.copy(alpha = 0.72f),
                                        border = BorderStroke(
                                            width = if (isCatSelected) 1.3.dp else 1.dp,
                                            color = if (isCatSelected) catColor else catColor.copy(alpha = 0.28f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(5.5.dp)
                                                    .background(catColor, CircleShape)
                                            )
                                            Text(
                                                text = "${stat.category} (${stat.count})",
                                                style = NotaTheme.typography.label.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = if (isCatSelected) Color.White else TextGray
                                            )
                                            Text(
                                                text = "Rp ${formatCurrency(stat.omzetLunas)}",
                                                style = NotaTheme.typography.label.copy(
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (stat.omzetLunas > 0L) Color(0xFF10C48C) else catColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact Filter Tabs (Fixed)
                val dateFilters = listOf("All Time", "Harian", "Bulanan", "Tahunan")
                val statusFilters = listOf("Semua", "Lunas", "Tagihan", "Belum Diambil", "Sudah Diambil")
                val paymentFilters = listOf("Semua", "Tunai", "Transfer", "QRIS", "E-Wallet")

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Date Filter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        dateFilters.forEach { tab ->
                            val isSelected = selectedDateFilter == tab
                            Surface(
                                modifier = Modifier
                                    .testTag("filter_date_${tab.lowercase().replace(" ", "_")}")
                                    .clickable {
                                        selectedDateFilter = tab
                                        dateOffset = 0
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) AccentBlue else ProCardSurfaceLight,
                                border = BorderStroke(1.dp, if (isSelected) AccentBlue else ProBorder)
                            ) {
                                Text(
                                    tab,
                                    style = NotaTheme.typography.body.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isSelected) Color.White else TextGray,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Period Stepper Bar (bisa digeser mundur/maju untuk Harian, Bulanan, Tahunan)
                    AnimatedVisibility(visible = selectedDateFilter != "All Time") {
                        var totalDragX by remember { mutableStateOf(0f) }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("period_stepper_bar")
                                .pointerInput(selectedDateFilter) {
                                    detectHorizontalDragGestures(
                                        onDragStart = { totalDragX = 0f },
                                        onHorizontalDrag = { _, dragAmount ->
                                            totalDragX += dragAmount
                                        },
                                        onDragEnd = {
                                            if (totalDragX > 60f) {
                                                dateOffset -= 1
                                            } else if (totalDragX < -60f) {
                                                dateOffset += 1
                                            }
                                            totalDragX = 0f
                                        }
                                    )
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = ProCardSurface,
                            border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp, vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                IconButton(
                                    onClick = { dateOffset -= 1 },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("period_prev_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Periode Sebelumnya",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { showPeriodDatePicker = true }
                                        .testTag("period_date_picker_trigger")
                                        .padding(vertical = 4.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "Pilih tanggal periode",
                                        tint = AccentBlue,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = periodLabel,
                                        style = NotaTheme.typography.body.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (dateOffset != 0) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable { dateOffset = 0 }
                                                .testTag("period_reset_button"),
                                            shape = RoundedCornerShape(4.dp),
                                            color = AccentBlue.copy(alpha = 0.2f),
                                            border = BorderStroke(0.8.dp, AccentBlue.copy(alpha = 0.45f))
                                        ) {
                                            Text(
                                                text = "Reset",
                                                style = NotaTheme.typography.label.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                                color = Color(0xFF93C5FD),
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { dateOffset += 1 },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .testTag("period_next_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Periode Berikutnya",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (showPeriodDatePicker && selectedDateFilter != "All Time") {
                        val pickerMode = when (selectedDateFilter) {
                            "Bulanan" -> DatePickerMode.MONTH
                            "Tahunan" -> DatePickerMode.YEAR
                            else -> DatePickerMode.DAY
                        }
                        val pickerTitle = when (selectedDateFilter) {
                            "Bulanan" -> "Pilih Bulan Riwayat"
                            "Tahunan" -> "Pilih Tahun Riwayat"
                            else -> "Pilih Tanggal Riwayat"
                        }
                        ThemedDatePickerDialog(
                            initialMillis = targetCalendar.timeInMillis,
                            title = pickerTitle,
                            mode = pickerMode,
                            showYesterdayShortcut = selectedDateFilter == "Harian",
                            onDismiss = { showPeriodDatePicker = false },
                            onConfirmMillis = { chosenMillis ->
                                val todayCal = java.util.Calendar.getInstance().apply {
                                    set(java.util.Calendar.HOUR_OF_DAY, 12)
                                    set(java.util.Calendar.MINUTE, 0)
                                    set(java.util.Calendar.SECOND, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }
                                val chosenCal = java.util.Calendar.getInstance().apply {
                                    timeInMillis = chosenMillis
                                    set(java.util.Calendar.HOUR_OF_DAY, 12)
                                    set(java.util.Calendar.MINUTE, 0)
                                    set(java.util.Calendar.SECOND, 0)
                                    set(java.util.Calendar.MILLISECOND, 0)
                                }
                                dateOffset = when (selectedDateFilter) {
                                    "Bulanan" -> {
                                        val yearDiff = chosenCal.get(java.util.Calendar.YEAR) - todayCal.get(java.util.Calendar.YEAR)
                                        val monthDiff = chosenCal.get(java.util.Calendar.MONTH) - todayCal.get(java.util.Calendar.MONTH)
                                        yearDiff * 12 + monthDiff
                                    }
                                    "Tahunan" -> chosenCal.get(java.util.Calendar.YEAR) - todayCal.get(java.util.Calendar.YEAR)
                                    else -> {
                                        val diffMs = chosenCal.timeInMillis - todayCal.timeInMillis
                                        kotlin.math.round(diffMs / 86_400_000.0).toInt()
                                    }
                                }
                                showPeriodDatePicker = false
                            }
                        )
                    }

                    // Status Filter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        statusFilters.forEach { tab ->
                            val isSelected = selectedStatusFilter == tab
                            Surface(
                                modifier = Modifier
                                    .testTag("filter_status_${tab.lowercase().replace(" ", "_")}")
                                    .clickable { selectedStatusFilter = tab },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) AccentBlue else ProCardSurfaceLight,
                                border = BorderStroke(1.dp, if (isSelected) AccentBlue else ProBorder)
                            ) {
                                Text(
                                    tab,
                                    style = NotaTheme.typography.body.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isSelected) Color.White else TextGray,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Payment Method Filter
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        paymentFilters.forEach { tab ->
                            val isSelected = selectedPaymentFilter == tab
                            val chipColor = if (isSelected) AccentEmerald else ProCardSurfaceLight
                            val borderColor = if (isSelected) AccentEmerald else ProBorder
                            val contentColor = if (isSelected) Color.Black else TextGray
                            Surface(
                                modifier = Modifier
                                    .testTag("filter_payment_${tab.lowercase().replace("-", "_")}")
                                    .clickable { selectedPaymentFilter = tab },
                                shape = RoundedCornerShape(8.dp),
                                color = chipColor,
                                border = BorderStroke(1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (tab != "Semua") {
                                        Icon(
                                            imageVector = getPaymentIcon(tab),
                                            contentDescription = null,
                                            tint = contentColor,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                    Text(
                                        text = if (tab == "Semua") "Semua Bayar" else tab,
                                        style = NotaTheme.typography.body.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 11.5.sp
                                        ),
                                        color = contentColor
                                    )
                                }
                            }
                        }
                    }

                    // Nota Category Filter
                    val categoryFilters = remember(availableCategories) {
                        listOf("Semua") + availableCategories
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categoryFilters.forEach { cat ->
                            val isSelected = selectedCategoryFilter.equals(cat, ignoreCase = true)
                            val accent = if (cat == "Semua") AccentCyan else NotaCategoryEngine.getCategoryAccentColor(cat)
                            val chipBg = if (isSelected) accent.copy(alpha = 0.22f) else ProCardSurfaceLight
                            val borderColor = if (isSelected) accent else ProBorder
                            val contentColor = if (isSelected) Color.White else TextGray
                            Surface(
                                modifier = Modifier
                                    .testTag("filter_category_${cat.lowercase().replace(" ", "_")}")
                                    .clickable { selectedCategoryFilter = cat },
                                shape = RoundedCornerShape(8.dp),
                                color = chipBg,
                                border = BorderStroke(1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (cat != "Semua") {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(accent, CircleShape)
                                        )
                                    }
                                    Text(
                                        text = if (cat == "Semua") "Semua Kategori" else cat,
                                        style = NotaTheme.typography.body.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 11.5.sp
                                        ),
                                        color = contentColor
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact Search Bar (Below categories, above riwayat nota)
                HomeSearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onClear = {
                        searchQuery = ""
                        focusManager.clearFocus()
                    },
                    onSearchAction = { focusManager.clearFocus() }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 1.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "RIWAYAT NOTA (${filteredNotas.size})",
                        style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                        color = TextMuted
                    )
                    if (searchQuery.isNotBlank()) {
                        Text(
                            text = "Pencarian: \"${searchQuery.trim()}\"",
                            style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Medium),
                            color = Color(0xFF93C5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                HorizontalDivider(color = ProBorder.copy(alpha = 0.5f))
            }

            // Scrollable Grafik Penjualan Bulanan & Riwayat Nota List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isSalesChartExpanded) {
                    item(key = "monthly_sales_chart") {
                        com.ekofebri.nota.ui.components.MonthlySalesChartCard(
                            monthlyPoints = monthlySalesPoints,
                            categorySeriesList = categoryMonthlySalesSeries,
                            availableCategories = availableCategories,
                            selectedChartFilter = selectedChartCategoryFilter,
                            onSelectedChartFilterChange = { selectedChartCategoryFilter = it },
                            isExpanded = isSalesChartExpanded,
                            onToggleExpanded = { isSalesChartExpanded = !isSalesChartExpanded },
                            monthCount = chartMonthCount,
                            onMonthCountChange = { chartMonthCount = it }
                        )
                    }
                }

                if (filteredNotas.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .background(PrimaryGradient, CircleShape)
                                        .padding(3.dp)
                                        .background(ProBackground, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (searchQuery.isNotBlank()) Icons.Default.Search else Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = null,
                                        modifier = Modifier.size(34.dp),
                                        tint = AccentBlue
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "Tidak ada nota untuk \"${searchQuery.trim()}\"" else "Tidak ada nota sesuai filter",
                                    style = NotaTheme.typography.heading.copy(fontSize = 15.sp),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (searchQuery.isNotBlank()) "Coba kata kunci pelanggan, barang, atau hapus filter lain" else "Ubah filter atau ketuk Buat Nota untuk mencatat transaksi",
                                    style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                    color = TextGray
                                )
                                if (searchQuery.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    TextButton(
                                        onClick = { searchQuery = "" },
                                        colors = ButtonDefaults.textButtonColors(contentColor = AccentBlue)
                                    ) {
                                        Text("Reset Pencarian", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(filteredNotas, key = { it.id }) { nota ->
                        val isChecklistExpanded = expandedChecklistNotaIds.contains(nota.id)
                        NotaItemCard(
                            nota = nota,
                            categoryBreakdown = notaBreakdownMap[nota.id],
                            selectedCategoryFilter = selectedCategoryFilter,
                            showDetailedItems = queryTokens.isNotEmpty(),
                            isChecklistExpanded = isChecklistExpanded,
                            onToggleChecklistExpand = {
                                expandedChecklistNotaIds = if (isChecklistExpanded) {
                                    expandedChecklistNotaIds - nota.id
                                } else {
                                    expandedChecklistNotaIds + nota.id
                                }
                            },
                            onToggleItemDone = { itemIndex -> onToggleItemDone(nota.id, itemIndex) },
                            onSetItemDoneQuantity = { itemIndex, doneQty -> onSetItemDoneQuantity(nota.id, itemIndex, doneQty) },
                            onSetAllItemsDone = { allDone -> onSetAllItemsDone(nota.id, allDone) },
                            onTogglePickedUp = { onTogglePickedUp(nota.id, !nota.isPickedUp) },
                            onTogglePaymentStatus = {
                                val nextStatus = if (nota.status.equals("Lunas", ignoreCase = true)) "Tagihan" else "Lunas"
                                onTogglePaymentStatus(nota.id, nextStatus)
                            },
                            onClick = { onNotaClick(nota) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HomeHeader(totalNotas: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Halo, Eko 👋",
            style = NotaTheme.typography.title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Text(
            "$totalNotas Transaksi",
            style = NotaTheme.typography.label.copy(fontSize = 10.5.sp),
            color = TextMuted
        )
    }
}

@Composable
fun HomeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSearchAction: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 42.dp),
        shape = RoundedCornerShape(10.dp),
        color = ProCardSurface,
        border = BorderStroke(1.dp, if (query.isNotEmpty()) AccentBlue.copy(alpha = 0.8f) else ProBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Cari nota",
                tint = if (query.isNotEmpty()) AccentBlue else TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Cari pelanggan, barang dibeli, atau no. nota...",
                        style = NotaTheme.typography.body.copy(fontSize = 12.5.sp),
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = NotaTheme.typography.body.copy(
                        fontSize = 13.sp,
                        color = Color.White
                    ),
                    cursorBrush = SolidColor(AccentBlue),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("home_search_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Hapus pencarian",
                        tint = TextGray,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotaItemCard(
    nota: Nota,
    categoryBreakdown: NotaCategoryBreakdown? = null,
    selectedCategoryFilter: String = "Semua",
    showDetailedItems: Boolean = false,
    isChecklistExpanded: Boolean = false,
    onToggleChecklistExpand: () -> Unit = {},
    onToggleItemDone: (Int) -> Unit = {},
    onSetItemDoneQuantity: (Int, Double) -> Unit = { _, _ -> },
    onSetAllItemsDone: (Boolean) -> Unit = {},
    onTogglePickedUp: () -> Unit = {},
    onTogglePaymentStatus: () -> Unit = {},
    onClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isLunas = nota.status.equals("Lunas", ignoreCase = true)
    val statusColor = if (isLunas) AccentEmerald else AccentAmber
    val paymentCategory = getPaymentCategory(nota.paymentMethod)
    val paymentIcon = getPaymentIcon(paymentCategory)
    val doneCount = nota.items.count { it.isFullyDone() }
    val partialCount = nota.items.count { it.isPartiallyDone() }
    val totalCount = nota.items.size
    val allItemsDone = totalCount > 0 && doneCount == totalCount
    val hasPartialProgress = partialCount > 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nota_item_card_${nota.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isChecklistExpanded) AccentBlue.copy(alpha = 0.6f) else ProBorder
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = paymentIcon,
                            contentDescription = "$paymentCategory - ${nota.status}",
                            tint = statusColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    val activeCatSubtotal = if (selectedCategoryFilter != "Semua") {
                        categoryBreakdown?.subtotalFor(selectedCategoryFilter) ?: 0L
                    } else {
                        0L
                    }
                    val hasMixedCats = (categoryBreakdown?.orderedCategories?.size ?: 1) > 1
                    val showCategoryPortion = selectedCategoryFilter != "Semua" &&
                        (hasMixedCats || (activeCatSubtotal > 0L && activeCatSubtotal != nota.calculateSubtotal()))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            nota.customerName,
                            style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 14.5.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                nota.total,
                                style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 14.5.sp),
                                color = Color.White
                            )
                            if (showCategoryPortion) {
                                Text(
                                    text = "$selectedCategoryFilter: Rp ${formatCurrency(activeCatSubtotal)}",
                                    style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                    color = NotaCategoryEngine.getCategoryAccentColor(selectedCategoryFilter)
                                )
                            }
                        }
                    }

                    if (nota.items.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val itemsSummary = if (showDetailedItems) {
                                nota.items.joinToString(", ") { item ->
                                    val qtyStr = formatQuantityDisplay(item.quantity, fallback = "")
                                    val unitStr = item.unit.trim()
                                    val qtyPrefix = if (qtyStr.isNotEmpty() && qtyStr != "1") {
                                        if (unitStr.isNotEmpty()) "${qtyStr} ${unitStr} " else "${qtyStr}x "
                                    } else {
                                        ""
                                    }
                                    "$qtyPrefix${item.name}"
                                }
                            } else {
                                nota.items.joinToString(", ") { it.name }
                            }
                            Text(
                                text = itemsSummary,
                                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                color = if (showDetailedItems) Color(0xFFCBD5E1) else TextGray,
                                maxLines = if (showDetailedItems) 3 else 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))

                            val partialColor = Color(0xFF38BDF8)
                            val progressBg = when {
                                allItemsDone -> AccentEmerald.copy(alpha = 0.2f)
                                hasPartialProgress -> partialColor.copy(alpha = 0.2f)
                                doneCount > 0 -> AccentAmber.copy(alpha = 0.2f)
                                else -> ProCardSurfaceLight
                            }
                            val progressTint = when {
                                allItemsDone -> AccentEmerald
                                hasPartialProgress -> partialColor
                                doneCount > 0 -> AccentAmber
                                else -> TextGray
                            }
                            val badgeText = when {
                                allItemsDone -> "Dibuat $doneCount/$totalCount"
                                totalCount == 1 && partialCount == 1 -> {
                                    val singleItem = nota.items.first()
                                    "Dibuat ${formatQuantityAmount(singleItem.resolvedDoneQty())}/${formatQuantityAmount(singleItem.parsedTotalQty())}"
                                }
                                hasPartialProgress -> "Sebagian $doneCount/$totalCount"
                                doneCount > 0 -> "Dibuat $doneCount/$totalCount"
                                else -> "Pesanan 0/$totalCount"
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .clickable { onToggleChecklistExpand() }
                                    .testTag("nota_checklist_toggle_${nota.id}"),
                                shape = RoundedCornerShape(7.dp),
                                color = progressBg,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (isChecklistExpanded) AccentBlue else progressTint.copy(alpha = 0.35f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = progressTint
                                    )
                                    Icon(
                                        imageVector = if (isChecklistExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = if (isChecklistExpanded) "Tutup checklist pesanan" else "Buka checklist pesanan",
                                        tint = progressTint,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    val resolvedCategories = categoryBreakdown?.orderedCategories?.takeIf { it.isNotEmpty() }
                        ?: listOf(nota.resolvedCategory())
                    val prioritizedCategories = if (
                        selectedCategoryFilter != "Semua" &&
                        resolvedCategories.any { it.equals(selectedCategoryFilter, ignoreCase = true) }
                    ) {
                        val matched = resolvedCategories.first { it.equals(selectedCategoryFilter, ignoreCase = true) }
                        listOf(matched) + resolvedCategories.filterNot { it.equals(selectedCategoryFilter, ignoreCase = true) }
                    } else {
                        resolvedCategories
                    }
                    val isMultiCategory = prioritizedCategories.size > 1

                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${nota.referenceCode} • ${nota.date}",
                            style = NotaTheme.typography.label.copy(fontSize = 10.5.sp),
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!isMultiCategory) {
                                val singleCat = prioritizedCategories.first()
                                val catColor = NotaCategoryEngine.getCategoryAccentColor(singleCat)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = catColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, catColor.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = singleCat,
                                        style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = catColor,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AccentBlue.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    paymentCategory,
                                    style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                    color = Color(0xFF93C5FD),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = statusColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    nota.status,
                                    style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = statusColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    if (isMultiCategory) {
                        Spacer(modifier = Modifier.height(5.dp))
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            prioritizedCategories.forEach { catName ->
                                val catColor = NotaCategoryEngine.getCategoryAccentColor(catName)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = catColor.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, catColor.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = catName,
                                        style = NotaTheme.typography.label.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                                        color = catColor,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (nota.notes.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 13.dp, end = 13.dp, bottom = 8.dp)
                        .testTag("nota_card_notes_${nota.id}"),
                    shape = RoundedCornerShape(9.dp),
                    color = AccentAmber.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Notes,
                            contentDescription = "Catatan tambahan",
                            tint = AccentAmber,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(13.dp)
                        )
                        Text(
                            text = nota.notes.trim(),
                            style = NotaTheme.typography.label.copy(fontSize = 11.5.sp, lineHeight = 15.sp),
                            color = Color(0xFFFDE68A),
                            maxLines = if (showDetailedItems) 4 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Compact Footer Strip: Checklist Pengambilan + Menu Aksi Kartu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 13.dp, end = 10.dp, bottom = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val pickupBg = if (nota.isPickedUp) AccentEmerald.copy(alpha = 0.16f) else ProCardSurfaceLight
                val pickupTint = if (nota.isPickedUp) AccentEmerald else Color(0xFFFBBF24)
                val pickupBorder = if (nota.isPickedUp) AccentEmerald.copy(alpha = 0.45f) else ProBorder
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onTogglePickedUp() }
                        .testTag("nota_pickup_toggle_${nota.id}"),
                    shape = RoundedCornerShape(8.dp),
                    color = pickupBg,
                    border = BorderStroke(1.dp, pickupBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (nota.isPickedUp) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                            contentDescription = if (nota.isPickedUp) "Pesanan sudah diambil" else "Pesanan belum diambil",
                            tint = pickupTint,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (nota.isPickedUp) "Sudah Diambil" else "Belum Diambil",
                            style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                            color = pickupTint
                        )
                    }
                }

                Box {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { menuExpanded = true }
                            .testTag("nota_card_menu_button_${nota.id}"),
                        shape = RoundedCornerShape(8.dp),
                        color = ProCardSurfaceLight.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, com.ekofebri.nota.ui.theme.CardBorderGradient)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Menu aksi nota",
                                tint = TextGray,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Menu",
                                style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold),
                                color = TextGray
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(ProCardSurface)
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (isLunas) "Tandai Belum Lunas" else "Tandai Sudah Lunas",
                                    style = NotaTheme.typography.body.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isLunas) Icons.Default.PendingActions else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isLunas) AccentAmber else AccentEmerald
                                )
                            },
                            colors = MenuDefaults.itemColors(textColor = Color.White),
                            onClick = {
                                menuExpanded = false
                                onTogglePaymentStatus()
                            },
                            modifier = Modifier.testTag("nota_menu_payment_status_${nota.id}")
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (nota.isPickedUp) "Tandai Belum Diambil" else "Tandai Sudah Diambil",
                                    style = NotaTheme.typography.body.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (nota.isPickedUp) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    tint = if (nota.isPickedUp) AccentEmerald else AccentAmber
                                )
                            },
                            colors = MenuDefaults.itemColors(textColor = Color.White),
                            onClick = {
                                menuExpanded = false
                                onTogglePickedUp()
                            },
                            modifier = Modifier.testTag("nota_menu_pickup_${nota.id}")
                        )
                        if (nota.items.isNotEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Pesanan Dibuat ($doneCount/$totalCount)",
                                        style = NotaTheme.typography.body.copy(fontSize = 13.sp),
                                        color = Color.White
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Inventory2,
                                        contentDescription = null,
                                        tint = AccentBlue
                                    )
                                },
                                colors = MenuDefaults.itemColors(textColor = Color.White),
                                onClick = {
                                    menuExpanded = false
                                    onToggleChecklistExpand()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Lihat Detail & Struk",
                                    style = NotaTheme.typography.body.copy(fontSize = 13.sp),
                                    color = Color.White
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = TextGray
                                )
                            },
                            colors = MenuDefaults.itemColors(textColor = Color.White),
                            onClick = {
                                menuExpanded = false
                                onClick()
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = isChecklistExpanded && nota.items.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ProBackground.copy(alpha = 0.45f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HorizontalDivider(color = ProBorder.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val headerText = when {
                            allItemsDone -> "PESANAN SUDAH DIBUAT ($doneCount/$totalCount)"
                            totalCount == 1 && partialCount == 1 -> {
                                val singleItem = nota.items.first()
                                "PESANAN DIBUAT (${formatQuantityAmount(singleItem.resolvedDoneQty())}/${formatQuantityAmount(singleItem.parsedTotalQty())})"
                            }
                            partialCount > 0 -> "PESANAN DIBUAT ($doneCount/$totalCount • $partialCount SEBAGIAN)"
                            else -> "PESANAN SUDAH DIBUAT ($doneCount/$totalCount)"
                        }
                        Text(
                            text = headerText,
                            style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                            color = TextMuted
                        )
                        Text(
                            text = if (allItemsDone) "Reset Belum" else "Tandai Semua",
                            style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            color = if (allItemsDone) TextGray else AccentEmerald,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onSetAllItemsDone(!allItemsDone) }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                .testTag("nota_mark_all_${nota.id}")
                        )
                    }

                    nota.items.forEachIndexed { index, item ->
                        NotaChecklistItemRow(
                            notaId = nota.id,
                            index = index,
                            item = item,
                            onToggleFullDone = { onToggleItemDone(index) },
                            onSetDoneQuantity = { qty -> onSetItemDoneQuantity(index, qty) }
                        )
                    }
                }
            }
        }
    }
}

fun getPaymentCategory(paymentMethod: String): String {
    val normalized = paymentMethod.trim().lowercase()
    return when {
        normalized.contains("transfer") || normalized.contains("bank") -> "Transfer"
        normalized.contains("qris") -> "QRIS"
        normalized.contains("wallet") || normalized.contains("dana") || normalized.contains("ovo") || normalized.contains("gopay") || normalized.contains("shopeepay") -> "E-Wallet"
        else -> "Tunai"
    }
}

fun getPaymentIcon(paymentCategory: String): ImageVector {
    return when (paymentCategory) {
        "Transfer" -> Icons.Default.CreditCard
        "QRIS" -> Icons.Default.QrCode
        "E-Wallet" -> Icons.Default.Wallet
        else -> Icons.Default.Payments
    }
}

fun formatCurrency(amount: Long): String = NotaDateUtils.formatCurrency(amount)

fun Nota.calculateSubtotal(): Long {
    if (subtotal > 0L) return subtotal
    if (items.isNotEmpty()) {
        val sum = items.sumOf { item ->
            val price = item.price.trim().replace(HOME_DIGITS_ONLY_REGEX, "").toLongOrNull() ?: 0L
            calculateItemSubtotal(item.quantity.ifBlank { "1" }, price)
        }
        if (sum > 0L) return sum
    }
    val totalVal = try {
        total.replace(HOME_DIGITS_ONLY_REGEX, "").toLong()
    } catch (e: Exception) { 0L }
    return (totalVal - shippingCost + discount).coerceAtLeast(0L)
}

private fun buildMonthlySalesPoints(
    notas: List<Nota>,
    monthCount: Int
): List<com.ekofebri.nota.ui.components.MonthlySalesPoint> {
    val safeCount = monthCount.coerceIn(1, 12)
    val idLocale = java.util.Locale("id", "ID")
    val shortFormatter = java.text.SimpleDateFormat("MMM", idLocale)
    val fullFormatter = java.text.SimpleDateFormat("MMM yyyy", idLocale)

    val parsedByMonth = notas.mapNotNull { nota ->
        val cal = parseNotaToCalendar(nota.date, nota.id) ?: return@mapNotNull null
        val key = cal.get(java.util.Calendar.YEAR) to cal.get(java.util.Calendar.MONTH)
        key to nota
    }.groupBy(
        keySelector = { it.first },
        valueTransform = { it.second }
    )

    val anchor = java.util.Calendar.getInstance()
    return (safeCount - 1 downTo 0).map { offsetBack ->
        val cal = (anchor.clone() as java.util.Calendar).apply {
            set(java.util.Calendar.DAY_OF_MONTH, 1)
            add(java.util.Calendar.MONTH, -offsetBack)
        }
        val key = cal.get(java.util.Calendar.YEAR) to cal.get(java.util.Calendar.MONTH)
        val monthNotas = parsedByMonth[key].orEmpty()
        val totalAmount = monthNotas.sumOf { it.calculateSubtotal() }
        val lunasAmount = monthNotas
            .filter { it.status.equals("Lunas", ignoreCase = true) }
            .sumOf { it.calculateSubtotal() }
        com.ekofebri.nota.ui.components.MonthlySalesPoint(
            shortLabel = shortFormatter.format(cal.time).replace(".", ""),
            fullLabel = fullFormatter.format(cal.time).replace(".", ""),
            totalAmount = totalAmount,
            lunasAmount = lunasAmount,
            notaCount = monthNotas.size
        )
    }
}

private fun buildCategoryMonthlySalesSeries(
    notas: List<Nota>,
    notaBreakdownMap: Map<String, NotaCategoryBreakdown>,
    categories: List<String>,
    monthCount: Int
): List<com.ekofebri.nota.ui.components.CategoryMonthlySalesSeries> {
    val safeCount = monthCount.coerceIn(1, 12)
    val idLocale = java.util.Locale("id", "ID")
    val shortFormatter = java.text.SimpleDateFormat("MMM", idLocale)
    val fullFormatter = java.text.SimpleDateFormat("MMM yyyy", idLocale)

    val parsedByMonth = notas.mapNotNull { nota ->
        val cal = parseNotaToCalendar(nota.date, nota.id) ?: return@mapNotNull null
        val key = cal.get(java.util.Calendar.YEAR) to cal.get(java.util.Calendar.MONTH)
        key to nota
    }.groupBy(
        keySelector = { it.first },
        valueTransform = { it.second }
    )

    val anchor = java.util.Calendar.getInstance()
    val monthBuckets = (safeCount - 1 downTo 0).map { offsetBack ->
        val cal = (anchor.clone() as java.util.Calendar).apply {
            set(java.util.Calendar.DAY_OF_MONTH, 1)
            add(java.util.Calendar.MONTH, -offsetBack)
        }
        Triple(
            cal.get(java.util.Calendar.YEAR) to cal.get(java.util.Calendar.MONTH),
            shortFormatter.format(cal.time).replace(".", ""),
            fullFormatter.format(cal.time).replace(".", "")
        )
    }

    val distinctPalette = listOf(
        AccentCyan,
        AccentPurple,
        AccentEmerald,
        AccentAmber,
        AccentBlue,
        AccentRose,
        Color(0xFF38BDF8),
        Color(0xFFF472B6),
        Color(0xFFA3E635)
    )
    val usedColors = mutableSetOf<Color>()

    return categories.map { category ->
        val baseColor = NotaCategoryEngine.getCategoryAccentColor(category)
        val chartColor = if (usedColors.add(baseColor)) {
            baseColor
        } else {
            distinctPalette.firstOrNull { usedColors.add(it) } ?: baseColor
        }

        val points = monthBuckets.map { (key, shortLabel, fullLabel) ->
            val catMonthNotas = parsedByMonth[key]
                .orEmpty()
                .filter { nota ->
                    notaBreakdownMap[nota.id]?.containsCategory(category)
                        ?: nota.resolvedCategory().equals(category, ignoreCase = true)
                }
            val totalAmount = catMonthNotas.sumOf { nota ->
                notaBreakdownMap[nota.id]?.subtotalFor(category) ?: 0L
            }
            val lunasAmount = catMonthNotas
                .filter { it.status.equals("Lunas", ignoreCase = true) }
                .sumOf { nota ->
                    notaBreakdownMap[nota.id]?.subtotalFor(category) ?: 0L
                }
            com.ekofebri.nota.ui.components.MonthlySalesPoint(
                shortLabel = shortLabel,
                fullLabel = fullLabel,
                totalAmount = totalAmount,
                lunasAmount = lunasAmount,
                notaCount = catMonthNotas.size
            )
        }

        com.ekofebri.nota.ui.components.CategoryMonthlySalesSeries(
            category = category,
            accentColor = chartColor,
            monthlyPoints = points,
            totalAmount = points.sumOf { it.totalAmount },
            lunasAmount = points.sumOf { it.lunasAmount },
            notaCount = points.sumOf { it.notaCount }
        )
    }.sortedWith(
        compareByDescending<com.ekofebri.nota.ui.components.CategoryMonthlySalesSeries> { it.totalAmount }
            .thenBy { it.category.lowercase() }
    )
}

internal fun parseNotaToCalendar(dateStr: String, notaId: String = ""): java.util.Calendar? {
    return NotaDateUtils.parseNotaToCalendar(dateStr, notaId)
}
