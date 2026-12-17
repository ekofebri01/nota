package com.ekofebri.nota.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.IndeterminateCheckBox
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.minimumInteractiveComponentSize
import com.ekofebri.nota.models.NotaItemInput
import com.ekofebri.nota.models.formatQuantityAmount
import com.ekofebri.nota.models.formatQuantityDisplay
import com.ekofebri.nota.models.isFullyDone
import com.ekofebri.nota.models.isPartiallyDone
import com.ekofebri.nota.models.parseQuantityAmount
import com.ekofebri.nota.models.parsedTotalQty
import com.ekofebri.nota.models.resolvedDoneQty
import com.ekofebri.nota.models.sanitizeDecimalInput
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyan
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted

@Composable
fun NotaChecklistItemRow(
    notaId: String,
    index: Int,
    item: NotaItemInput,
    onToggleFullDone: () -> Unit,
    onSetDoneQuantity: (Double) -> Unit
) {
    var showPartialDialog by remember { mutableStateOf(false) }

    val totalQty = item.parsedTotalQty()
    val doneQty = item.resolvedDoneQty()
    val isFull = item.isFullyDone()
    val isPartial = item.isPartiallyDone()
    val progressRatio = (doneQty / totalQty).toFloat().coerceIn(0f, 1f)

    val qtyStr = formatQuantityDisplay(item.quantity, fallback = "")
    val unitStr = item.unit.trim()
    val qtyLabel = when {
        qtyStr.isNotEmpty() && unitStr.isNotEmpty() -> "$qtyStr $unitStr"
        qtyStr.isNotEmpty() -> "${qtyStr}x"
        else -> ""
    }
    val totalLabel = formatQuantityAmount(totalQty)
    val doneLabel = formatQuantityAmount(doneQty)
    val remainingLabel = formatQuantityAmount((totalQty - doneQty).coerceAtLeast(0.0))
    val unitSuffix = if (unitStr.isNotEmpty()) " $unitStr" else ""

    val partialColor = Color(0xFF38BDF8)
    val accentColor = when {
        isFull -> AccentEmerald
        isPartial -> partialColor
        else -> AccentAmber
    }

    if (showPartialDialog) {
        PartialQuantityDialog(
            itemName = item.name,
            unit = unitStr,
            totalQty = totalQty,
            currentDoneQty = doneQty,
            onDismiss = { showPartialDialog = false },
            onSave = { newQty ->
                onSetDoneQuantity(newQty)
                showPartialDialog = false
            }
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onToggleFullDone() }
            .testTag("nota_item_check_${notaId}_$index"),
        shape = RoundedCornerShape(10.dp),
        color = when {
            isFull -> AccentEmerald.copy(alpha = 0.1f)
            isPartial -> partialColor.copy(alpha = 0.09f)
            else -> ProCardSurfaceLight.copy(alpha = 0.6f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isFull -> AccentEmerald.copy(alpha = 0.35f)
                isPartial -> partialColor.copy(alpha = 0.4f)
                else -> ProBorder.copy(alpha = 0.55f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = when {
                        isFull -> Icons.Default.CheckBox
                        isPartial -> Icons.Default.IndeterminateCheckBox
                        else -> Icons.Default.CheckBoxOutlineBlank
                    },
                    contentDescription = when {
                        isFull -> "Sudah dibuat semua"
                        isPartial -> "Sudah dibuat sebagian"
                        else -> "Belum dibuat"
                    },
                    tint = when {
                        isFull -> AccentEmerald
                        isPartial -> partialColor
                        else -> TextGray
                    },
                    modifier = Modifier.size(20.dp)
                )

                Text(
                    text = if (qtyLabel.isNotEmpty()) "$qtyLabel • ${item.name}" else item.name,
                    style = NotaTheme.typography.body.copy(
                        fontSize = 12.5.sp,
                        fontWeight = if (isFull) FontWeight.Normal else FontWeight.SemiBold,
                        textDecoration = if (isFull) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (isFull) TextGray else Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { showPartialDialog = true }
                        .testTag("nota_item_partial_badge_${notaId}_$index"),
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = when {
                            isFull -> "Sudah Dibuat"
                            isPartial -> "$doneLabel/$totalLabel$unitSuffix"
                            else -> "Belum"
                        },
                        style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            if (totalQty > 1.0 || isPartial) {
                LinearProgressIndicator(
                    progress = { progressRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isFull) AccentEmerald else partialColor,
                    trackColor = ProBackground.copy(alpha = 0.9f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            isFull -> "Selesai semua ($totalLabel$unitSuffix)"
                            isPartial -> "Dibuat $doneLabel • Sisa $remainingLabel$unitSuffix"
                            else -> "Baru dibuat 0 / $totalLabel$unitSuffix"
                        },
                        style = NotaTheme.typography.label.copy(fontSize = 10.5.sp),
                        color = when {
                            isFull -> AccentEmerald
                            isPartial -> Color(0xFFBAE6FD)
                            else -> TextMuted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val canDecrease = doneQty > 1e-6
                        val canIncrease = doneQty < totalQty - 1e-6

                        Surface(
                            modifier = Modifier
                                .size(width = 34.dp, height = 30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = canDecrease) {
                                    onSetDoneQuantity((doneQty - 1.0).coerceAtLeast(0.0))
                                }
                                .testTag("nota_item_done_minus_${notaId}_$index"),
                            shape = RoundedCornerShape(8.dp),
                            color = ProBackground.copy(alpha = if (canDecrease) 0.95f else 0.45f),
                            border = BorderStroke(1.dp, if (canDecrease) ProBorder else ProBorder.copy(alpha = 0.4f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Kurangi jumlah dibuat",
                                    tint = if (canDecrease) Color.White else TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .heightIn(min = 30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showPartialDialog = true }
                                .testTag("nota_item_done_count_${notaId}_$index"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (isPartial) partialColor.copy(alpha = 0.16f) else ProBackground.copy(alpha = 0.9f),
                            border = BorderStroke(1.dp, if (isPartial) partialColor.copy(alpha = 0.55f) else ProBorder)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$doneLabel/$totalLabel",
                                    style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = if (isFull) AccentEmerald else if (isPartial) partialColor else Color.White
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(width = 34.dp, height = 30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = canIncrease) {
                                    onSetDoneQuantity((doneQty + 1.0).coerceAtMost(totalQty))
                                }
                                .testTag("nota_item_done_plus_${notaId}_$index"),
                            shape = RoundedCornerShape(8.dp),
                            color = if (canIncrease) AccentBlue.copy(alpha = 0.2f) else ProBackground.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (canIncrease) AccentBlue.copy(alpha = 0.6f) else ProBorder.copy(alpha = 0.4f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Tambah jumlah dibuat",
                                    tint = if (canIncrease) AccentCyan else TextMuted,
                                    modifier = Modifier.size(14.dp)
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
private fun PartialQuantityDialog(
    itemName: String,
    unit: String,
    totalQty: Double,
    currentDoneQty: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    val totalLabel = formatQuantityAmount(totalQty)
    val unitSuffix = if (unit.isNotBlank()) " $unit" else ""
    var qtyText by remember(currentDoneQty) {
        mutableStateOf(if (currentDoneQty > 0.0) formatQuantityAmount(currentDoneQty) else "")
    }
    val parsedInput = parseQuantityAmount(qtyText)?.coerceIn(0.0, totalQty)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Jumlah Sudah Dibuat",
                    style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "$itemName • Target: $totalLabel$unitSuffix",
                    style = NotaTheme.typography.label.copy(fontSize = 12.sp),
                    color = AccentCyan,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NotaTextField(
                    value = qtyText,
                    onValueChange = { raw ->
                        qtyText = sanitizeDecimalInput(raw, maxDecimals = 3)
                    },
                    placeholder = "Masukkan jumlah (0 - $totalLabel)",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.testTag("partial_qty_dialog_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickValues = buildList {
                        add("Reset (0)" to 0.0)
                        if (totalQty > 0.25) {
                            val half = kotlin.math.round((totalQty / 2.0) * 100.0) / 100.0
                            if (half > 0.0 && half < totalQty) {
                                add("Setengah (${formatQuantityAmount(half)})" to half)
                            }
                        }
                        if (totalQty > 0.5 && kotlin.math.abs(totalQty / 2.0 - 0.5) > 1e-4) {
                            add("0,5" to 0.5)
                        }
                        if (totalQty >= 4.0) {
                            add("4" to 4.0)
                        }
                        if (totalQty >= 5.0 && kotlin.math.abs(totalQty / 2.0 - 5.0) > 1e-4) {
                            add("5" to 5.0)
                        }
                        add("Semua ($totalLabel)" to totalQty)
                    }

                    quickValues.forEach { (label, presetVal) ->
                        val isCurrent = kotlin.math.abs((parsedInput ?: 0.0) - presetVal) < 1e-4
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    qtyText = if (presetVal <= 0.0) "0" else formatQuantityAmount(presetVal)
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCurrent) AccentBlue.copy(alpha = 0.25f) else ProBackground,
                            border = BorderStroke(1.dp, if (isCurrent) AccentBlue else ProBorder)
                        ) {
                            Text(
                                text = label,
                                style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                                color = if (isCurrent) Color.White else TextGray,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (totalQty > 0.25) {
                        listOf("+0,25" to 0.25, "+0,5" to 0.5).forEach { (label, delta) ->
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val base = parseQuantityAmount(qtyText) ?: 0.0
                                        val updated = (base + delta).coerceAtMost(totalQty)
                                        qtyText = formatQuantityAmount(updated)
                                    },
                                shape = RoundedCornerShape(8.dp),
                                color = AccentBlue.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = label,
                                    style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFF7DE3FF),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val finalVal = (parseQuantityAmount(qtyText) ?: 0.0)
                        .coerceIn(0.0, totalQty)
                    onSave(finalVal)
                },
                modifier = Modifier.testTag("partial_qty_dialog_save")
            ) {
                Text("Simpan", color = AccentEmerald, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("partial_qty_dialog_cancel")
            ) {
                Text("Batal", color = Color(0xFF7DE3FF), fontWeight = FontWeight.Bold)
            }
        },
        containerColor = ProCardSurface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 8.dp
    )
}
