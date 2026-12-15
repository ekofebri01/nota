package com.ekofebri.nota.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.models.NotaCategoryRule
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyan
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

    var editingRule by remember { mutableStateOf<NotaCategoryRule?>(null) }
    var isAddingNew by remember { mutableStateOf(false) }
    var ruleToDelete by remember { mutableStateOf<NotaCategoryRule?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showReapplyAllConfirm by remember { mutableStateOf(false) }

    BackHandler(enabled = !embeddedInNotebook && visible && editingRule == null && !isAddingNew && ruleToDelete == null && !showResetConfirm && !showReapplyAllConfirm) {
        onDismiss()
    }

    val nonFallbackCount = remember(rules) { rules.count { !it.isDefaultFallback } }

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
                                text = "Kategori Nota & Aturan",
                                style = NotaTheme.typography.heading.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Prioritas teratas menang saat barang campuran",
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
                            contentDescription = "Tutup Aturan Kategori",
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
                // Action buttons row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isAddingNew = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("add_category_rule_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Tambah Kategori",
                                style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ProBorder),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = ProCardSurfaceLight),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_category_rules_button")
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset bawaan", tint = TextGray, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "Reset",
                                style = NotaTheme.typography.body.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp),
                                color = TextGray
                            )
                        }
                    }
                }

                // Backfill / Sync to Old Notas Card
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
                                    text = "Terapkan ke Nota Lama (${notas.size} nota)",
                                    style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp),
                                    color = Color.White
                                )
                            }
                            Text(
                                text = "Klasifikasikan otomatis nota terdahulu sesuai daftar aturan di bawah ini.",
                                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                color = TextGray
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.applyCategoryRulesToExistingNotas(onlyEmpty = true) { updated ->
                                            Toast.makeText(
                                                context,
                                                if (updated > 0) "$updated nota kosong berhasil dikategorikan" else "Semua nota sudah memiliki kategori",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(containerColor = AccentEmerald.copy(alpha = 0.1f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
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
                                        .height(44.dp)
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

                item {
                    Text(
                        text = "DAFTAR ATURAN KATEGORI (${rules.size})",
                        style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp),
                        color = TextMuted,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                itemsIndexed(rules, key = { _, rule -> rule.id }) { index, rule ->
                    val accent = NotaCategoryEngine.getCategoryAccentColor(rule.categoryName)
                    val nonFallbackIdx = if (rule.isDefaultFallback) -1 else index
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("category_rule_card_${rule.id}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                        border = BorderStroke(1.dp, CardBorderGradient)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = accent.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = if (rule.isDefaultFallback) "Default" else "#${index + 1}",
                                            style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(accent, CircleShape)
                                    )
                                    Text(
                                        text = rule.categoryName,
                                        style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    if (!rule.isDefaultFallback && nonFallbackCount > 1) {
                                        IconButton(
                                            onClick = { viewModel.moveCategoryRulePriority(rule.id, moveUp = true) },
                                            enabled = nonFallbackIdx > 0,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowUpward,
                                                contentDescription = "Naikkan prioritas",
                                                tint = if (nonFallbackIdx > 0) AccentCyan else TextMuted.copy(alpha = 0.4f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.moveCategoryRulePriority(rule.id, moveUp = false) },
                                            enabled = nonFallbackIdx < nonFallbackCount - 1,
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ArrowDownward,
                                                contentDescription = "Turunkan prioritas",
                                                tint = if (nonFallbackIdx < nonFallbackCount - 1) AccentCyan else TextMuted.copy(alpha = 0.4f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { editingRule = rule },
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("edit_rule_${rule.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit aturan ${rule.categoryName}",
                                            tint = Color(0xFF7DE3FF),
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    if (!rule.isDefaultFallback) {
                                        IconButton(
                                            onClick = { ruleToDelete = rule },
                                            modifier = Modifier
                                                .size(38.dp)
                                                .testTag("delete_rule_${rule.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Hapus aturan ${rule.categoryName}",
                                                tint = AccentRose,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (rule.keywords.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rule.keywords.forEach { kw ->
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = ProCardSurfaceLight,
                                            border = BorderStroke(1.dp, ProBorder)
                                        ) {
                                            Text(
                                                text = kw,
                                                style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                                color = TextGray,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = if (rule.isDefaultFallback) "Menampung semua barang yang tidak cocok dengan kategori khusus" else "Belum ada kata kunci pemicu",
                                    style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                    color = TextMuted
                                )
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

    if (isAddingNew || editingRule != null) {
        val target = editingRule
        val defaultPriority = remember(rules) {
            (rules.filter { !it.isDefaultFallback }.maxOfOrNull { it.priority } ?: 90) + 10
        }
        CategoryRuleEditDialog(
            initialRule = target,
            defaultPriority = defaultPriority,
            onDismiss = {
                isAddingNew = false
                editingRule = null
            },
            onSave = { categoryName, keywords ->
                val ruleToSave = if (target != null) {
                    target.copy(
                        categoryName = categoryName,
                        keywords = keywords
                    )
                } else {
                    NotaCategoryRule(
                        id = "rule_${System.currentTimeMillis()}",
                        categoryName = categoryName,
                        keywords = keywords,
                        priority = defaultPriority,
                        isDefaultFallback = false
                    )
                }
                viewModel.saveCategoryRule(ruleToSave)
                Toast.makeText(
                    context,
                    if (target != null) "Aturan '$categoryName' diperbarui" else "Kategori '$categoryName' ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()
                isAddingNew = false
                editingRule = null
            }
        )
    }

    if (ruleToDelete != null) {
        val target = ruleToDelete!!
        AlertDialog(
            onDismissRequest = { ruleToDelete = null },
            title = {
                Text(
                    "Hapus Aturan '${target.categoryName}'?",
                    style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Text(
                    "Aturan deteksi otomatis untuk '${target.categoryName}' akan dihapus. Nota lama yang sudah tersimpan tidak ikut terhapus.",
                    style = NotaTheme.typography.body.copy(fontSize = 13.5.sp),
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCategoryRule(target.id)
                    ruleToDelete = null
                    Toast.makeText(context, "Aturan '${target.categoryName}' dihapus", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Hapus", color = AccentRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { ruleToDelete = null }) {
                    Text("Batal", color = Color(0xFF7DE3FF), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ProCardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    "Reset Aturan Bawaan?",
                    style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Text(
                    "Daftar aturan akan dikembalikan ke pengaturan awal (Tingwe & Umum). Aturan tambahan akan dihapus.",
                    style = NotaTheme.typography.body.copy(fontSize = 13.5.sp),
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetDefaultCategoryRules()
                    showResetConfirm = false
                    Toast.makeText(context, "Aturan kategori dikembalikan ke bawaan", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Reset", color = AccentAmber, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Batal", color = Color(0xFF7DE3FF), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ProCardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showReapplyAllConfirm) {
        AlertDialog(
            onDismissRequest = { showReapplyAllConfirm = false },
            title = {
                Text(
                    "Terapkan ke Semua Nota Lama?",
                    style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Text(
                    "Seluruh nota (${notas.size} nota) akan diklasifikasikan ulang sesuai aturan kata kunci & Master Produk saat ini, termasuk nota yang kategorinya pernah diubah manual.",
                    style = NotaTheme.typography.body.copy(fontSize = 13.5.sp),
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showReapplyAllConfirm = false
                    viewModel.applyCategoryRulesToExistingNotas(onlyEmpty = false) { updated ->
                        Toast.makeText(
                            context,
                            if (updated > 0) "$updated nota berhasil diperbarui kategorinya" else "Semua nota sudah sesuai dengan aturan",
                            Toast.LENGTH_SHORT
                        ).show()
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
private fun CategoryRuleEditDialog(
    initialRule: NotaCategoryRule?,
    defaultPriority: Int,
    onDismiss: () -> Unit,
    onSave: (String, List<String>) -> Unit
) {
    var categoryName by remember(initialRule) { mutableStateOf(initialRule?.categoryName ?: "") }
    var keywordsText by remember(initialRule) {
        mutableStateOf(initialRule?.keywords?.joinToString(", ") ?: "")
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialRule != null) "Edit Aturan Kategori" else "Tambah Kategori Nota",
                style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Nama Kategori",
                    style = NotaTheme.typography.label.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                    color = TextGray
                )
                NotaTextField(
                    value = categoryName,
                    onValueChange = {
                        categoryName = it
                        errorMessage = null
                    },
                    placeholder = "Contoh: Tingwe, Grosir, Aksesoris",
                    leadingIcon = Icons.Default.Category,
                    modifier = Modifier.testTag("rule_dialog_name_input")
                )

                Text(
                    text = "Kata Kunci Barang (pisahkan dengan koma)",
                    style = NotaTheme.typography.label.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                    color = TextGray
                )
                NotaTextField(
                    value = keywordsText,
                    onValueChange = { keywordsText = it },
                    placeholder = "Misal: tingwe surya, tingwe jarum, tingwe",
                    modifier = Modifier.testTag("rule_dialog_keywords_input")
                )

                Text(
                    text = if (initialRule?.isDefaultFallback == true) {
                        "Kategori ini menjadi kategori bawaan jika tidak ada kata kunci khusus lain yang cocok."
                    } else {
                        "Saat membuat nota dengan salah satu kata kunci di atas, kategori otomatis dipilih (prioritas di atas Umum)."
                    },
                    style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                    color = TextMuted
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = NotaTheme.typography.label.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = AccentRose
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanName = categoryName.trim()
                    if (cleanName.isBlank()) {
                        errorMessage = "Nama kategori tidak boleh kosong"
                        return@TextButton
                    }
                    val parsedKeywords = keywordsText
                        .split(",", "\n")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinctBy { it.lowercase() }
                    onSave(cleanName, parsedKeywords)
                },
                modifier = Modifier.testTag("rule_dialog_save_button")
            ) {
                Text("Simpan", color = AccentEmerald, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color(0xFF7DE3FF), fontWeight = FontWeight.Bold)
            }
        },
        containerColor = ProCardSurface,
        shape = RoundedCornerShape(18.dp)
    )
}
