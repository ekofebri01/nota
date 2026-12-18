package com.ekofebri.nota.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.ui.theme.AccentCyan
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.CardBorderGradient
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.ekofebri.nota.utils.NotaCategoryEngine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryRulesSheet(
    visible: Boolean,
    viewModel: NotaViewModel,
    onDismiss: () -> Unit,
    embeddedInNotebook: Boolean = false
) {
    val context = LocalContext.current
    val rules by viewModel.categoryRules.collectAsState()
    val notas by viewModel.notas.collectAsState()
    val products by viewModel.products.collectAsState()

    var showReapplyAllConfirm by remember { mutableStateOf(false) }

    BackHandler(enabled = !embeddedInNotebook && visible && !showReapplyAllConfirm) {
        onDismiss()
    }

    val allDetectedCategories = remember(rules, notas, products) {
        NotaCategoryEngine.collectAvailableCategories(rules, notas, products)
    }
    val categoryNotaCounts = remember(notas) {
        val counts = linkedMapOf<String, Int>()
        notas.forEach { nota ->
            val breakdown = NotaCategoryEngine.breakdownNotaRevenueByCategory(
                nota = nota,
                sortedRules = emptyList()
            )
            breakdown.orderedCategories.forEach { cat ->
                val key = cat.lowercase()
                counts[key] = (counts[key] ?: 0) + 1
            }
        }
        counts
    }

    val sheetContent: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!embeddedInNotebook) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ProCardSurface.copy(alpha = 0.78f))
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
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
                            color = AccentCyan.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f)),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Kategori Nota Otomatis",
                                style = NotaTheme.typography.heading.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Murni otomatis dari kata pertama nama barang",
                                style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                color = TextMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("category_rules_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup Kategori Otomatis",
                            tint = TextGray
                        )
                    }
                }

                HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(if (embeddedInNotebook) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cara Kerja Kategori Otomatis Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                        border = BorderStroke(1.dp, CardBorderGradient)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "CARA KERJA KATEGORI OTOMATIS",
                                style = NotaTheme.typography.label.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp
                                ),
                                color = TextMuted
                            )
                            Text(
                                text = "Setiap item barang otomatis masuk ke kategori sesuai kata paling depan namanya. Kata di tengah atau belakang nama produk tidak mengubah kategori, dan dalam 1 nota bisa memiliki beberapa kategori sekaligus.",
                                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                                color = TextGray
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FrontWordExampleRow(
                                    productName = "Tingwe Samsu Filter 10k",
                                    resolvedCategory = "Tingwe"
                                )
                                FrontWordExampleRow(
                                    productName = "Filter Reguler",
                                    resolvedCategory = "Filter"
                                )
                            }
                        }
                    }
                }

                // Sync Old Notas & Master Produk Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Sinkronkan Nota & Master Produk (${notas.size} nota)",
                                    style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "Perbarui seluruh kategori nota lama dan katalog Master Produk agar sesuai kata pertama nama barang.",
                                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                color = TextGray
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.applyCategoryRulesAndSyncProducts(onlyEmpty = true) { updatedNotas, updatedProducts ->
                                            val msg = when {
                                                updatedNotas > 0 && updatedProducts > 0 -> "$updatedNotas nota & $updatedProducts produk diperbarui"
                                                updatedNotas > 0 -> "$updatedNotas nota kosong dikategorikan"
                                                updatedProducts > 0 -> "$updatedProducts produk Master Produk disinkronkan"
                                                else -> "Semua nota & produk sudah sesuai"
                                            }
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = AccentEmerald.copy(alpha = 0.1f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("apply_categories_empty_notas_button")
                                ) {
                                    Text(
                                        text = "Isi yang Kosong",
                                        style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
                                        color = AccentEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showReapplyAllConfirm = true },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = AccentCyan.copy(alpha = 0.1f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("reapply_categories_all_notas_button")
                                ) {
                                    Text(
                                        text = "Terapkan ke Semua",
                                        style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
                                        color = AccentCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Auto-detected Categories Section (pure first word across items & products)
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                        border = BorderStroke(1.dp, CardBorderGradient)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "SEMUA KATEGORI NOTA (${allDetectedCategories.size})",
                                style = NotaTheme.typography.label.copy(
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp
                                ),
                                color = TextMuted
                            )
                            Text(
                                text = "Daftar kategori yang terbentuk otomatis dari kata paling depan barang di riwayat nota dan Master Produk.",
                                style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                color = TextGray
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                allDetectedCategories.forEach { catName ->
                                    val accent = NotaCategoryEngine.getCategoryAccentColor(catName)
                                    val notaCount = categoryNotaCounts[catName.lowercase()] ?: 0
                                    Surface(
                                        modifier = Modifier.testTag("detected_category_chip_${catName.lowercase().replace(" ", "_")}"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = accent.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .background(accent, CircleShape)
                                            )
                                            Text(
                                                text = if (notaCount > 0) "$catName ($notaCount)" else catName,
                                                style = NotaTheme.typography.label.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (embeddedInNotebook) {
        if (visible) {
            sheetContent()
        }
    } else {
        FloatingWindowOverlay(
            visible = visible,
            onDismiss = onDismiss,
            maxWidth = 560.dp,
            heightFraction = 0.88f,
            fillMaxHeight = true,
            windowTestTag = "category_rules_floating_window"
        ) {
            sheetContent()
        }
    }

    if (showReapplyAllConfirm) {
        AlertDialog(
            onDismissRequest = { showReapplyAllConfirm = false },
            title = {
                Text(
                    "Sinkronkan Semua Nota & Produk?",
                    style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Text(
                    "Seluruh nota (${notas.size} nota) dan katalog Master Produk akan diperbarui ulang menggunakan kata pertama dari masing-masing nama barang.",
                    style = NotaTheme.typography.body.copy(fontSize = 13.5.sp),
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showReapplyAllConfirm = false
                    viewModel.applyCategoryRulesAndSyncProducts(onlyEmpty = false) { updatedNotas, updatedProducts ->
                        val msg = when {
                            updatedNotas > 0 && updatedProducts > 0 -> "$updatedNotas nota & $updatedProducts produk diperbarui"
                            updatedNotas > 0 -> "$updatedNotas nota diperbarui kategorinya"
                            updatedProducts > 0 -> "$updatedProducts produk Master Produk disinkronkan"
                            else -> "Semua nota & Master Produk sudah sesuai"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text("Terapkan Semua", color = AccentEmerald, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showReapplyAllConfirm = false }) {
                    Text("Batal", color = Color(0xFF7DE3FF), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ProCardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun FrontWordExampleRow(
    productName: String,
    resolvedCategory: String
) {
    val accent = NotaCategoryEngine.getCategoryAccentColor(resolvedCategory)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = ProCardSurfaceLight,
        border = BorderStroke(1.dp, ProBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = productName,
                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
            ) {
                Text(
                    text = resolvedCategory,
                    style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}
