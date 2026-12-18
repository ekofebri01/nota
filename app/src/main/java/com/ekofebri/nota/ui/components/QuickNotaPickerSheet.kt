package com.ekofebri.nota.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.models.BusinessProfile
import com.ekofebri.nota.models.Nota
import com.ekofebri.nota.ui.screens.ExecutiveDarkReceiptView
import com.ekofebri.nota.ui.screens.ThermalReceiptView
import com.ekofebri.nota.ui.screens.parseNotaToCalendar
import com.ekofebri.nota.models.formatQuantityDisplay
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.ekofebri.nota.utils.ImageUtils
import com.ekofebri.nota.utils.ReceiptBitmapGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class QuickPickerGroupBy(
    val label: String,
    val icon: ImageVector
) {
    DATE("Tanggal", Icons.Default.CalendarToday),
    CUSTOMER("Pelanggan", Icons.Default.Person),
    PRODUCT("Produk", Icons.Default.Inventory2)
}

private data class QuickPickerGroupEntry(
    val uniqueItemKey: String,
    val nota: Nota,
    val matchedItemHighlight: String? = null
)

private data class QuickPickerGroup(
    val key: String,
    val title: String,
    val icon: ImageVector,
    val sortTimestamp: Long = 0L,
    val entries: List<QuickPickerGroupEntry>
)

@Composable
fun QuickNotaPickerSheet(
    visible: Boolean,
    notas: List<Nota>,
    businessProfile: BusinessProfile,
    scrimAlpha: Float = 0.68f,
    onDismiss: () -> Unit,
    onSelectNota: (Nota) -> Unit = {},
    onCreateNewNota: () -> Unit,
    onUpdateNotaStatus: ((String, String) -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember(visible) { mutableStateOf("") }
    var selectedGroupBy by remember(visible) { mutableStateOf(QuickPickerGroupBy.DATE) }
    var sharingNotaId by remember { mutableStateOf<String?>(null) }
    var previewNotaId by remember(visible) { mutableStateOf<String?>(null) }
    var cachedPreviewNota by remember(visible) { mutableStateOf<Nota?>(null) }
    var isThermalPreview by remember { mutableStateOf(true) }
    var showPreviewStatusDialog by remember { mutableStateOf(false) }

    val activePreviewNota = remember(previewNotaId, notas, cachedPreviewNota) {
        previewNotaId?.let { id -> notas.find { it.id == id } ?: cachedPreviewNota }
    }

    BackHandler(enabled = visible && activePreviewNota != null) {
        showPreviewStatusDialog = false
        previewNotaId = null
    }

    BackHandler(enabled = visible && activePreviewNota == null) {
        onDismiss()
    }

    FloatingWindowOverlay(
        visible = visible,
        onDismiss = onDismiss,
        maxWidth = 580.dp,
        heightFraction = 0.88f,
        fillMaxHeight = true,
        scrimAlpha = scrimAlpha,
        windowTestTag = "quick_nota_picker_window"
    ) {
        val filteredNotas = remember(notas, searchQuery) {
            val q = searchQuery.trim().lowercase()
            val defaultRules = com.ekofebri.nota.utils.NotaCategoryEngine.defaultRules()
            val base = if (q.isEmpty()) {
                notas
            } else {
                notas.filter { nota ->
                    val itemCats = com.ekofebri.nota.utils.NotaCategoryEngine.breakdownNotaRevenueByCategory(
                        nota = nota,
                        sortedRules = defaultRules
                    ).orderedCategories
                    nota.customerName.lowercase().contains(q) ||
                        nota.referenceCode.lowercase().contains(q) ||
                        nota.date.lowercase().contains(q) ||
                        nota.total.lowercase().contains(q) ||
                        nota.notes.lowercase().contains(q) ||
                        nota.resolvedCategory().lowercase().contains(q) ||
                        itemCats.any { it.lowercase().contains(q) } ||
                        nota.items.any { it.name.lowercase().contains(q) }
                }
            }
            base.sortedByDescending { notaSortKey(it) }
        }

        val groupedNotas = remember(filteredNotas, selectedGroupBy, searchQuery) {
            buildQuickPickerGroups(
                notas = filteredNotas,
                groupBy = selectedGroupBy,
                searchQuery = searchQuery
            )
        }

        AnimatedContent(
            targetState = activePreviewNota,
            transitionSpec = {
                if (targetState != null) {
                    (slideInHorizontally(animationSpec = tween(220)) { it / 5 } + fadeIn(tween(200)))
                        .togetherWith(slideOutHorizontally(animationSpec = tween(180)) { -it / 6 } + fadeOut(tween(150)))
                } else {
                    (slideInHorizontally(animationSpec = tween(220)) { -it / 5 } + fadeIn(tween(200)))
                        .togetherWith(slideOutHorizontally(animationSpec = tween(180)) { it / 6 } + fadeOut(tween(150)))
                }
            },
            label = "quick_picker_panel_transition"
        ) { previewNota ->
            if (previewNota != null) {
                QuickNotaReceiptPreviewPanel(
                    nota = previewNota,
                    businessProfile = businessProfile,
                    isThermalPreview = isThermalPreview,
                    isSharing = sharingNotaId == previewNota.id,
                    canChangeStatus = onUpdateNotaStatus != null,
                    onToggleThermal = { isThermalPreview = it },
                    onBack = {
                        showPreviewStatusDialog = false
                        previewNotaId = null
                    },
                    onDismiss = onDismiss,
                    onStatusClick = {
                        if (onUpdateNotaStatus != null) {
                            showPreviewStatusDialog = true
                        }
                    },
                    onCopyText = {
                        val formattedText = buildWhatsAppReceiptText(previewNota, businessProfile)
                        clipboardManager.setText(AnnotatedString(formattedText))
                        Toast.makeText(
                            context,
                            "Teks nota #${previewNota.referenceCode} disalin! Siap ditempel di WhatsApp.",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onShareImage = {
                        if (sharingNotaId == null) {
                            sharingNotaId = previewNota.id
                            scope.launch {
                                val bitmap = withContext(Dispatchers.Default) {
                                    ReceiptBitmapGenerator.generateReceiptBitmap(
                                        context = context,
                                        nota = previewNota,
                                        businessProfile = businessProfile,
                                        isThermal = isThermalPreview
                                    )
                                }
                                sharingNotaId = null
                                ImageUtils.shareBitmap(context, bitmap, previewNota.referenceCode)
                            }
                        }
                    }
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // FIXED HEADER + SEARCH + GROUPING BAR
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ProCardSurface.copy(alpha = 0.72f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AccentBlue.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f)),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                            contentDescription = null,
                                            tint = Color(0xFF7DE3FF),
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Ambil Nota Tersimpan",
                                        style = NotaTheme.typography.heading.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Kelompokkan nota & ketuk kartu untuk pratinjau struk",
                                        style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                        color = TextGray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onCreateNewNota,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("quick_picker_header_create_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Buat Nota Baru",
                                        tint = Color(0xFF7DE3FF)
                                    )
                                }
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("quick_picker_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup",
                                        tint = Color.White
                                    )
                                }
                            }
                        }

                        // Fixed Search Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                        ) {
                            NotaTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = "Cari pelanggan, kode nota, atau barang...",
                                leadingIcon = Icons.Default.Search,
                                modifier = Modifier.testTag("quick_picker_search_input")
                            )
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(48.dp)
                                        .testTag("quick_picker_clear_search")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus Pencarian",
                                        tint = TextGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Fixed Grouping Filter Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickPickerGroupBy.entries.forEach { groupOption ->
                                val isSelected = selectedGroupBy == groupOption
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedGroupBy = groupOption }
                                        .testTag("quick_picker_group_${groupOption.name.lowercase()}"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) AccentBlue else ProCardSurfaceLight,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) Color(0xFF7DE3FF).copy(alpha = 0.65f) else ProBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = groupOption.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else TextGray,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = groupOption.label,
                                            style = NotaTheme.typography.label.copy(
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isSelected) Color.White else TextGray,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))
                    }

                    if (groupedNotas.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ProCardSurfaceLight,
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                            contentDescription = null,
                                            tint = TextGray,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (notas.isEmpty()) "Belum ada nota tersimpan" else "Nota tidak ditemukan",
                                    style = NotaTheme.typography.heading.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = if (notas.isEmpty()) {
                                        "Buat nota pertama Anda untuk langsung dibagikan ke pelanggan."
                                    } else {
                                        "Coba kata kunci lain atau buat nota transaksi baru."
                                    },
                                    style = NotaTheme.typography.body.copy(fontSize = 12.5.sp),
                                    color = TextGray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onCreateNewNota,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("quick_picker_create_new_button")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Buat Nota Baru", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            groupedNotas.forEach { group ->
                                item(key = "header_${selectedGroupBy.name}_${group.key}") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp, bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = AccentBlue.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = group.icon,
                                                        contentDescription = null,
                                                        tint = Color(0xFF7DE3FF),
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = group.title,
                                                style = NotaTheme.typography.body.copy(
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = ProCardSurfaceLight,
                                            border = BorderStroke(1.dp, ProBorder)
                                        ) {
                                            Text(
                                                text = "${group.entries.size} nota",
                                                style = NotaTheme.typography.label.copy(
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = Color(0xFF7DE3FF),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                items(
                                    items = group.entries,
                                    key = { it.uniqueItemKey }
                                ) { entry ->
                                    val nota = entry.nota
                                    val isLunas = nota.status.equals("Lunas", ignoreCase = true)
                                    val statusColor = if (isLunas) AccentEmerald else AccentAmber
                                    val isSharing = sharingNotaId == nota.id

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                cachedPreviewNota = nota
                                                previewNotaId = nota.id
                                                onSelectNota(nota)
                                            }
                                            .testTag("quick_picker_detail_${entry.uniqueItemKey}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = ProCardSurface,
                                        border = BorderStroke(1.dp, ProBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = nota.customerName.ifBlank { "Pelanggan Umum" },
                                                        style = NotaTheme.typography.body.copy(
                                                            fontSize = 14.5.sp,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = statusColor.copy(alpha = 0.18f),
                                                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
                                                    ) {
                                                        Text(
                                                            text = nota.status,
                                                            style = NotaTheme.typography.label.copy(
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold
                                                            ),
                                                            color = statusColor,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = nota.total,
                                                    style = NotaTheme.typography.body.copy(
                                                        fontSize = 14.5.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    color = AccentEmerald
                                                )
                                            }

                                            val itemCountLabel = if (nota.items.isNotEmpty()) {
                                                "${nota.items.size} item"
                                            } else {
                                                "Tanpa detail item"
                                            }
                                            Text(
                                                text = "#${nota.referenceCode} • ${nota.date} • $itemCountLabel • ${nota.paymentMethod}",
                                                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                                color = TextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            if (entry.matchedItemHighlight != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = AccentBlue.copy(alpha = 0.12f),
                                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.3f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Inventory2,
                                                            contentDescription = null,
                                                            tint = Color(0xFF7DE3FF),
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Text(
                                                            text = "${group.title}: ${entry.matchedItemHighlight}",
                                                            style = NotaTheme.typography.label.copy(
                                                                fontSize = 11.5.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            ),
                                                            color = Color(0xFFBFDBFE),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }

                                            if (nota.notes.isNotBlank()) {
                                                Surface(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("quick_picker_notes_${entry.uniqueItemKey}"),
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = AccentAmber.copy(alpha = 0.08f),
                                                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.25f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.Top,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        if (sharingNotaId != null) return@Button
                                                        sharingNotaId = nota.id
                                                        scope.launch {
                                                            val bitmap = withContext(Dispatchers.Default) {
                                                                ReceiptBitmapGenerator.generateReceiptBitmap(
                                                                    context = context,
                                                                    nota = nota,
                                                                    businessProfile = businessProfile,
                                                                    isThermal = true
                                                                )
                                                            }
                                                            sharingNotaId = null
                                                            ImageUtils.shareBitmap(context, bitmap, nota.referenceCode)
                                                        }
                                                    },
                                                    enabled = !isSharing,
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = AccentBlue,
                                                        contentColor = Color.White
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("quick_picker_share_${entry.uniqueItemKey}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Share,
                                                        contentDescription = "Kirim Struk",
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isSharing) "Membuat..." else "Kirim Struk",
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        val formattedText = buildWhatsAppReceiptText(nota, businessProfile)
                                                        clipboardManager.setText(AnnotatedString(formattedText))
                                                        Toast.makeText(
                                                            context,
                                                            "Teks nota #${nota.referenceCode} disalin! Siap ditempel di WhatsApp.",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, ProBorder),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("quick_picker_copy_${entry.uniqueItemKey}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.ContentCopy,
                                                        contentDescription = "Salin Teks Nota",
                                                        tint = Color(0xFF7DE3FF),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Salin Teks",
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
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
        }
    }

    if (showPreviewStatusDialog && activePreviewNota != null && onUpdateNotaStatus != null) {
        val previewIsLunas = activePreviewNota.status.equals("Lunas", ignoreCase = true)
        AlertDialog(
            onDismissRequest = { showPreviewStatusDialog = false },
            title = {
                Text(
                    "Ubah Status Nota #${activePreviewNota.referenceCode}",
                    style = NotaTheme.typography.heading.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateNotaStatus(activePreviewNota.id, "Lunas")
                                cachedPreviewNota = activePreviewNota.copy(status = "Lunas")
                                showPreviewStatusDialog = false
                                Toast.makeText(context, "Nota #${activePreviewNota.referenceCode} diubah ke LUNAS", Toast.LENGTH_SHORT).show()
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (previewIsLunas) AccentEmerald.copy(alpha = 0.2f) else ProBackground,
                        border = BorderStroke(1.5.dp, if (previewIsLunas) AccentEmerald else ProBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AccentEmerald, modifier = Modifier.size(22.dp))
                            Column {
                                Text("LUNAS", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Text("Pembayaran sudah diterima", style = NotaTheme.typography.label.copy(fontSize = 11.sp), color = TextGray)
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateNotaStatus(activePreviewNota.id, "Tagihan")
                                cachedPreviewNota = activePreviewNota.copy(status = "Tagihan")
                                showPreviewStatusDialog = false
                                Toast.makeText(context, "Nota #${activePreviewNota.referenceCode} diubah ke TAGIHAN", Toast.LENGTH_SHORT).show()
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (!previewIsLunas) Color(0xFFFF4D6D).copy(alpha = 0.16f) else ProBackground,
                        border = BorderStroke(1.5.dp, if (!previewIsLunas) Color(0xFFFF4D6D) else ProBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFFFF4D6D), modifier = Modifier.size(22.dp))
                            Column {
                                Text("TAGIHAN", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                Text("Menunggu pembayaran", style = NotaTheme.typography.label.copy(fontSize = 11.sp), color = TextGray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPreviewStatusDialog = false }) {
                    Text("Tutup", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold), color = Color(0xFF7DE3FF))
                }
            },
            containerColor = ProCardSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun QuickNotaReceiptPreviewPanel(
    nota: Nota,
    businessProfile: BusinessProfile,
    isThermalPreview: Boolean,
    isSharing: Boolean,
    canChangeStatus: Boolean,
    onToggleThermal: (Boolean) -> Unit,
    onBack: () -> Unit,
    onDismiss: () -> Unit,
    onStatusClick: () -> Unit,
    onCopyText: () -> Unit,
    onShareImage: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Fixed Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ProCardSurface.copy(alpha = 0.8f))
                .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("quick_picker_preview_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke Daftar Nota",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pratinjau Struk",
                        style = NotaTheme.typography.heading.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "#${nota.referenceCode} • ${nota.customerName.ifBlank { "Pelanggan Umum" }}",
                        style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                        color = Color(0xFF7DE3FF),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("quick_picker_preview_close")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup Panel",
                    tint = Color.White
                )
            }
        }

        // Fixed Receipt Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ProCardSurface.copy(alpha = 0.55f))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                true to "Struk Thermal",
                false to "Digital Modern"
            ).forEach { (thermalOption, label) ->
                val active = isThermalPreview == thermalOption
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleThermal(thermalOption) }
                        .testTag(if (thermalOption) "quick_picker_mode_thermal" else "quick_picker_mode_digital"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) AccentBlue else ProCardSurfaceLight,
                    border = BorderStroke(1.dp, if (active) Color(0xFF7DE3FF).copy(alpha = 0.6f) else ProBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = NotaTheme.typography.label.copy(
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (active) Color.White else TextGray
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))

        // Scrollable Receipt Content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isThermalPreview) {
                ThermalReceiptView(
                    nota = nota,
                    businessProfile = businessProfile,
                    onStatusClick = if (canChangeStatus) onStatusClick else ({})
                )
            } else {
                ExecutiveDarkReceiptView(
                    nota = nota,
                    businessProfile = businessProfile,
                    onStatusClick = if (canChangeStatus) onStatusClick else ({})
                )
            }
        }

        // Fixed Bottom Action Bar inside Panel
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ProCardSurface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, ProBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyText,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("quick_picker_preview_copy")
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = Color(0xFF7DE3FF),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin Teks", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }

                Button(
                    onClick = onShareImage,
                    enabled = !isSharing,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("quick_picker_preview_share")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSharing) "Membuat..." else "Bagikan Gambar",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun notaSortKey(nota: Nota): Long {
    val calTime = parseNotaToCalendar(nota.date, nota.id)?.timeInMillis ?: 0L
    val idTimestamp = nota.id.removePrefix("NOTA_").toLongOrNull() ?: 0L
    return if (calTime > 0L) calTime else idTimestamp
}

private fun buildQuickPickerGroups(
    notas: List<Nota>,
    groupBy: QuickPickerGroupBy,
    searchQuery: String
): List<QuickPickerGroup> {
    if (notas.isEmpty()) return emptyList()
    val idLocale = Locale("id", "ID")
    val dateFormatter = SimpleDateFormat("dd MMM yyyy", idLocale)
    val fullDateFormatter = SimpleDateFormat("EEE, dd MMM yyyy", idLocale)

    return when (groupBy) {
        QuickPickerGroupBy.DATE -> {
            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val yesterdayCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -1)
            }

            data class DateBucket(
                val key: String,
                val title: String,
                val sortTimestamp: Long,
                val entries: MutableList<QuickPickerGroupEntry>
            )

            val buckets = linkedMapOf<String, DateBucket>()
            notas.forEach { nota ->
                val cal = parseNotaToCalendar(nota.date, nota.id)
                val normalizedCal = cal?.apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val dayMillis = normalizedCal?.timeInMillis ?: Long.MIN_VALUE
                val (key, title) = if (normalizedCal != null) {
                    val formattedShort = dateFormatter.format(normalizedCal.time)
                    val label = when {
                        normalizedCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                            normalizedCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR) ->
                            "Hari Ini ($formattedShort)"
                        normalizedCal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
                            normalizedCal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR) ->
                            "Kemarin ($formattedShort)"
                        else -> fullDateFormatter.format(normalizedCal.time)
                    }
                    dayMillis.toString() to label
                } else {
                    val raw = nota.date.trim().ifBlank { "Tanpa Tanggal" }
                    "raw_${raw.lowercase()}" to raw
                }

                val bucket = buckets.getOrPut(key) {
                    DateBucket(key = key, title = title, sortTimestamp = dayMillis, entries = mutableListOf())
                }
                bucket.entries.add(
                    QuickPickerGroupEntry(
                        uniqueItemKey = "date_${key}_${nota.id}",
                        nota = nota
                    )
                )
            }

            buckets.values
                .sortedByDescending { it.sortTimestamp }
                .map {
                    QuickPickerGroup(
                        key = it.key,
                        title = it.title,
                        icon = Icons.Default.CalendarToday,
                        sortTimestamp = it.sortTimestamp,
                        entries = it.entries
                    )
                }
        }

        QuickPickerGroupBy.CUSTOMER -> {
            data class CustomerBucket(
                val key: String,
                val title: String,
                val isGeneric: Boolean,
                val entries: MutableList<QuickPickerGroupEntry>
            )

            val buckets = linkedMapOf<String, CustomerBucket>()
            notas.forEach { nota ->
                val trimmed = nota.customerName.trim()
                val isGeneric = trimmed.isBlank()
                val key = if (isGeneric) "__pelanggan_umum__" else trimmed.lowercase()
                val title = if (isGeneric) "Pelanggan Umum" else trimmed
                val bucket = buckets.getOrPut(key) {
                    CustomerBucket(key = key, title = title, isGeneric = isGeneric, entries = mutableListOf())
                }
                bucket.entries.add(
                    QuickPickerGroupEntry(
                        uniqueItemKey = "cust_${key}_${nota.id}",
                        nota = nota
                    )
                )
            }

            buckets.values
                .sortedWith(compareBy<CustomerBucket> { it.isGeneric }.thenBy { it.title.lowercase() })
                .map {
                    QuickPickerGroup(
                        key = it.key,
                        title = it.title,
                        icon = Icons.Default.Person,
                        entries = it.entries
                    )
                }
        }

        QuickPickerGroupBy.PRODUCT -> {
            data class ProductBucket(
                val key: String,
                val title: String,
                val isFallback: Boolean,
                val entries: MutableList<QuickPickerGroupEntry>
            )

            val buckets = linkedMapOf<String, ProductBucket>()
            val q = searchQuery.trim().lowercase()

            notas.forEach { nota ->
                val namedItems = nota.items.filter { it.name.isNotBlank() }
                if (namedItems.isEmpty()) {
                    val key = "__tanpa_produk__"
                    val bucket = buckets.getOrPut(key) {
                        ProductBucket(key = key, title = "Tanpa Rincian Barang", isFallback = true, entries = mutableListOf())
                    }
                    bucket.entries.add(
                        QuickPickerGroupEntry(
                            uniqueItemKey = "prod_${key}_${nota.id}",
                            nota = nota
                        )
                    )
                } else {
                    val itemsByProdKey = linkedMapOf<String, MutableList<com.ekofebri.nota.models.NotaItemInput>>()
                    namedItems.forEach { item ->
                        val prodKey = item.name.trim().lowercase()
                        itemsByProdKey.getOrPut(prodKey) { mutableListOf() }.add(item)
                    }
                    itemsByProdKey.forEach { (prodKey, matchingItems) ->
                        val displayName = matchingItems.first().name.trim()
                        val qtySummary = matchingItems.joinToString(", ") { item ->
                            val qtyDisplay = formatQuantityDisplay(item.quantity, fallback = "1")
                            val unit = item.unit.trim()
                            if (unit.isNotEmpty()) "$qtyDisplay $unit" else qtyDisplay
                        }
                        val bucket = buckets.getOrPut(prodKey) {
                            ProductBucket(key = prodKey, title = displayName, isFallback = false, entries = mutableListOf())
                        }
                        bucket.entries.add(
                            QuickPickerGroupEntry(
                                uniqueItemKey = "prod_${prodKey}_${nota.id}",
                                nota = nota,
                                matchedItemHighlight = qtySummary
                            )
                        )
                    }
                }
            }

            buckets.values
                .sortedWith(
                    compareBy<ProductBucket> { it.isFallback }
                        .thenByDescending { q.isNotEmpty() && it.title.lowercase().contains(q) }
                        .thenByDescending { it.entries.size }
                        .thenBy { it.title.lowercase() }
                )
                .map {
                    QuickPickerGroup(
                        key = it.key,
                        title = it.title,
                        icon = Icons.Default.Inventory2,
                        entries = it.entries
                    )
                }
        }
    }
}

private fun buildWhatsAppReceiptText(nota: Nota, profile: BusinessProfile): String {
    val storeName = profile.name.ifBlank { "Nota Kasir Pro" }
    return buildString {
        appendLine("*$storeName*")
        appendLine("Nota: #${nota.referenceCode}")
        appendLine("Tanggal: ${nota.date}")
        if (nota.customerName.isNotBlank()) {
            appendLine("Pelanggan: ${nota.customerName}")
        }
        appendLine("--------------------------------")
        if (nota.items.isNotEmpty()) {
            nota.items.forEachIndexed { idx, item ->
                val qtyDisplay = formatQuantityDisplay(item.quantity, fallback = "1")
                val unitPart = if (item.unit.isNotBlank()) " ${item.unit}" else ""
                val pricePart = if (item.price.isNotBlank()) " @ ${item.price}" else ""
                appendLine("${idx + 1}. ${item.name} ($qtyDisplay$unitPart$pricePart)")
            }
            appendLine("--------------------------------")
        }
        appendLine("*Total: ${nota.total}*")
        appendLine("Metode: ${nota.paymentMethod}")
        append("Status: ${nota.status}")
    }
}
