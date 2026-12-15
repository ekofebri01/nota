package com.ekofebri.nota.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.ui.screens.formatCurrency
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyan
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.CardBorderGradient
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.patrykandpatrick.vico.compose.axis.axisGuidelineComponent
import com.patrykandpatrick.vico.compose.axis.axisLabelComponent
import com.patrykandpatrick.vico.compose.axis.axisLineComponent
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.compose.chart.line.lineSpec
import com.patrykandpatrick.vico.compose.chart.scroll.rememberChartScrollSpec
import com.patrykandpatrick.vico.compose.component.lineComponent
import com.patrykandpatrick.vico.compose.component.shape.shader.toDynamicShader
import com.patrykandpatrick.vico.compose.m3.style.m3ChartStyle
import com.patrykandpatrick.vico.compose.style.ProvideChartStyle
import com.patrykandpatrick.vico.core.axis.AxisItemPlacer
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.chart.column.ColumnChart
import com.patrykandpatrick.vico.core.component.shape.Shapes
import com.patrykandpatrick.vico.core.entry.ChartEntryModel
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import java.util.Locale
import kotlin.math.roundToInt

const val CHART_FILTER_ALL_CATEGORIES = "Semua"
const val CHART_FILTER_TOTAL = "__TOTAL__"

data class MonthlySalesPoint(
    val shortLabel: String,
    val fullLabel: String,
    val totalAmount: Long,
    val lunasAmount: Long,
    val notaCount: Int
)

data class CategoryMonthlySalesSeries(
    val category: String,
    val accentColor: Color,
    val monthlyPoints: List<MonthlySalesPoint>,
    val totalAmount: Long,
    val lunasAmount: Long,
    val notaCount: Int
)

enum class MonthlyChartType {
    BAR,
    LINE
}

@Composable
fun MonthlySalesChartCard(
    monthlyPoints: List<MonthlySalesPoint>,
    categorySeriesList: List<CategoryMonthlySalesSeries>,
    availableCategories: List<String>,
    selectedChartFilter: String,
    onSelectedChartFilterChange: (String) -> Unit,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    monthCount: Int,
    onMonthCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var chartType by remember { mutableStateOf(MonthlyChartType.BAR) }

    val activeCategorySeries = remember(categorySeriesList) {
        categorySeriesList.filter { it.totalAmount > 0L }
    }

    val isAllCategoriesMode = selectedChartFilter == CHART_FILTER_ALL_CATEGORIES
    val isTotalMode = selectedChartFilter == CHART_FILTER_TOTAL

    val selectedSingleSeries = remember(categorySeriesList, selectedChartFilter) {
        if (isAllCategoriesMode || isTotalMode) {
            null
        } else {
            categorySeriesList.firstOrNull { it.category.equals(selectedChartFilter, ignoreCase = true) }
        }
    }

    // Points used for X-axis labels and single-series summaries
    val displayedSinglePoints = remember(isTotalMode, selectedSingleSeries, monthlyPoints) {
        when {
            isTotalMode -> monthlyPoints
            selectedSingleSeries != null -> selectedSingleSeries.monthlyPoints
            else -> monthlyPoints
        }
    }

    // Series currently plotted on the chart
    val plottedSeries = remember(
        isAllCategoriesMode,
        isTotalMode,
        activeCategorySeries,
        selectedSingleSeries,
        monthlyPoints
    ) {
        when {
            isAllCategoriesMode -> activeCategorySeries
            isTotalMode -> listOf(
                CategoryMonthlySalesSeries(
                    category = "Total",
                    accentColor = AccentCyan,
                    monthlyPoints = monthlyPoints,
                    totalAmount = monthlyPoints.sumOf { it.totalAmount },
                    lunasAmount = monthlyPoints.sumOf { it.lunasAmount },
                    notaCount = monthlyPoints.sumOf { it.notaCount }
                )
            )
            selectedSingleSeries != null -> listOf(selectedSingleSeries)
            else -> emptyList()
        }
    }

    val hasAnySales = remember(plottedSeries) {
        plottedSeries.any { series -> series.monthlyPoints.any { it.totalAmount > 0L } }
    }

    val totalRangeSales = remember(isAllCategoriesMode, activeCategorySeries, displayedSinglePoints) {
        if (isAllCategoriesMode) {
            activeCategorySeries.sumOf { it.totalAmount }
        } else {
            displayedSinglePoints.sumOf { it.totalAmount }
        }
    }

    val currentMonthPoint = displayedSinglePoints.lastOrNull()
    val avgMonthlySales = remember(displayedSinglePoints, totalRangeSales) {
        if (displayedSinglePoints.isEmpty()) 0L else totalRangeSales / displayedSinglePoints.size
    }
    val bestMonthPoint = remember(displayedSinglePoints) {
        displayedSinglePoints.maxByOrNull { it.totalAmount }
    }
    val topCategorySeries = remember(activeCategorySeries) {
        activeCategorySeries.maxByOrNull { it.totalAmount }
    }

    val modelProducer = remember { ChartEntryModelProducer() }
    LaunchedEffect(plottedSeries, hasAnySales) {
        if (!hasAnySales || plottedSeries.isEmpty()) {
            modelProducer.setEntries(emptyList<com.patrykandpatrick.vico.core.entry.FloatEntry>())
        } else {
            val seriesEntries = plottedSeries.map { series ->
                series.monthlyPoints.mapIndexed { index, point ->
                    entryOf(index.toFloat(), point.totalAmount.toFloat())
                }
            }
            modelProducer.setEntries(seriesEntries)
        }
    }

    val bottomAxisFormatter = remember(monthlyPoints) {
        AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
            val idx = value.roundToInt()
            monthlyPoints.getOrNull(idx)?.shortLabel ?: ""
        }
    }

    val startAxisFormatter = remember {
        AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
            formatCompactRupiah(value.toLong())
        }
    }

    val headerSubtitle = remember(
        isAllCategoriesMode,
        isTotalMode,
        selectedChartFilter,
        currentMonthPoint,
        activeCategorySeries,
        monthCount
    ) {
        when {
            isAllCategoriesMode -> {
                val monthAmount = currentMonthPoint?.totalAmount ?: 0L
                if (monthAmount > 0L && currentMonthPoint != null) {
                    val catCount = activeCategorySeries.size
                    "${currentMonthPoint.fullLabel}: Rp ${formatCurrency(monthAmount)} • $catCount kategori"
                } else {
                    "$monthCount bulan terakhir • Perbandingan kategori"
                }
            }
            isTotalMode -> {
                if (currentMonthPoint != null && currentMonthPoint.totalAmount > 0L) {
                    "${currentMonthPoint.fullLabel}: Rp ${formatCurrency(currentMonthPoint.totalAmount)} (Total)"
                } else {
                    "$monthCount bulan terakhir • Total gabungan"
                }
            }
            else -> {
                val monthAmount = currentMonthPoint?.totalAmount ?: 0L
                if (monthAmount > 0L && currentMonthPoint != null) {
                    "$selectedChartFilter • ${currentMonthPoint.fullLabel}: Rp ${formatCurrency(monthAmount)}"
                } else {
                    "$selectedChartFilter • $monthCount bulan terakhir"
                }
            }
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
        border = BorderStroke(1.dp, CardBorderGradient)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Collapsible Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpanded)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("monthly_sales_chart_toggle"),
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
                        color = AccentCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (chartType == MonthlyChartType.BAR) {
                                    Icons.Default.BarChart
                                } else {
                                    Icons.AutoMirrored.Filled.ShowChart
                                },
                                contentDescription = "Grafik Penjualan Bulanan",
                                tint = AccentCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GRAFIK PENJUALAN BULANAN",
                            style = NotaTheme.typography.label.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = headerSubtitle,
                            style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                            color = TextGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isExpanded) AccentBlue.copy(alpha = 0.2f) else ProCardSurfaceLight,
                    border = BorderStroke(
                        1.dp,
                        if (isExpanded) AccentBlue.copy(alpha = 0.5f) else ProBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (isExpanded) "Tutup" else "Buka",
                            style = NotaTheme.typography.label.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = if (isExpanded) Color(0xFF93C5FD) else TextGray
                        )
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Tutup Grafik" else "Buka Grafik",
                            tint = if (isExpanded) Color(0xFF93C5FD) else TextGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Expandable Chart Body
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = ProBorder.copy(alpha = 0.6f))

                    // Row 1 Controls: Batang/Garis & 6 Bln/12 Bln
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ChartToggleChip(
                                label = "Batang",
                                icon = Icons.Default.BarChart,
                                selected = chartType == MonthlyChartType.BAR,
                                onClick = { chartType = MonthlyChartType.BAR },
                                testTag = "chart_type_bar"
                            )
                            ChartToggleChip(
                                label = "Garis",
                                icon = Icons.AutoMirrored.Filled.ShowChart,
                                selected = chartType == MonthlyChartType.LINE,
                                onClick = { chartType = MonthlyChartType.LINE },
                                testTag = "chart_type_line"
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RangeChip(
                                label = "6 Bln",
                                selected = monthCount == 6,
                                onClick = { onMonthCountChange(6) },
                                testTag = "chart_range_6m"
                            )
                            RangeChip(
                                label = "12 Bln",
                                selected = monthCount == 12,
                                onClick = { onMonthCountChange(12) },
                                testTag = "chart_range_12m"
                            )
                        }
                    }

                    // Row 2 Controls: Category Filter Chips (Semua Kategori, Total, + tiap kategori)
                    val colorByCategory = remember(categorySeriesList) {
                        categorySeriesList.associate { it.category.lowercase() to it.accentColor }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryChartChip(
                            label = "Semua Kategori",
                            dotColor = null,
                            accentColor = AccentCyan,
                            selected = isAllCategoriesMode,
                            onClick = { onSelectedChartFilterChange(CHART_FILTER_ALL_CATEGORIES) },
                            testTag = "chart_category_all"
                        )
                        CategoryChartChip(
                            label = "Total",
                            dotColor = null,
                            accentColor = AccentBlue,
                            selected = isTotalMode,
                            onClick = { onSelectedChartFilterChange(CHART_FILTER_TOTAL) },
                            testTag = "chart_category_total"
                        )
                        availableCategories.forEach { catName ->
                            val isSelected = !isAllCategoriesMode &&
                                !isTotalMode &&
                                selectedChartFilter.equals(catName, ignoreCase = true)
                            val accent = colorByCategory[catName.lowercase()] ?: AccentCyan
                            CategoryChartChip(
                                label = catName,
                                dotColor = accent,
                                accentColor = accent,
                                selected = isSelected,
                                onClick = { onSelectedChartFilterChange(catName) },
                                testTag = "chart_category_${catName.lowercase().replace(" ", "_")}"
                            )
                        }
                    }

                    if (!hasAnySales || plottedSeries.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ProCardSurfaceLight.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 22.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = null,
                                    tint = AccentCyan.copy(alpha = 0.7f),
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = if (!isAllCategoriesMode && !isTotalMode) {
                                        "Belum ada penjualan kategori $selectedChartFilter di $monthCount bulan terakhir"
                                    } else {
                                        "Belum ada penjualan di $monthCount bulan terakhir"
                                    },
                                    style = NotaTheme.typography.body.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Grafik bulanan per kategori otomatis terisi saat nota transaksi dibuat.",
                                    style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                    color = TextGray
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ProCardSurfaceLight.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ProvideChartStyle(m3ChartStyle()) {
                                val axisLabel = axisLabelComponent(
                                    color = TextGray,
                                    textSize = 10.sp
                                )
                                val axisLine = axisLineComponent(
                                    color = ProBorder,
                                    thickness = 1.dp,
                                    shape = Shapes.rectShape
                                )
                                val guideline = axisGuidelineComponent(
                                    color = ProBorder.copy(alpha = 0.45f),
                                    thickness = 0.8.dp
                                )
                                val verticalPlacer = remember {
                                    AxisItemPlacer.Vertical.default(maxItemCount = 4)
                                }
                                val startAxis = rememberStartAxis(
                                    label = axisLabel,
                                    axis = axisLine,
                                    guideline = guideline,
                                    tick = null,
                                    valueFormatter = startAxisFormatter,
                                    itemPlacer = verticalPlacer
                                )
                                val bottomAxis = rememberBottomAxis(
                                    label = axisLabel,
                                    axis = axisLine,
                                    guideline = null,
                                    tick = null,
                                    valueFormatter = bottomAxisFormatter
                                )

                                val seriesCount = plottedSeries.size.coerceAtLeast(1)
                                val scrollSpec = rememberChartScrollSpec<ChartEntryModel>(
                                    isScrollEnabled = monthCount > 6 || (seriesCount >= 3 && monthCount >= 6)
                                )

                                val barThickness = when {
                                    seriesCount <= 1 -> if (monthCount > 6) 14.dp else 20.dp
                                    seriesCount == 2 -> if (monthCount > 6) 9.dp else 12.dp
                                    seriesCount == 3 -> 8.dp
                                    else -> 6.dp
                                }

                                val columns = plottedSeries.map { series ->
                                    val shaderBrush = if (seriesCount == 1 && isTotalMode) {
                                        Brush.verticalGradient(listOf(AccentCyan, AccentBlue))
                                    } else {
                                        Brush.verticalGradient(
                                            listOf(
                                                series.accentColor,
                                                series.accentColor.copy(alpha = 0.65f)
                                            )
                                        )
                                    }
                                    lineComponent(
                                        color = series.accentColor,
                                        thickness = barThickness,
                                        shape = Shapes.roundedCornerShape(
                                            topLeftPercent = 35,
                                            topRightPercent = 35
                                        ),
                                        dynamicShader = shaderBrush.toDynamicShader()
                                    )
                                }

                                val lines = plottedSeries.map { series ->
                                    lineSpec(
                                        lineColor = series.accentColor,
                                        lineThickness = 2.5.dp,
                                        lineBackgroundShader = if (seriesCount == 1) {
                                            Brush.verticalGradient(
                                                listOf(
                                                    series.accentColor.copy(alpha = 0.36f),
                                                    series.accentColor.copy(alpha = 0.03f)
                                                )
                                            ).toDynamicShader()
                                        } else {
                                            null
                                        },
                                        point = lineComponent(
                                            color = series.accentColor,
                                            thickness = if (seriesCount == 1) 7.dp else 6.dp,
                                            shape = Shapes.pillShape
                                        ),
                                        pointSize = if (seriesCount == 1) 7.dp else 6.dp
                                    )
                                }

                                val chartModifier = Modifier
                                    .fillMaxWidth()
                                    .height(195.dp)
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("monthly_sales_vico_chart")

                                if (chartType == MonthlyChartType.BAR) {
                                    Chart(
                                        chart = columnChart(
                                            columns = columns,
                                            spacing = if (monthCount > 6) 14.dp else 20.dp,
                                            innerSpacing = if (seriesCount > 1) 3.dp else 0.dp,
                                            mergeMode = ColumnChart.MergeMode.Grouped
                                        ),
                                        chartModelProducer = modelProducer,
                                        startAxis = startAxis,
                                        bottomAxis = bottomAxis,
                                        chartScrollSpec = scrollSpec,
                                        modifier = chartModifier
                                    )
                                } else {
                                    Chart(
                                        chart = lineChart(
                                            lines = lines,
                                            spacing = if (monthCount > 6) 36.dp else 46.dp
                                        ),
                                        chartModelProducer = modelProducer,
                                        startAxis = startAxis,
                                        bottomAxis = bottomAxis,
                                        chartScrollSpec = scrollSpec,
                                        modifier = chartModifier
                                    )
                                }
                            }
                        }

                        // Summary & Interactive Category Legend
                        if (isAllCategoriesMode) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "RINCIAN TIAP KATEGORI ($monthCount BLN)",
                                        style = NotaTheme.typography.label.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp
                                        ),
                                        color = TextMuted
                                    )
                                    Text(
                                        text = "Ketuk kategori untuk fokus",
                                        style = NotaTheme.typography.label.copy(fontSize = 10.sp),
                                        color = TextMuted
                                    )
                                }

                                activeCategorySeries.forEach { series ->
                                    val sharePercent = if (totalRangeSales > 0L) {
                                        ((series.totalAmount.toDouble() / totalRangeSales.toDouble()) * 100.0).roundToInt()
                                    } else {
                                        0
                                    }
                                    CategoryLegendRow(
                                        series = series,
                                        sharePercent = sharePercent,
                                        onClick = { onSelectedChartFilterChange(series.category) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ChartMetricPill(
                                    label = "Total $monthCount Bln",
                                    value = "Rp ${formatCompactRupiah(totalRangeSales)}",
                                    valueColor = Color(0xFF7DE3FF),
                                    modifier = Modifier.weight(1f)
                                )
                                ChartMetricPill(
                                    label = "Kategori Terlaris",
                                    value = topCategorySeries?.category ?: "-",
                                    valueColor = topCategorySeries?.accentColor ?: AccentEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                                ChartMetricPill(
                                    label = bestMonthPoint?.let { "Tertinggi (${it.shortLabel})" } ?: "Tertinggi",
                                    value = bestMonthPoint?.let { "Rp ${formatCompactRupiah(it.totalAmount)}" } ?: "Rp 0",
                                    valueColor = AccentAmber,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            val accent = selectedSingleSeries?.accentColor ?: Color(0xFF7DE3FF)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ChartMetricPill(
                                    label = if (isTotalMode) "Total $monthCount Bln" else "Total ${selectedSingleSeries?.category ?: selectedChartFilter}",
                                    value = "Rp ${formatCompactRupiah(totalRangeSales)}",
                                    valueColor = accent,
                                    modifier = Modifier.weight(1f)
                                )
                                ChartMetricPill(
                                    label = "Rata-rata/Bln",
                                    value = "Rp ${formatCompactRupiah(avgMonthlySales)}",
                                    valueColor = AccentEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                                ChartMetricPill(
                                    label = bestMonthPoint?.let { "Tertinggi (${it.shortLabel})" } ?: "Tertinggi",
                                    value = bestMonthPoint?.let { "Rp ${formatCompactRupiah(it.totalAmount)}" } ?: "Rp 0",
                                    valueColor = AccentAmber,
                                    modifier = Modifier.weight(1f)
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
private fun CategoryLegendRow(
    series: CategoryMonthlySalesSeries,
    sharePercent: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("chart_legend_${series.category.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(10.dp),
        color = ProCardSurfaceLight.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, series.accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(series.accentColor, CircleShape)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = series.category,
                        style = NotaTheme.typography.body.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${series.notaCount} nota • Porsi $sharePercent%",
                        style = NotaTheme.typography.label.copy(fontSize = 10.sp),
                        color = TextGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Rp ${formatCurrency(series.totalAmount)}",
                    style = NotaTheme.typography.body.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = series.accentColor,
                    maxLines = 1
                )
                Text(
                    text = "Lunas: Rp ${formatCompactRupiah(series.lunasAmount)}",
                    style = NotaTheme.typography.label.copy(fontSize = 9.5.sp),
                    color = AccentEmerald,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CategoryChartChip(
    label: String,
    dotColor: Color?,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) accentColor.copy(alpha = 0.22f) else ProCardSurfaceLight,
        border = BorderStroke(1.dp, if (selected) accentColor else ProBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (dotColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(dotColor, CircleShape)
                )
            }
            Text(
                text = label,
                style = NotaTheme.typography.label.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else TextGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChartToggleChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) AccentBlue else ProCardSurfaceLight,
        border = BorderStroke(1.dp, if (selected) AccentBlue else ProBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else TextGray,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = NotaTheme.typography.label.copy(
                    fontSize = 11.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else TextGray
            )
        }
    }
}

@Composable
private fun RangeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) AccentEmerald.copy(alpha = 0.2f) else ProCardSurfaceLight,
        border = BorderStroke(1.dp, if (selected) AccentEmerald.copy(alpha = 0.65f) else ProBorder)
    ) {
        Text(
            text = label,
            style = NotaTheme.typography.label.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) AccentEmerald else TextGray,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun ChartMetricPill(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ProCardSurfaceLight.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = NotaTheme.typography.label.copy(fontSize = 9.5.sp),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = NotaTheme.typography.body.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatCompactRupiah(amount: Long): String {
    if (amount <= 0L) return "0"
    val idLocale = Locale("id", "ID")
    return when {
        amount >= 1_000_000_000L -> {
            val valM = amount / 1_000_000_000.0
            if (valM % 1.0 == 0.0) "${valM.toLong()}M" else String.format(idLocale, "%.1fM", valM)
        }
        amount >= 1_000_000L -> {
            val valJt = amount / 1_000_000.0
            if (valJt % 1.0 == 0.0) "${valJt.toLong()}jt" else String.format(idLocale, "%.1fjt", valJt)
        }
        amount >= 1_000L -> {
            val valRb = amount / 1_000L
            "${valRb}rb"
        }
        else -> amount.toString()
    }
}
