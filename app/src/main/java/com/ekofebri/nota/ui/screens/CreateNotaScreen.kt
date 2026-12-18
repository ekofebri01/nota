package com.ekofebri.nota.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.models.Customer
import com.ekofebri.nota.models.CustomerProductSuggestion
import com.ekofebri.nota.models.Nota
import com.ekofebri.nota.models.NotaItemInput
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.models.Product
import com.ekofebri.nota.models.calculateItemSubtotal
import com.ekofebri.nota.models.formatQuantityDisplay
import com.ekofebri.nota.ui.components.FloatingWindowOverlay
import com.ekofebri.nota.ui.components.NotaTextField
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.ekofebri.nota.utils.NotaCategoryEngine
import com.ekofebri.nota.utils.NotaDateUtils
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateNotaScreen(
    visible: Boolean = true,
    viewModel: NotaViewModel,
    notaToEdit: Nota? = null,
    scrimAlpha: Float = 0.68f,
    onDismiss: () -> Unit
) {
    val businessProfile by viewModel.businessProfile.collectAsState()
    var showLiveReceiptPreview by remember { mutableStateOf(false) }
    var mountLivePreview by remember { mutableStateOf(false) }
    var showProductPicker by remember { mutableStateOf(false) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    var mountProductPicker by remember { mutableStateOf(false) }
    var mountCustomerPicker by remember { mutableStateOf(false) }
    var liveNotaForPreview by remember { mutableStateOf<Nota?>(null) }
    var onSaveFromPreview by remember { mutableStateOf<(() -> Unit)?>(null) }
    var onProductPicked by remember { mutableStateOf<((Product) -> Unit)?>(null) }
    var onCustomerPicked by remember { mutableStateOf<((Customer) -> Unit)?>(null) }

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

    LaunchedEffect(visible) {
        if (!visible) {
            showLiveReceiptPreview = false
            showProductPicker = false
            showCustomerPicker = false
        }
    }

    BackHandler(enabled = visible && !showLiveReceiptPreview && !showProductPicker && !showCustomerPicker) {
        onDismiss()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        FloatingWindowOverlay(
            visible = visible,
            onDismiss = onDismiss,
            maxWidth = 580.dp,
            heightFraction = 0.92f,
            fillMaxHeight = true,
            dismissOnClickOutside = false,
            scrimAlpha = scrimAlpha,
            windowTestTag = "create_nota_floating_window"
        ) {
            key(sessionState.count, notaToEdit?.id) {
                CreateNotaFloatingBody(
                    viewModel = viewModel,
                    notaToEdit = notaToEdit,
                    onDismiss = onDismiss,
                    onOpenPreview = { notaPreview, saveAction ->
                        liveNotaForPreview = notaPreview
                        onSaveFromPreview = saveAction
                        mountLivePreview = true
                        showLiveReceiptPreview = true
                    },
                    onOpenProductPicker = { callback ->
                        onProductPicked = callback
                        mountProductPicker = true
                        showProductPicker = true
                    },
                    onOpenCustomerPicker = { callback ->
                        onCustomerPicked = callback
                        mountCustomerPicker = true
                        showCustomerPicker = true
                    }
                )
            }
        }

        // Live Receipt Preview Floating Window
        BackHandler(enabled = showLiveReceiptPreview) {
            showLiveReceiptPreview = false
        }
        if (mountLivePreview) {
            FloatingWindowOverlay(
                visible = showLiveReceiptPreview && liveNotaForPreview != null,
                onDismiss = { showLiveReceiptPreview = false },
                maxWidth = 540.dp,
                heightFraction = 0.90f,
                fillMaxHeight = true,
                windowTestTag = "live_receipt_floating_window"
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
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
                                        Icons.AutoMirrored.Filled.ReceiptLong,
                                        contentDescription = null,
                                        tint = Color(0xFF7DE3FF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                "Preview Struk",
                                style = NotaTheme.typography.heading.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    showLiveReceiptPreview = false
                                    onSaveFromPreview?.invoke()
                                }
                            ) {
                                Text("Simpan", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, color = AccentEmerald, fontSize = 14.5.sp))
                            }
                            IconButton(
                                onClick = { showLiveReceiptPreview = false },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup Preview", tint = TextGray, modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            "Tampilan struk otomatis terupdate sesuai isian nota.",
                            style = NotaTheme.typography.label.copy(fontSize = 12.sp),
                            color = TextGray
                        )

                        liveNotaForPreview?.let { previewNota ->
                            ThermalReceiptView(
                                nota = previewNota,
                                businessProfile = businessProfile
                            )
                        }

                        Button(
                            onClick = { showLiveReceiptPreview = false },
                            colors = ButtonDefaults.buttonColors(containerColor = ProCardSurfaceLight),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Kembali ke Formulir", style = NotaTheme.typography.body.copy(color = Color.White, fontWeight = FontWeight.Bold))
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }

        // Floating Product Picker
        if (mountProductPicker) {
            ProductMasterScreen(
                visible = showProductPicker,
                viewModel = viewModel,
                onDismiss = { showProductPicker = false },
                onSelectProduct = { selectedProduct ->
                    onProductPicked?.invoke(selectedProduct)
                    showProductPicker = false
                }
            )
        }

        // Floating Customer Picker
        if (mountCustomerPicker) {
            CustomerMasterScreen(
                visible = showCustomerPicker,
                viewModel = viewModel,
                onDismiss = { showCustomerPicker = false },
                onSelectCustomer = { selectedCustomer ->
                    onCustomerPicked?.invoke(selectedCustomer)
                    showCustomerPicker = false
                }
            )
        }
    }
}

@Composable
private fun CreateNotaFloatingBody(
    viewModel: NotaViewModel,
    notaToEdit: Nota? = null,
    onDismiss: () -> Unit,
    onOpenPreview: (Nota, () -> Unit) -> Unit,
    onOpenProductPicker: ((Product) -> Unit) -> Unit,
    onOpenCustomerPicker: ((Customer) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val savedNotas by viewModel.notas.collectAsState()
    val masterProducts by viewModel.products.collectAsState()
    val masterCustomers by viewModel.customers.collectAsState()
    val categoryRules by viewModel.categoryRules.collectAsState()
    var activePickerItemIndex by remember { mutableStateOf<Int?>(null) }

    // 1. Unique Customers Suggestion list (dari Master Pelanggan + Riwayat Nota)
    val customerSuggestions = remember(savedNotas, masterCustomers) {
        val fromMaster = masterCustomers.map {
            com.ekofebri.nota.models.CustomerSuggestion(
                name = it.name,
                phoneNumber = it.phoneNumber,
                address = it.address
            )
        }
        val fromNotas = savedNotas.map {
            com.ekofebri.nota.models.CustomerSuggestion(
                name = it.customerName,
                phoneNumber = it.phoneNumber,
                address = it.address
            )
        }
        (fromMaster + fromNotas).distinctBy { it.name.lowercase().trim() }
    }

    // 2. Unique Products Suggestion list (dari Master Produk + Riwayat Nota)
    val productSuggestions = remember(savedNotas, masterProducts) {
        val fromMaster = masterProducts.map {
            NotaItemInput(
                name = it.name,
                quantity = "1",
                unit = it.unit.ifBlank { "Pcs" },
                price = if (it.price > 0) it.price.toString() else ""
            )
        }
        val fromNotas = savedNotas.flatMap { it.items }.map {
            NotaItemInput(
                name = it.name,
                quantity = "1",
                unit = it.unit,
                price = it.price
            )
        }
        (fromMaster + fromNotas).distinctBy { it.name.lowercase().trim() }
    }

    // 3. Unique Saved Units list from all previous transactions & master products
    val deletedUnits by viewModel.deletedUnits.collectAsState()
    val savedUnitsList = remember(savedNotas, masterProducts, deletedUnits) {
        val fromNotas = savedNotas.flatMap { it.items }.map { it.unit.trim() }
        val fromMaster = masterProducts.map { it.unit.trim() }
        (fromNotas + fromMaster).filter { it.isNotEmpty() && !deletedUnits.contains(it) }.distinct()
    }

    var customerName by remember { mutableStateOf(notaToEdit?.customerName ?: "") }
    var phoneNumber by remember { mutableStateOf(notaToEdit?.phoneNumber ?: "") }
    var address by remember { mutableStateOf(notaToEdit?.address ?: "") }

    // 4. Indeks saran produk per pelanggan dibangun sekali per perubahan riwayat nota/produk
    val customerHistoryIndex = remember(savedNotas, masterProducts) {
        buildCustomerProductHistoryIndex(
            savedNotas = savedNotas,
            masterProducts = masterProducts
        )
    }
    val matchedCustomerHistory = remember(customerHistoryIndex, customerName) {
        customerHistoryIndex.resolve(customerName)
    }
    val matchedCustomerLabel = matchedCustomerHistory?.first ?: ""
    val customerProductSuggestions = matchedCustomerHistory?.second ?: emptyList()

    val contactPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val contactUri: Uri? = result.data?.data
            if (contactUri != null) {
                try {
                    val contentResolver = context.contentResolver
                    var pickedName = ""
                    var pickedPhone = ""

                    // 1. Baca langsung dari URI spesifik yang dipilih pengguna.
                    // Melalui ACTION_PICK CommonDataKinds.Phone, Android otomatis memberikan
                    // izin baca sementara (URI permission) ke baris kontak ini tanpa perlu izin READ_CONTACTS global.
                    val projection = arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    )

                    try {
                        contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                                if (nameIdx != -1) {
                                    pickedName = cursor.getString(nameIdx) ?: ""
                                }
                                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                                if (numIdx != -1) {
                                    pickedPhone = cursor.getString(numIdx) ?: ""
                                }
                            }
                        }
                    } catch (queryEx: Exception) {
                        // Jika perangkat OEM tertentu memerlukan query tanpa projection spesifik
                    }

                    // 2. Fallback pembacaan kolom alternatif jika belum terisi
                    if (pickedName.isEmpty() || pickedPhone.isEmpty()) {
                        try {
                            contentResolver.query(contactUri, null, null, null, null)?.use { cursor ->
                                if (cursor.moveToFirst()) {
                                    if (pickedName.isEmpty()) {
                                        val altNameCols = listOf("display_name", "display_name_primary", "name")
                                        for (col in altNameCols) {
                                            val idx = cursor.getColumnIndex(col)
                                            if (idx != -1) {
                                                val v = cursor.getString(idx)
                                                if (!v.isNullOrBlank()) {
                                                    pickedName = v
                                                    break
                                                }
                                            }
                                        }
                                    }
                                    if (pickedPhone.isEmpty()) {
                                        val altPhoneCols = listOf("data1", "data4", "number", "phone_number")
                                        for (col in altPhoneCols) {
                                            val idx = cursor.getColumnIndex(col)
                                            if (idx != -1) {
                                                val v = cursor.getString(idx)
                                                if (!v.isNullOrBlank()) {
                                                    pickedPhone = v
                                                    break
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            // Abaikan fallback query jika terjadi proteksi
                        }
                    }

                    if (pickedName.isNotEmpty()) {
                        customerName = pickedName
                    }
                    if (pickedPhone.isNotEmpty()) {
                        val cleanPhone = pickedPhone.replace(Regex("[^0-9+]"), "")
                        phoneNumber = cleanPhone
                    }

                    if (pickedName.isNotEmpty() || pickedPhone.isNotEmpty()) {
                        Toast.makeText(context, "Kontak '$pickedName' berhasil dipilih!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Kontak dipilih, namun detail nomor telepon tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(context, "Gagal mengambil kontak: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    
    var selectedDate by remember {
        mutableStateOf(
            notaToEdit?.date?.takeIf { it.isNotBlank() }
                ?: SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
        )
    }

    var referenceCode by remember(notaToEdit) {
        mutableStateOf(
            notaToEdit?.referenceCode ?: viewModel.generateNextInvoiceNumber(selectedDate)
        )
    }

    LaunchedEffect(selectedDate) {
        if (notaToEdit == null && (referenceCode.isBlank() || referenceCode.startsWith("INV-"))) {
            referenceCode = viewModel.generateNextInvoiceNumber(selectedDate)
        }
    }

    var items by remember { mutableStateOf(notaToEdit?.items ?: listOf(NotaItemInput(name = "", quantity = "1", unit = "Pack", price = ""))) }
    var status by remember { mutableStateOf(notaToEdit?.status ?: "Lunas") }
    var paymentMethod by remember { mutableStateOf(notaToEdit?.paymentMethod ?: "Tunai") }
    var discount by remember { mutableStateOf(if (notaToEdit != null && notaToEdit.discount > 0) notaToEdit.discount.toString() else "") }
    var shippingCost by remember { mutableStateOf(if (notaToEdit != null && notaToEdit.shippingCost > 0) notaToEdit.shippingCost.toString() else "") }
    var notes by remember { mutableStateOf(notaToEdit?.notes ?: "") }

    val availableCategories = remember(categoryRules, savedNotas, masterProducts) {
        NotaCategoryEngine.collectAvailableCategories(categoryRules, savedNotas, masterProducts)
    }
    val autoDetectedCategory by remember(items, masterProducts, categoryRules) {
        derivedStateOf {
            NotaCategoryEngine.resolveNotaCategory(items, masterProducts, categoryRules)
        }
    }
    var selectedCategory by remember(notaToEdit) {
        mutableStateOf(
            notaToEdit?.category?.trim()?.takeIf { it.isNotEmpty() }
                ?: NotaCategoryEngine.resolveNotaCategory(
                    notaToEdit?.items ?: emptyList(),
                    masterProducts,
                    categoryRules
                )
        )
    }
    var isCategoryManual by remember(notaToEdit) {
        mutableStateOf(
            notaToEdit != null &&
                notaToEdit.items.isEmpty() &&
                notaToEdit.category.trim().isNotEmpty()
        )
    }

    LaunchedEffect(autoDetectedCategory, isCategoryManual) {
        if (!isCategoryManual) {
            selectedCategory = autoDetectedCategory
        }
    }

    val subtotal by remember {
        derivedStateOf {
            items.sumOf {
                val price = it.price.toLongOrNull() ?: 0L
                calculateItemSubtotal(it.quantity.ifBlank { "1" }, price)
            }
        }
    }

    val discVal by remember { derivedStateOf { discount.toLongOrNull() ?: 0L } }
    val shipVal by remember { derivedStateOf { shippingCost.toLongOrNull() ?: 0L } }
    val grandTotal by remember { derivedStateOf { (subtotal - discVal + shipVal).coerceAtLeast(0L) } }

    var isSaving by remember { mutableStateOf(false) }

    val saveNotaAction = {
        if (!isSaving) {
            if (customerName.isBlank()) {
                Toast.makeText(context, "Nama pelanggan harus diisi", Toast.LENGTH_SHORT).show()
            } else if (items.any { it.name.isBlank() || it.price.isBlank() }) {
                Toast.makeText(context, "Nama barang dan harga wajib diisi", Toast.LENGTH_SHORT).show()
            } else {
                isSaving = true
                val appContext = context.applicationContext
                val notaId = notaToEdit?.id ?: "NOTA_${System.currentTimeMillis()}"
                val finalRefCode = referenceCode.ifBlank { viewModel.generateNextInvoiceNumber(selectedDate) }
                val finalCategory = selectedCategory.trim().ifBlank { autoDetectedCategory }
                val normalizedItems = items.map {
                    it.copy(quantity = formatQuantityDisplay(it.quantity, fallback = "1"))
                }
                val newNota = Nota(
                    id = notaId,
                    referenceCode = finalRefCode,
                    customerName = customerName,
                    phoneNumber = phoneNumber,
                    address = address,
                    date = selectedDate,
                    total = "Rp ${formatCurrency(grandTotal)}",
                    status = status,
                    subtotal = subtotal,
                    discount = discVal,
                    shippingCost = shipVal,
                    paymentMethod = paymentMethod,
                    notes = notes,
                    items = normalizedItems,
                    isPickedUp = notaToEdit?.isPickedUp ?: false,
                    category = finalCategory
                )
                viewModel.saveNota(newNota) {
                    isSaving = false
                    Toast.makeText(
                        appContext,
                        if (notaToEdit != null) "Nota berhasil diperbarui!" else "Nota berhasil dibuat & disimpan!",
                        Toast.LENGTH_SHORT
                    ).show()
                    onDismiss()
                }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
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
                            imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = Color(0xFF7DE3FF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (notaToEdit != null) "Edit Nota #${notaToEdit.referenceCode}" else "Buat Nota Baru",
                        style = NotaTheme.typography.heading.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = if (notaToEdit != null) "Perbarui data transaksi" else "Transaksi kasir cepat",
                        style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                        color = TextMuted,
                        maxLines = 1
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    modifier = Modifier.clickable {
                        val liveNota = Nota(
                            id = notaToEdit?.id ?: "NOTA_${System.currentTimeMillis()}",
                            referenceCode = referenceCode.ifBlank { "INV-PREVIEW" },
                            customerName = customerName.ifBlank { "Pelanggan Umum" },
                            phoneNumber = phoneNumber,
                            address = address,
                            date = selectedDate,
                            total = "Rp ${formatCurrency(grandTotal)}",
                            status = status,
                            subtotal = subtotal,
                            discount = discVal,
                            shippingCost = shipVal,
                            paymentMethod = paymentMethod,
                            notes = notes,
                            items = items.filter { it.name.isNotBlank() }.ifEmpty { items }.map {
                                it.copy(quantity = formatQuantityDisplay(it.quantity, fallback = "1"))
                            },
                            category = selectedCategory.trim().ifBlank { autoDetectedCategory }
                        )
                        onOpenPreview(liveNota, saveNotaAction)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = AccentBlue.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = "Preview Struk", tint = Color(0xFF7DE3FF), modifier = Modifier.size(14.dp))
                        Text("Struk", style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, fontSize = 11.5.sp), color = Color(0xFF7DE3FF))
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("create_nota_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup Form Nota",
                        tint = TextGray,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(modifier = Modifier.height(2.dp))

            // 1. TANGGAL TRANSAKSI / NOTA (PICKUP TANGGAL) & NOMOR NOTA
            DateSection(
                selectedDate = selectedDate,
                onDateChange = { selectedDate = it },
                referenceCode = referenceCode,
                onReferenceCodeChange = { referenceCode = it }
            )

            BuyerInfoSection(
                name = customerName,
                onNameChange = { customerName = it },
                phone = phoneNumber,
                onPhoneChange = { phoneNumber = it },
                address = address,
                onAddressChange = { address = it },
                customerSuggestions = customerSuggestions,
                autoFocusName = notaToEdit == null,
                onSuggestionSelected = { sugg ->
                    customerName = sugg.name
                    phoneNumber = sugg.phoneNumber
                    address = sugg.address
                },
                onPickContact = {
                    try {
                        val pickIntent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
                        contactPickerLauncher.launch(pickIntent)
                    } catch (e: Exception) {
                        try {
                            val fallbackIntent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
                            contactPickerLauncher.launch(fallbackIntent)
                        } catch (e2: Exception) {
                            Toast.makeText(context, "Aplikasi kontak tidak ditemukan", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onOpenCustomerPicker = {
                    onOpenCustomerPicker { selectedCustomer ->
                        customerName = selectedCustomer.name
                        phoneNumber = selectedCustomer.phoneNumber
                        address = selectedCustomer.address
                    }
                }
            )

            ItemsSection(
                items = items,
                onItemChanged = { index, updated ->
                    items = items.toMutableList().also { it[index] = updated }
                },
                onAddItem = {
                    items = items + NotaItemInput(name = "", quantity = "1", unit = "Pack", price = "")
                },
                onDeleteItem = { index ->
                    if (items.size > 1) {
                        items = items.toMutableList().also { it.removeAt(index) }
                    }
                },
                productSuggestions = productSuggestions,
                customerProductSuggestions = customerProductSuggestions,
                matchedCustomerLabel = matchedCustomerLabel,
                savedUnitsList = savedUnitsList,
                deletedUnits = deletedUnits,
                onProductSelected = { index, sugg ->
                    items = items.toMutableList().also {
                        it[index] = it[index].copy(
                            name = sugg.name,
                            unit = sugg.unit.ifEmpty { "Pack" },
                            price = sugg.price
                        )
                    }
                    // Auto-restore if unit was deleted
                    if (deletedUnits.contains(sugg.unit.ifEmpty { "Pack" })) {
                        viewModel.restoreUnit(sugg.unit.ifEmpty { "Pack" })
                    }
                },
                onAddQuickProduct = { sugg ->
                    val resolvedUnit = sugg.unit.ifEmpty { "Pack" }
                    items = items + NotaItemInput(
                        name = sugg.name,
                        quantity = "1",
                        unit = resolvedUnit,
                        price = sugg.price
                    )
                    if (deletedUnits.contains(resolvedUnit)) {
                        viewModel.restoreUnit(resolvedUnit)
                    }
                },
                onOpenProductPicker = { index ->
                    activePickerItemIndex = index
                    onOpenProductPicker { selectedProduct ->
                        val idx = activePickerItemIndex ?: (items.size - 1)
                        if (idx in items.indices) {
                            items = items.toMutableList().also {
                                it[idx] = it[idx].copy(
                                    name = selectedProduct.name,
                                    unit = selectedProduct.unit.ifBlank { "Pcs" },
                                    price = if (selectedProduct.price > 0) selectedProduct.price.toString() else it[idx].price
                                )
                            }
                            if (deletedUnits.contains(selectedProduct.unit.ifBlank { "Pcs" })) {
                                viewModel.restoreUnit(selectedProduct.unit.ifBlank { "Pcs" })
                            }
                        }
                    }
                },
                onDeleteUnit = { viewModel.deleteUnit(it) },
                onRestoreUnit = { viewModel.restoreUnit(it) }
            )

            NotaCategorySection(
                selectedCategory = selectedCategory,
                autoDetectedCategory = autoDetectedCategory,
                isManualOverride = isCategoryManual,
                availableCategories = availableCategories,
                onSelectCategory = { newCat ->
                    val clean = newCat.trim()
                    if (clean.isNotEmpty()) {
                        selectedCategory = clean
                        isCategoryManual = !clean.equals(autoDetectedCategory, ignoreCase = true)
                    }
                },
                onResetToAuto = {
                    isCategoryManual = false
                    selectedCategory = autoDetectedCategory
                }
            )

            // Payment & Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                border = BorderStroke(1.dp, com.ekofebri.nota.ui.theme.CardBorderGradient)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("STATUS & PEMBAYARAN", style = NotaTheme.typography.label.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp), color = TextMuted)
                    
                    // Status selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Status Nota", style = NotaTheme.typography.label, color = TextGray)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Lunas", "Tagihan").forEach { st ->
                                val isSelected = status == st
                                val activeColor = if (st == "Lunas") AccentEmerald else Color(0xFFE11D48)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { status = st },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) activeColor else ProCardSurfaceLight,
                                    border = BorderStroke(1.dp, if (isSelected) activeColor else ProBorder)
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                        Text(st, style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold), color = if (isSelected) Color.White else TextGray)
                                    }
                                }
                            }
                        }
                    }

                    // Payment Method selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Metode Pembayaran", style = NotaTheme.typography.label, color = TextGray)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                Pair("Tunai", Icons.Default.Payments),
                                Pair("Transfer", Icons.Default.CreditCard),
                                Pair("QRIS", Icons.Default.QrCode),
                                Pair("E-Wallet", Icons.Default.Wallet)
                            ).forEach { (pm, icon) ->
                                val isSelected = paymentMethod == pm
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { paymentMethod = pm },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) AccentBlue else ProCardSurfaceLight,
                                    border = BorderStroke(1.dp, if (isSelected) AccentBlue else ProBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(icon, contentDescription = null, tint = if (isSelected) Color.White else TextGray, modifier = Modifier.size(16.dp))
                                        Text(pm, style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal), color = if (isSelected) Color.White else TextGray)
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NotaTextField(
                            value = discount,
                            onValueChange = { discount = it },
                            placeholder = "Diskon (Rp)",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        NotaTextField(
                            value = shippingCost,
                            onValueChange = { shippingCost = it },
                            placeholder = "Ongkir (Rp)",
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }

                    NotaTextField(value = notes, onValueChange = { notes = it }, placeholder = "Catatan tambahan untuk pelanggan")
                }
            }

            // Summary Breakdown Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                border = BorderStroke(1.dp, com.ekofebri.nota.ui.theme.CardBorderGradient)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Subtotal", style = NotaTheme.typography.body, color = TextGray)
                        Text("Rp ${formatCurrency(subtotal)}", style = NotaTheme.typography.body, color = Color.White)
                    }
                    if (discVal > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Diskon", style = NotaTheme.typography.body, color = TextGray)
                            Text("- Rp ${formatCurrency(discVal)}", style = NotaTheme.typography.body, color = Color.White)
                        }
                    }
                    if (shipVal > 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ongkos Kirim", style = NotaTheme.typography.body, color = TextGray)
                            Text("+ Rp ${formatCurrency(shipVal)}", style = NotaTheme.typography.body, color = Color.White)
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = ProBorder)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Total Tagihan", style = NotaTheme.typography.heading, color = Color.White)
                        Text("Rp ${formatCurrency(grandTotal)}", style = NotaTheme.typography.title.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = AccentEmerald)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Pinned Bottom Bar inside Floating Window
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ProCardSurface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, com.ekofebri.nota.ui.theme.CardBorderGradient),
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = Color(0xFF7DE3FF), modifier = Modifier.size(15.dp))
                        Text(
                            "TOTAL (${items.size} Item)",
                            style = NotaTheme.typography.label.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                            color = TextGray
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        "Rp ${formatCurrency(grandTotal)}",
                        style = NotaTheme.typography.title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        color = AccentEmerald
                    )
                }

                Button(
                    onClick = saveNotaAction,
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("save_nota_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isSaving) "Menyimpan..." else "Simpan Nota",
                        style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                    )
                }
            }
        }
    }
}

private data class CustomerProductAggregator(
    var displayName: String,
    var lastUnit: String,
    var lastPrice: String,
    var purchaseCount: Int,
    var lastRecencyScore: Long
)

private class CustomerProductHistoryIndex(
    private val entriesByKey: Map<String, Pair<String, List<CustomerProductSuggestion>>>
) {
    private val normalizedKeys = entriesByKey.keys.toList()

    fun resolve(customerName: String): Pair<String, List<CustomerProductSuggestion>>? {
        val query = customerName.trim()
        if (query.isEmpty() || entriesByKey.isEmpty()) return null
        val lowerQuery = query.lowercase()

        // 1. Kecocokan persis O(1)
        entriesByKey[lowerQuery]?.let { return it }

        // 2. Kecocokan parsial bila query >= 2 huruf dan hanya cocok dengan tepat 1 nama pelanggan
        if (lowerQuery.length >= 2) {
            var matchedKey: String? = null
            for (key in normalizedKeys) {
                if (key.contains(lowerQuery)) {
                    if (matchedKey != null) {
                        return null
                    }
                    matchedKey = key
                }
            }
            if (matchedKey != null) {
                return entriesByKey[matchedKey]
            }
        }
        return null
    }
}

private fun buildCustomerProductHistoryIndex(
    savedNotas: List<Nota>,
    masterProducts: List<Product>
): CustomerProductHistoryIndex {
    if (savedNotas.isEmpty()) return CustomerProductHistoryIndex(emptyMap())

    val masterByKey = masterProducts.associateBy { it.name.trim().lowercase() }
    val totalCount = savedNotas.size

    val displayNames = HashMap<String, String>()
    val aggregatedByCustomer = HashMap<String, LinkedHashMap<String, CustomerProductAggregator>>()

    savedNotas.forEachIndexed { listIndex, nota ->
        val rawCustomer = nota.customerName.trim()
        if (rawCustomer.isEmpty()) return@forEachIndexed
        val customerKey = rawCustomer.lowercase()
        displayNames.putIfAbsent(customerKey, rawCustomer)

        val aggregated = aggregatedByCustomer.getOrPut(customerKey) { LinkedHashMap() }
        val orderRank = (totalCount - listIndex).coerceAtLeast(0).toLong()
        val parsedDay = (NotaDateUtils.parseDateStringToMillis(nota.date) ?: 0L) / 86_400_000L
        val recencyScore = parsedDay * 100_000L + orderRank
        val seenInThisNota = HashSet<String>()

        nota.items.forEach { item ->
            val cleanName = item.name.trim()
            if (cleanName.isEmpty()) return@forEach
            val key = cleanName.lowercase()
            val cleanPrice = item.price.trim().takeIf { (it.toLongOrNull() ?: 0L) > 0L } ?: ""
            val cleanUnit = item.unit.trim()

            val existing = aggregated[key]
            if (existing == null) {
                seenInThisNota.add(key)
                aggregated[key] = CustomerProductAggregator(
                    displayName = cleanName,
                    lastUnit = cleanUnit,
                    lastPrice = cleanPrice,
                    purchaseCount = 1,
                    lastRecencyScore = recencyScore
                )
            } else {
                if (seenInThisNota.add(key)) {
                    existing.purchaseCount += 1
                }
                if (recencyScore > existing.lastRecencyScore) {
                    existing.lastRecencyScore = recencyScore
                    existing.displayName = cleanName
                    if (cleanPrice.isNotEmpty()) existing.lastPrice = cleanPrice
                    if (cleanUnit.isNotEmpty()) existing.lastUnit = cleanUnit
                } else {
                    if (existing.lastPrice.isEmpty() && cleanPrice.isNotEmpty()) {
                        existing.lastPrice = cleanPrice
                    }
                    if (existing.lastUnit.isEmpty() && cleanUnit.isNotEmpty()) {
                        existing.lastUnit = cleanUnit
                    }
                }
            }
        }
    }

    val indexMap = HashMap<String, Pair<String, List<CustomerProductSuggestion>>>(aggregatedByCustomer.size)
    aggregatedByCustomer.forEach { (customerKey, aggregated) ->
        if (aggregated.isEmpty()) return@forEach
        val sortedSuggestions = aggregated.entries.map { (key, agg) ->
            val fallbackMaster = masterByKey[key]
            val resolvedPrice = agg.lastPrice.ifEmpty {
                fallbackMaster?.price?.takeIf { it > 0L }?.toString() ?: ""
            }
            val resolvedUnit = agg.lastUnit.ifEmpty {
                fallbackMaster?.unit?.ifBlank { "Pack" } ?: "Pack"
            }
            CustomerProductSuggestion(
                name = agg.displayName,
                unit = resolvedUnit,
                price = resolvedPrice,
                purchaseCount = agg.purchaseCount,
                lastRecencyScore = agg.lastRecencyScore
            )
        }.sortedWith(
            compareByDescending<CustomerProductSuggestion> { it.purchaseCount }
                .thenByDescending { it.lastRecencyScore }
        )
        val display = displayNames[customerKey] ?: customerKey
        indexMap[customerKey] = display to sortedSuggestions
    }

    return CustomerProductHistoryIndex(indexMap)
}
