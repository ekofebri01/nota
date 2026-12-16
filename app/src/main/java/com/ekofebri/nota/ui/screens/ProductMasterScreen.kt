package com.ekofebri.nota.ui.screens

import com.ekofebri.nota.ui.theme.ambientGlow
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.models.Product
import com.ekofebri.nota.ui.components.DarkSpiralNotebookModalOverlay
import com.ekofebri.nota.ui.components.FloatingWindowOverlay
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentRose
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import java.text.NumberFormat
import java.util.Locale

private fun formatRupiah(amount: Long): String {
    return try {
        NumberFormat.getInstance(Locale("id", "ID")).format(amount)
    } catch (e: Exception) {
        amount.toString()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductMasterScreen(
    visible: Boolean = true,
    viewModel: NotaViewModel,
    onDismiss: () -> Unit,
    onSelectProduct: ((Product) -> Unit)? = null,
    embeddedInNotebook: Boolean = false,
    onOpenProductEditor: ((Product?) -> Unit)? = null
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val notas by viewModel.notas.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("Semua") }

    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var isImporting by remember { mutableStateOf(false) }

    val openProductEditor: (Product?) -> Unit = { product ->
        if (onOpenProductEditor != null) {
            onOpenProductEditor(product)
        } else {
            productToEdit = product
            showAddDialog = true
        }
    }

    var isBatchSelecting by remember { mutableStateOf(false) }
    val selectedProductIds = remember { androidx.compose.runtime.mutableStateMapOf<String, Boolean>() }
    var showBatchCategoryDialog by remember { mutableStateOf(false) }
    var showBatchUnitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = !embeddedInNotebook && visible && !showAddDialog && productToEdit == null && productToDelete == null) {
        onDismiss()
    }

    val categories = remember(products) {
        listOf("Semua") + products.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val filteredProducts = remember(products, searchQuery, selectedCategoryFilter) {
        products.filter { p ->
            val matchesQuery = searchQuery.isBlank() ||
                    p.name.contains(searchQuery, ignoreCase = true) ||
                    p.category.contains(searchQuery, ignoreCase = true) ||
                    p.code.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategoryFilter == "Semua" ||
                    p.category.equals(selectedCategoryFilter, ignoreCase = true)
            matchesQuery && matchesCategory
        }
    }

    val bodyContent: @Composable () -> Unit = {
            Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (embeddedInNotebook) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${products.size} produk tersimpan",
                            style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                            color = TextMuted
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (products.isNotEmpty() && onSelectProduct == null) {
                                Surface(
                                    modifier = Modifier.clickable {
                                        isBatchSelecting = !isBatchSelecting
                                        if (!isBatchSelecting) selectedProductIds.clear()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isBatchSelecting) AccentBlue else AccentBlue.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Category,
                                            contentDescription = null,
                                            tint = if (isBatchSelecting) Color.White else Color(0xFF7DE3FF),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isBatchSelecting) "Selesai" else "Batch",
                                            style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                            color = if (isBatchSelecting) Color.White else Color(0xFF7DE3FF)
                                        )
                                    }
                                }
                            }

                            if (notas.isNotEmpty() && onSelectProduct == null) {
                                Surface(
                                    modifier = Modifier.clickable(enabled = !isImporting) {
                                        isImporting = true
                                        viewModel.importProductsFromNotas { importedCount ->
                                            isImporting = false
                                            if (importedCount > 0) {
                                                Toast.makeText(context, "Berhasil mengimpor $importedCount barang dari riwayat nota!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "Semua barang dari nota sudah ada di database produk.", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = AccentBlue.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (isImporting) {
                                            CircularProgressIndicator(modifier = Modifier.size(13.dp), strokeWidth = 2.dp, color = Color(0xFF7DE3FF))
                                        } else {
                                            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF7DE3FF), modifier = Modifier.size(13.dp))
                                        }
                                        Text("Impor", style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp), color = Color(0xFF7DE3FF))
                                    }
                                }
                            }
                        }
                    }
                } else {
                // Floating Window Top Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ProCardSurface.copy(alpha = 0.78f))
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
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
                            color = AccentBlue.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Inventory2,
                                    contentDescription = null,
                                    tint = Color(0xFF7DE3FF),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (onSelectProduct != null) "Pilih Produk" else "Database Produk",
                                style = NotaTheme.typography.heading.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = "${products.size} produk tersimpan",
                                style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                color = TextMuted
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (products.isNotEmpty() && onSelectProduct == null) {
                            Surface(
                                modifier = Modifier.clickable {
                                    isBatchSelecting = !isBatchSelecting
                                    if (!isBatchSelecting) selectedProductIds.clear()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isBatchSelecting) AccentBlue else AccentBlue.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Category,
                                        contentDescription = null,
                                        tint = if (isBatchSelecting) Color.White else Color(0xFF7DE3FF),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isBatchSelecting) "Selesai" else "Batch",
                                        style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
                                        color = if (isBatchSelecting) Color.White else Color(0xFF7DE3FF)
                                    )
                                }
                            }
                        }

                        if (notas.isNotEmpty() && onSelectProduct == null) {
                            Surface(
                                modifier = Modifier.clickable(enabled = !isImporting) {
                                    isImporting = true
                                    viewModel.importProductsFromNotas { importedCount ->
                                        isImporting = false
                                        if (importedCount > 0) {
                                            Toast.makeText(context, "Berhasil mengimpor $importedCount barang dari riwayat nota!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Semua barang dari nota sudah ada di database produk.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = AccentBlue.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isImporting) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color(0xFF7DE3FF))
                                    } else {
                                        Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF7DE3FF), modifier = Modifier.size(14.dp))
                                    }
                                    Text("Impor", style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, fontSize = 11.5.sp), color = Color(0xFF7DE3FF))
                                }
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("product_master_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup Database Produk",
                                tint = TextGray,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
            // Search Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = ProCardSurface,
                border = BorderStroke(1.dp, if (searchQuery.isNotEmpty()) AccentBlue.copy(alpha = 0.8f) else ProBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Cari",
                        tint = if (searchQuery.isNotEmpty()) AccentBlue else TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                "Cari nama barang, kategori, kode...",
                                style = NotaTheme.typography.body.copy(fontSize = 13.5.sp),
                                color = TextMuted
                            )
                        }
                        androidx.compose.foundation.text.BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = NotaTheme.typography.body.copy(color = Color.White, fontSize = 13.5.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextGray, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Categories Filter (if categories exist)
            if (categories.size > 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategoryFilter == cat
                        Surface(
                            modifier = Modifier.clickable { selectedCategoryFilter = cat },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) AccentBlue else ProCardSurface,
                            border = BorderStroke(1.dp, if (isSelected) AccentBlue else ProBorder)
                        ) {
                            Text(
                                text = cat,
                                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                                color = if (isSelected) Color.White else TextGray,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Product List
            if (filteredProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(0.92f),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                        border = BorderStroke(1.dp, com.ekofebri.nota.ui.theme.CardBorderGradient)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = AccentBlue.copy(alpha = 0.15f),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Inventory2,
                                        contentDescription = null,
                                        tint = Color(0xFF7DE3FF),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (searchQuery.isNotEmpty()) "Barang Tidak Ditemukan" else "Belum Ada Master Produk",
                                style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )

                            Text(
                                text = if (searchQuery.isNotEmpty())
                                    "Tidak ada barang dengan kata kunci '$searchQuery'."
                                else
                                    "Simpan daftar barang dan harga standar di sini agar pembuatan nota jadi super cepat tanpa perlu ketik ulang!",
                                style = NotaTheme.typography.body.copy(fontSize = 13.sp),
                                color = TextGray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            if (searchQuery.isEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { openProductEditor(null) },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth().height(42.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Tambah Produk Baru", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp))
                                    }

                                    if (notas.isNotEmpty()) {
                                        OutlinedButton(
                                            onClick = {
                                                isImporting = true
                                                viewModel.importProductsFromNotas { importedCount ->
                                                    isImporting = false
                                                    Toast.makeText(context, "Berhasil mengimpor $importedCount barang dari riwayat nota!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.6f)),
                                            modifier = Modifier.fillMaxWidth().height(42.dp)
                                        ) {
                                            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF7DE3FF), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Impor dari Riwayat Nota", color = Color(0xFF7DE3FF), style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredProducts, key = { it.id }) { product ->
                        ProductItemCard(
                            product = product,
                            isBatchMode = isBatchSelecting,
                            isSelected = selectedProductIds[product.id] == true,
                            onCheckedChange = { checked ->
                                if (checked) selectedProductIds[product.id] = true
                                else selectedProductIds.remove(product.id)
                            },
                            onCardClick = {
                                if (onSelectProduct != null) {
                                    onSelectProduct(product)
                                } else {
                                    openProductEditor(product)
                                }
                            },
                            onEditClick = { openProductEditor(product) },
                            onDeleteClick = { productToDelete = product }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(88.dp))
                    }
                }
            }
                }
            }

            // Bottom Batch Action Bar
            if (isBatchSelecting && selectedProductIds.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 76.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ProCardSurface,
                    border = BorderStroke(1.5.dp, AccentBlue),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${selectedProductIds.size} dipilih",
                            style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            color = Color.White
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { showBatchCategoryDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Edit Kategori", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showBatchUnitDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("Edit Satuan", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { openProductEditor(null) },
                containerColor = AccentBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_product_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
                    Text("Tambah Produk", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp))
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (embeddedInNotebook) {
            if (visible) {
                bodyContent()
            }
        } else {
            FloatingWindowOverlay(
                visible = visible,
                onDismiss = onDismiss,
                maxWidth = 580.dp,
                heightFraction = 0.90f,
                fillMaxHeight = true,
                windowTestTag = "product_master_floating_window"
            ) {
                bodyContent()
            }
        }

    // Batch Category Edit Dialog
    BatchCategoryEditDialog(
        visible = showBatchCategoryDialog,
        existingCategories = categories.drop(1),
        selectedCount = selectedProductIds.size,
        onDismiss = { showBatchCategoryDialog = false },
        onConfirm = { newCat ->
            val ids = selectedProductIds.keys.toList()
            viewModel.batchUpdateProducts(ids, newCategory = newCat, newUnit = null) { count ->
                Toast.makeText(context, "Berhasil memperbarui kategori $count produk", Toast.LENGTH_SHORT).show()
                showBatchCategoryDialog = false
                isBatchSelecting = false
                selectedProductIds.clear()
            }
        }
    )

    // Batch Unit Edit Dialog
    BatchUnitEditDialog(
        visible = showBatchUnitDialog,
        selectedCount = selectedProductIds.size,
        onDismiss = { showBatchUnitDialog = false },
        onConfirm = { newU ->
            val ids = selectedProductIds.keys.toList()
            viewModel.batchUpdateProducts(ids, newCategory = null, newUnit = newU) { count ->
                Toast.makeText(context, "Berhasil memperbarui satuan $count produk", Toast.LENGTH_SHORT).show()
                showBatchUnitDialog = false
                isBatchSelecting = false
                selectedProductIds.clear()
            }
        }
    )

    // Add or Edit Product Floating Window
    ProductFormDialog(
        visible = visible && (showAddDialog || productToEdit != null),
        initialProduct = productToEdit,
        existingCategories = categories.drop(1), // buang "Semua"
        useDialogWindow = embeddedInNotebook,
        onDismiss = {
            showAddDialog = false
            productToEdit = null
        },
        onSave = { updatedProduct ->
            val isEditing = productToEdit != null
            viewModel.saveProduct(updatedProduct) { success, message ->
                Toast.makeText(
                    context,
                    if (success) (if (isEditing) "Produk berhasil diperbarui" else "Produk berhasil ditambahkan") else message,
                    Toast.LENGTH_SHORT
                ).show()
                if (success) {
                    showAddDialog = false
                    productToEdit = null
                }
            }
        }
    )

    // Delete Confirmation Dialog
    if (visible && productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = {
                Text(
                    "Hapus Produk",
                    style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Text(
                    "Apakah Anda yakin ingin menghapus '${productToDelete?.name}' dari database produk?",
                    style = NotaTheme.typography.body.copy(fontSize = 14.sp),
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    productToDelete?.let { viewModel.deleteProduct(it.id) }
                    productToDelete = null
                    Toast.makeText(context, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show()
                }) {
                    Text("Hapus", color = AccentRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Batal", color = Color(0xFF7DE3FF), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ProCardSurface,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 8.dp
        )
    }
    }
}

@Composable
private fun ProductItemCard(
    product: Product,
    isBatchMode: Boolean = false,
    isSelected: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {},
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = {
                if (isBatchMode) {
                    onCheckedChange(!isSelected)
                } else {
                    onCardClick()
                }
            }),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) AccentBlue.copy(alpha = 0.22f) else ProCardSurface
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            brush = if (isSelected) androidx.compose.ui.graphics.SolidColor(AccentBlue) else com.ekofebri.nota.ui.theme.CardBorderGradient
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isBatchMode) {
                    androidx.compose.material3.Checkbox(
                        checked = isSelected,
                        onCheckedChange = onCheckedChange,
                        colors = androidx.compose.material3.CheckboxDefaults.colors(
                            checkedColor = AccentBlue,
                            uncheckedColor = TextMuted
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AccentBlue.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Sell,
                            contentDescription = null,
                            tint = Color(0xFF7DE3FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = product.name,
                        style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 14.5.sp),
                        color = Color.White
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Rp ${formatRupiah(product.price)}",
                            style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            color = AccentEmerald
                        )

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = product.unit.ifBlank { "Pcs" },
                                style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                                color = TextGray,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        if (product.category.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = AccentBlue.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = product.category,
                                    style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFF7DE3FF),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (!isBatchMode) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit",
                            tint = Color(0xFF7DE3FF),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = AccentRose,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatchCategoryEditDialog(
    visible: Boolean,
    existingCategories: List<String>,
    selectedCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    if (!visible) return
    var categoryInput by remember { mutableStateOf("") }
    val categorySuggestions = remember(categoryInput, existingCategories) {
        val query = categoryInput.trim()
        existingCategories
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .filter { query.isBlank() || it.contains(query, ignoreCase = true) }
            .sortedBy { it.lowercase() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Batch Edit Kategori ($selectedCount Produk)",
                style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Masukkan kategori baru yang akan diterapkan ke semua produk terpilih:",
                    style = NotaTheme.typography.body.copy(fontSize = 13.sp),
                    color = TextGray
                )
                OutlinedTextField(
                    value = categoryInput,
                    onValueChange = { categoryInput = it },
                    placeholder = { Text("Contoh: Tingwe / Umum / Rokok", color = TextMuted, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = ProBorder,
                        focusedContainerColor = ProCardSurfaceLight,
                        unfocusedContainerColor = ProCardSurfaceLight,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                if (categorySuggestions.isNotEmpty()) {
                    Text("Kategori Tersimpan:", style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = TextMuted)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categorySuggestions.forEach { c ->
                            Surface(
                                modifier = Modifier.clickable { categoryInput = c },
                                shape = RoundedCornerShape(6.dp),
                                color = if (categoryInput.equals(c, true)) AccentBlue.copy(alpha = 0.25f) else ProCardSurfaceLight,
                                border = BorderStroke(1.dp, if (categoryInput.equals(c, true)) AccentBlue else ProBorder)
                            ) {
                                Text(
                                    text = c,
                                    style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                    color = if (categoryInput.equals(c, true)) Color(0xFF7DE3FF) else TextGray,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (categoryInput.isNotBlank()) {
                        onConfirm(categoryInput.trim())
                    }
                },
                enabled = categoryInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Terapkan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextGray, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = ProCardSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun BatchUnitEditDialog(
    visible: Boolean,
    selectedCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    if (!visible) return
    var unitInput by remember { mutableStateOf("Pcs") }
    val quickUnits = listOf("Pcs", "Pack", "Slop", "Bungkus", "Kg", "Box", "Botol", "Lusin", "Gram", "Unit")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Batch Edit Satuan ($selectedCount Produk)",
                style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Masukkan satuan baru yang akan diterapkan ke semua produk terpilih:",
                    style = NotaTheme.typography.body.copy(fontSize = 13.sp),
                    color = TextGray
                )
                OutlinedTextField(
                    value = unitInput,
                    onValueChange = { unitInput = it },
                    placeholder = { Text("Pcs / Pack / Box", color = TextMuted, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = ProBorder,
                        focusedContainerColor = ProCardSurfaceLight,
                        unfocusedContainerColor = ProCardSurfaceLight,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                Text("Satuan Cepat:", style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = TextMuted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickUnits.forEach { u ->
                        Surface(
                            modifier = Modifier.clickable { unitInput = u },
                            shape = RoundedCornerShape(6.dp),
                            color = if (unitInput.equals(u, true)) AccentBlue.copy(alpha = 0.25f) else ProCardSurfaceLight,
                            border = BorderStroke(1.dp, if (unitInput.equals(u, true)) AccentBlue else ProBorder)
                        ) {
                            Text(
                                text = u,
                                style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                color = if (unitInput.equals(u, true)) Color(0xFF7DE3FF) else TextGray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (unitInput.isNotBlank()) {
                        onConfirm(unitInput.trim())
                    }
                },
                enabled = unitInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Terapkan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextGray, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = ProCardSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ProductFormDialog(
    visible: Boolean = true,
    initialProduct: Product? = null,
    existingCategories: List<String> = emptyList(),
    useDialogWindow: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var cachedProduct by remember { mutableStateOf(initialProduct) }
    if (visible) {
        cachedProduct = initialProduct
    }

    val sessionState = remember {
        object {
            var count = 0
            var wasVisible = false
        }
    }
    if (visible && !sessionState.wasVisible) {
        sessionState.count++
    }
    sessionState.wasVisible = visible

    if (useDialogWindow) {
        if (visible) {
            Dialog(
                onDismissRequest = onDismiss,
                properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
            ) {
                DarkSpiralNotebookModalOverlay(
                    visible = true,
                    onDismiss = onDismiss,
                    dismissOnClickOutside = false,
                    windowTestTag = "product_form_floating_window"
                ) {
                    key(sessionState.count, cachedProduct?.id) {
                        ProductFormBody(
                            initialProduct = cachedProduct,
                            existingCategories = existingCategories,
                            embeddedInNotebook = false,
                            onDismiss = onDismiss,
                            onSave = onSave
                        )
                    }
                }
            }
        }
        return
    }

    BackHandler(enabled = visible) {
        onDismiss()
    }

    DarkSpiralNotebookModalOverlay(
        visible = visible,
        onDismiss = onDismiss,
        dismissOnClickOutside = false,
        windowTestTag = "product_form_floating_window"
    ) {
        key(sessionState.count, cachedProduct?.id) {
            ProductFormBody(
                initialProduct = cachedProduct,
                existingCategories = existingCategories,
                embeddedInNotebook = false,
                onDismiss = onDismiss,
                onSave = onSave
            )
        }
    }
}

@Composable
internal fun ProductFormBody(
    initialProduct: Product? = null,
    existingCategories: List<String> = emptyList(),
    embeddedInNotebook: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var priceText by remember { mutableStateOf(if (initialProduct != null && initialProduct.price > 0) initialProduct.price.toString() else "") }
    var unit by remember { mutableStateOf(initialProduct?.unit?.ifBlank { "Pcs" } ?: "Pcs") }
    var category by remember { mutableStateOf(initialProduct?.category ?: "") }
    var categoryFocused by remember { mutableStateOf(false) }

    // Saran kategori yang sudah tersimpan, difilter sesuai teks yang sedang diketik
    val categorySuggestions = remember(category, existingCategories) {
        val query = category.trim()
        existingCategories
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
            .filter { query.isBlank() || it.contains(query, ignoreCase = true) }
            .sortedBy { it.lowercase() }
    }
    var code by remember { mutableStateOf(initialProduct?.code ?: "") }

    val quickUnits = listOf("Pcs", "Pack", "Slop", "Bungkus", "Kg", "Box", "Botol", "Lusin", "Gram", "Unit", "Meter", "Porsi")

    Column(modifier = if (embeddedInNotebook) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
        if (!embeddedInNotebook) {
            // Pinned Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ProCardSurface.copy(alpha = 0.60f))
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AccentBlue.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (initialProduct != null) Icons.Default.Edit else Icons.Default.Add,
                                contentDescription = null,
                                tint = Color(0xFF7DE3FF),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = if (initialProduct != null) "Edit Produk" else "Tambah Produk Baru",
                        style = NotaTheme.typography.heading.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = TextGray, modifier = Modifier.size(20.dp))
                }
            }

            HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))
        }

        // Scrollable Middle Form
        Column(
            modifier = Modifier
                .weight(1f, fill = embeddedInNotebook)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Nama Barang
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("NAMA PRODUK / BARANG *", style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = TextMuted)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text("Contoh: Rokok Sampoerna Mild", color = TextMuted, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Sell, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = ProBorder,
                            focusedContainerColor = ProCardSurfaceLight,
                            unfocusedContainerColor = ProCardSurfaceLight,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                }

                // 2. Harga Jual
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("HARGA JUAL (RP) *", style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = TextMuted)
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { input ->
                            val clean = input.filter { it.isDigit() }
                            priceText = clean
                        },
                        placeholder = { Text("0", color = TextMuted, fontSize = 13.sp) },
                        leadingIcon = {
                            Text("Rp", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp), color = TextGray, modifier = Modifier.padding(start = 12.dp, end = 4.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = ProBorder,
                            focusedContainerColor = ProCardSurfaceLight,
                            unfocusedContainerColor = ProCardSurfaceLight,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )
                }

                // 3. Satuan Barang & Quick Chips
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SATUAN BARANG", style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = TextMuted)
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        placeholder = { Text("Pcs / Pack / Kg", color = TextMuted, fontSize = 13.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AccentBlue,
                            unfocusedBorderColor = ProBorder,
                            focusedContainerColor = ProCardSurfaceLight,
                            unfocusedContainerColor = ProCardSurfaceLight,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        quickUnits.forEach { u ->
                            val isSelected = unit.equals(u, ignoreCase = true)
                            Surface(
                                modifier = Modifier.clickable { unit = u },
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) AccentBlue.copy(alpha = 0.25f) else ProCardSurfaceLight,
                                border = BorderStroke(1.dp, if (isSelected) AccentBlue else ProBorder)
                            ) {
                                Text(
                                    text = u,
                                    style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                                    color = if (isSelected) Color(0xFF7DE3FF) else TextGray,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Kategori & Kode/SKU (Opsional)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("KATEGORI (OPSIONAL)", style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = TextMuted)
                        OutlinedTextField(
                            value = category,
                            onValueChange = { category = it },
                            placeholder = { Text("Contoh: Rokok / Minuman", color = TextMuted, fontSize = 12.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { categoryFocused = it.isFocused },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentBlue,
                                unfocusedBorderColor = ProBorder,
                                focusedContainerColor = ProCardSurfaceLight,
                                unfocusedContainerColor = ProCardSurfaceLight,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("KODE / SKU (OPSIONAL)", style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = TextMuted)
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it },
                            placeholder = { Text("Contoh: ROK-01", color = TextMuted, fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentBlue,
                                unfocusedBorderColor = ProBorder,
                                focusedContainerColor = ProCardSurfaceLight,
                                unfocusedContainerColor = ProCardSurfaceLight,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true
                        )
                    }
                }

                // Preview kategori yang sudah tersimpan (muncul saat kolom Kategori diketik/difokus)
                if (categoryFocused && categorySuggestions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "KATEGORI TERSIMPAN",
                            style = NotaTheme.typography.label.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = TextMuted
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            categorySuggestions.forEach { c ->
                                val isSelected = category.trim().equals(c, ignoreCase = true)
                                Surface(
                                    modifier = Modifier.clickable { category = c },
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) AccentBlue.copy(alpha = 0.25f) else ProCardSurfaceLight,
                                    border = BorderStroke(1.dp, if (isSelected) AccentBlue else ProBorder)
                                ) {
                                    Text(
                                        text = c,
                                        style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                                        color = if (isSelected) Color(0xFF7DE3FF) else TextGray,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

            Spacer(modifier = Modifier.height(4.dp))
        }

        // Pinned Dynamic Bottom Action Bar (Always stays above keyboard)
        HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ProCardSurface.copy(alpha = 0.85f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, com.ekofebri.nota.ui.theme.CardBorderGradient),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Batal", color = TextGray, style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold))
                }

                Button(
                    onClick = {
                        if (name.isBlank()) return@Button
                        val priceLong = priceText.toLongOrNull() ?: 0L
                        val finalProduct = Product(
                            id = initialProduct?.id ?: "",
                            name = name.trim(),
                            price = priceLong,
                            unit = unit.trim().ifBlank { "Pcs" },
                            category = category.trim(),
                            code = code.trim(),
                            createdAt = initialProduct?.createdAt ?: System.currentTimeMillis()
                        )
                        onSave(finalProduct)
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_product_button")
                ) {
                    Text("Simpan", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
