package com.eco.nota.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eco.nota.ui.screens.formatCurrency
import com.eco.nota.ui.theme.AccentAmber
import com.eco.nota.ui.theme.AccentBlue
import com.eco.nota.ui.theme.AccentCyan
import com.eco.nota.ui.theme.AccentEmerald
import com.eco.nota.ui.theme.CardBorderGradient
import com.eco.nota.ui.theme.NotaTheme
import com.eco.nota.ui.theme.ProBorder
import com.eco.nota.ui.theme.ProCardSurface
import com.eco.nota.ui.theme.ProCardSurfaceLight
import com.eco.nota.ui.theme.TextGray
import com.eco.nota.ui.theme.TextMuted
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
import com.patrykandpatrick.vico.core.component.shape.Shapes
import com.patrykandpatrick.vico.core.entry.ChartEntryModel
import com.patrykandpatrick.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatrick.vico.core.entry.entryOf
import java.util.Locale

data class MonthlySalesPoint(
    val shortLabel: String,
    val fullLabel: String,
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
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    monthCount: Int,
    onMonthCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var chartType by remember { mutableStateOf(MonthlyChartType.BAR) }

    val hasAnySales = remember(monthlyPoints) {
        monthlyPoints.any { it.totalAmount > 0L }
    }
    val totalRangeSales = remember(monthlyPoints) {
        monthlyPoints.sumOf { it.totalAmount }
    }
    val currentMonthPoint = monthlyPoints.lastOrNull()
    val avgMonthlySales = remember(monthlyPoints, totalRangeSales) {
        if (monthlyPoints.isEmpty()) 0L else totalRangeSales / monthlyPoints.size
    }
    val bestMonthPoint = remember(monthlyPoints) {
        monthlyPoints.maxByOrNull { it.totalAmount }
    }

    val modelProducer = remember { ChartEntryModelProducer() }
    LaunchedEffect(monthlyPoints) {
        val entries = monthlyPoints.mapIndexed { index, point ->
            entryOf(index.toFloat(), point.totalAmount.toFloat())
        }
        modelProducer.setEntries(entries)
    }

    val bottomAxisFormatter = remember(monthlyPoints) {
        AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
            val idx = value.toInt()
            monthlyPoints.getOrNull(idx)?.shortLabel ?: ""
        }
    }

    val startAxisFormatter = remember {
        AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
            formatCompactRupiah(value.toLong())
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
        border = BorderStroke(1.dp, CardBorderGradient)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Collapsible Header (always accessible, minimum 48dp touch height)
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
                            text = if (currentMonthPoint != null && currentMonthPoint.totalAmount > 0L) {
                                "${currentMonthPoint.fullLabel}: Rp ${formatCurrency(currentMonthPoint.totalAmount)}"
                            } else {
                                "$monthCount bulan terakhir • Ketuk untuk lihat grafik"
                            },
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

                    // Chart Controls: Batang/Garis & 6 Bln/12 Bln
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Chart type toggle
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

                        // Range toggle (6 Bln / 12 Bln)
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

                    if (!hasAnySales) {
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
                                    text = "Belum ada penjualan di $monthCount bulan terakhir",
                                    style = NotaTheme.typography.body.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Grafik bulanan otomatis terisi saat nota transaksi dibuat.",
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
                                val scrollSpec = rememberChartScrollSpec<ChartEntryModel>(
                                    isScrollEnabled = monthCount > 6
                                )

                                val barColumn = lineComponent(
                                    color = AccentCyan,
                                    thickness = if (monthCount > 6) 14.dp else 20.dp,
                                    shape = Shapes.roundedCornerShape(
                                        topLeftPercent = 35,
                                        topRightPercent = 35
                                    ),
                                    dynamicShader = Brush.verticalGradient(
                                        listOf(AccentCyan, AccentBlue)
                                    ).toDynamicShader()
                                )

                                val chartModifier = Modifier
                                    .fillMaxWidth()
                                    .height(185.dp)
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("monthly_sales_vico_chart")

                                if (chartType == MonthlyChartType.BAR) {
                                    Chart(
                                        chart = columnChart(
                                            columns = listOf(barColumn),
                                            spacing = if (monthCount > 6) 12.dp else 18.dp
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
                                            lines = listOf(
                                                lineSpec(
                                                    lineColor = AccentCyan,
                                                    lineThickness = 2.5.dp,
                                                    lineBackgroundShader = Brush.verticalGradient(
                                                        listOf(
                                                            AccentCyan.copy(alpha = 0.38f),
                                                            AccentBlue.copy(alpha = 0.04f)
                                                        )
                                                    ).toDynamicShader(),
                                                    point = lineComponent(
                                                        color = Color(0xFF7DE3FF),
                                                        thickness = 7.dp,
                                                        shape = Shapes.pillShape
                                                    ),
                                                    pointSize = 7.dp
                                                )
                                            ),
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

                        // Compact Summary Row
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
