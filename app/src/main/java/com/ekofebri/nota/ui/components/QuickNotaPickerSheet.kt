package com.ekofebri.nota.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.NotaTheme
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

@Composable
fun QuickNotaPickerSheet(
    visible: Boolean,
    notas: List<Nota>,
    businessProfile: BusinessProfile,
    onDismiss: () -> Unit,
    onSelectNota: (Nota) -> Unit,
    onCreateNewNota: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember(visible) { mutableStateOf("") }
    var sharingNotaId by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = visible) {
        onDismiss()
    }

    val filteredNotas = remember(notas, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            notas
        } else {
            notas.filter { nota ->
                nota.customerName.lowercase().contains(q) ||
                    nota.referenceCode.lowercase().contains(q) ||
                    nota.date.lowercase().contains(q) ||
                    nota.total.lowercase().contains(q) ||
                    nota.notes.lowercase().contains(q) ||
                    nota.resolvedCategory().lowercase().contains(q) ||
                    nota.items.any { it.name.lowercase().contains(q) }
            }
        }
    }

    FloatingWindowOverlay(
        visible = visible,
        onDismiss = onDismiss,
        maxWidth = 580.dp,
        heightFraction = 0.88f,
        fillMaxHeight = true,
        windowTestTag = "quick_nota_picker_window"
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 10.dp, top = 14.dp, bottom = 10.dp),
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
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = Color(0xFF7DE3FF),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Ambil Nota Tersimpan",
                            style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Kirim gambar struk atau salin teks ke WhatsApp",
                            style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                            color = TextGray
                        )
                    }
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

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                NotaTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Cari nama pelanggan, kode nota, atau barang...",
                    leadingIcon = Icons.Default.Search,
                    modifier = Modifier.testTag("quick_picker_search_input")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = ProBorder.copy(alpha = 0.6f))

            if (filteredNotas.isEmpty()) {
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
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredNotas, key = { it.id }) { nota ->
                        val isLunas = nota.status.equals("Lunas", ignoreCase = true)
                        val statusColor = if (isLunas) AccentEmerald else AccentAmber
                        val isSharing = sharingNotaId == nota.id

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectNota(nota) }
                                .testTag("quick_picker_detail_${nota.id}"),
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

                                if (nota.notes.isNotBlank()) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("quick_picker_notes_${nota.id}"),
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
                                            .height(44.dp)
                                            .testTag("quick_picker_share_${nota.id}")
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
                                            .height(44.dp)
                                            .testTag("quick_picker_copy_${nota.id}")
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
                val unitPart = if (item.unit.isNotBlank()) " ${item.unit}" else ""
                val pricePart = if (item.price.isNotBlank()) " @ ${item.price}" else ""
                appendLine("${idx + 1}. ${item.name} (${item.quantity}$unitPart$pricePart)")
            }
            appendLine("--------------------------------")
        }
        appendLine("*Total: ${nota.total}*")
        appendLine("Metode: ${nota.paymentMethod}")
        append("Status: ${nota.status}")
    }
}
