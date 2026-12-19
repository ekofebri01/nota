package com.ekofebri.nota.ui.components

import android.widget.Toast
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.key
import coil.compose.AsyncImage
import com.ekofebri.nota.models.BusinessProfile
import com.ekofebri.nota.models.Customer
import com.ekofebri.nota.models.Nota
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.models.Product
import com.ekofebri.nota.ui.screens.AboutAppPageContent
import com.ekofebri.nota.ui.screens.BackupRestorePageContent
import com.ekofebri.nota.ui.screens.BusinessProfilePageContent
import com.ekofebri.nota.ui.screens.CustomerFormBody
import com.ekofebri.nota.ui.screens.CustomerMasterScreen
import com.ekofebri.nota.ui.screens.ProductFormBody
import com.ekofebri.nota.ui.screens.ProductMasterScreen
import com.ekofebri.nota.ui.screens.calculateSubtotal
import com.ekofebri.nota.ui.screens.parseNotaToCalendar
import com.ekofebri.nota.ui.theme.AccentAmber
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentCyan
import com.ekofebri.nota.ui.theme.AccentCyanSoft
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentPurple
import com.ekofebri.nota.ui.theme.CardBorderGradient
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.ekofebri.nota.utils.FontManager
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

/**
 * Header bersih untuk setiap sub-lembar notebook tanpa label nomor halaman,
 * dilengkapi tombol Kembali, judul lembar, dan tombol tutup.
 */
@Composable
fun NotebookPageHeader(
    title: String,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ProCardSurface.copy(alpha = 0.65f))
                .padding(start = 6.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Tombol Kembali (minimum 48dp touch target)
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack)
                    .testTag("notebook_back_button")
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = AccentBlue.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.42f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = AccentCyanSoft,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "Kembali",
                    style = NotaTheme.typography.label.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = AccentCyanSoft
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("notebook_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup buku menu",
                    tint = TextGray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Judul lembar di atas garis catatan
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = NotaTheme.typography.heading.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))
    }
}

/**
 * Menu Utama Buku Catatan Spiral (bebas duplikasi, tanpa label nomor halaman).
 */
@Composable
fun NotebookMainMenuPage(
    businessProfile: BusinessProfile,
    currentVersion: String,
    notas: List<Nota>,
    products: List<Product>,
    customers: List<Customer>,
    quickNotificationEnabled: Boolean,
    onQuickNotificationToggle: () -> Unit,
    onCustomersClicked: () -> Unit,
    onProductsClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Header identitas toko
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ProCardSurface.copy(alpha = 0.55f))
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AccentBlue.copy(alpha = 0.22f),
                    border = BorderStroke(1.2.dp, AccentBlue.copy(alpha = 0.5f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    if (businessProfile.logoUri != null) {
                        AsyncImage(
                            model = businessProfile.logoUri,
                            contentDescription = "Logo Toko",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = AccentCyanSoft,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = businessProfile.name.ifEmpty { "Nota Kasir" },
                        style = NotaTheme.typography.heading.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Versi $currentVersion • Pro Edition",
                        style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                        color = AccentCyanSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("notebook_main_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup panel menu",
                    tint = TextGray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = ProBorder.copy(alpha = 0.7f))

        // Daftar menu di atas kertas bergaris
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "DAFTAR MENU",
                style = NotaTheme.typography.label.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp
                ),
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // 1. Notifikasi Pintas (satu-satunya lokasi)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onQuickNotificationToggle)
                    .testTag("drawer_quick_notification_item"),
                shape = RoundedCornerShape(14.dp),
                color = ProCardSurface.copy(alpha = 0.88f),
                border = BorderStroke(
                    1.dp,
                    if (quickNotificationEnabled) AccentEmerald.copy(alpha = 0.5f) else ProBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (quickNotificationEnabled) AccentEmerald.copy(alpha = 0.16f) else AccentBlue.copy(alpha = 0.15f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (quickNotificationEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                contentDescription = "Notifikasi Pintas",
                                tint = if (quickNotificationEnabled) AccentEmerald else AccentCyanSoft,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notifikasi Pintas",
                            style = NotaTheme.typography.body.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (quickNotificationEnabled) "Aktif di prioritas atas (senyap)" else "Pintasan cepat buat nota",
                            style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                            color = if (quickNotificationEnabled) AccentEmerald else TextGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = quickNotificationEnabled,
                        onCheckedChange = { onQuickNotificationToggle() },
                        modifier = Modifier.testTag("drawer_quick_notification_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = AccentEmerald,
                            uncheckedThumbColor = TextGray,
                            uncheckedTrackColor = ProBackground,
                            uncheckedBorderColor = ProBorder
                        )
                    )
                }
            }

            // 2. Database Pelanggan (satu-satunya lokasi, 3D balik halaman notebook)
            NotebookNavRowCard(
                icon = Icons.Default.People,
                accentColor = AccentCyan,
                title = "Database Pelanggan",
                subtitle = "Kelola data & alamat pelanggan",
                onClick = onCustomersClicked,
                testTag = "drawer_customers_item"
            )

            // 3. Master Produk & Harga (satu-satunya lokasi, 3D balik halaman notebook)
            NotebookNavRowCard(
                icon = Icons.Default.Inventory2,
                accentColor = AccentPurple,
                title = "Master Produk & Harga",
                subtitle = "Daftar barang, kategori, & satuan",
                onClick = onProductsClicked,
                testTag = "drawer_products_item"
            )

            Spacer(modifier = Modifier.height(2.dp))

            // 4. Pengaturan Aplikasi (3D balik halaman notebook)
            NotebookNavRowCard(
                icon = Icons.Default.Settings,
                accentColor = AccentBlue,
                title = "Pengaturan Aplikasi",
                subtitle = "Profil toko, kategori otomatis, cadangan & tema",
                highlighted = true,
                onClick = onSettingsClicked,
                testTag = "drawer_settings_item"
            )

            Spacer(modifier = Modifier.height(2.dp))

            NotebookTodayAndTotalsCard(
                notas = notas,
                products = products,
                customers = customers
            )
        }
    }
}

/**
 * Lembar Database Pelanggan langsung di dalam notebook (efek 3D balik halaman).
 */
@Composable
fun NotebookCustomersPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenCustomerEditor: (Customer?) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.CUSTOMERS.title,
            onBack = onBack,
            onClose = onClose
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CustomerMasterScreen(
                visible = true,
                viewModel = viewModel,
                onDismiss = onBack,
                embeddedInNotebook = true,
                onOpenCustomerEditor = onOpenCustomerEditor
            )
        }
    }
}

/**
 * Lembar Edit / Tambah Pelanggan langsung di dalam notebook (efek 3D balik halaman).
 */
@Composable
fun NotebookCustomerEditorPage(
    viewModel: NotaViewModel,
    customerToEdit: Customer?,
    sessionKey: Int,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = if (customerToEdit != null) "Edit Pelanggan" else "Tambah Pelanggan Baru",
            onBack = onBack,
            onClose = onClose
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key(sessionKey, customerToEdit?.id) {
                CustomerFormBody(
                    initialCustomer = customerToEdit,
                    embeddedInNotebook = true,
                    onDismiss = onBack,
                    onSave = { savedCustomer ->
                        val isEditing = customerToEdit != null
                        viewModel.saveCustomer(savedCustomer) { success, message ->
                            Toast.makeText(
                                context,
                                if (success) {
                                    if (isEditing) "Pelanggan berhasil diperbarui" else "Pelanggan berhasil ditambahkan"
                                } else {
                                    message
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                            if (success) {
                                onBack()
                            }
                        }
                    }
                )
            }
        }
    }
}

/**
 * Lembar Master Produk & Harga langsung di dalam notebook (efek 3D balik halaman).
 */
@Composable
fun NotebookProductsPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenProductEditor: (Product?) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.PRODUCTS.title,
            onBack = onBack,
            onClose = onClose
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            ProductMasterScreen(
                visible = true,
                viewModel = viewModel,
                onDismiss = onBack,
                embeddedInNotebook = true,
                onOpenProductEditor = onOpenProductEditor
            )
        }
    }
}

/**
 * Lembar Edit / Tambah Produk langsung di dalam notebook (efek 3D balik halaman).
 */
@Composable
fun NotebookProductEditorPage(
    viewModel: NotaViewModel,
    productToEdit: Product?,
    sessionKey: Int,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val products by viewModel.products.collectAsState()
    val existingCategories = remember(products) {
        products.map { it.category.trim() }.filter { it.isNotBlank() }.distinct().sorted()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = if (productToEdit != null) "Edit Produk" else "Tambah Produk Baru",
            onBack = onBack,
            onClose = onClose
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            key(sessionKey, productToEdit?.id) {
                ProductFormBody(
                    initialProduct = productToEdit,
                    existingCategories = existingCategories,
                    embeddedInNotebook = true,
                    onDismiss = onBack,
                    onSave = { updatedProduct ->
                        val isEditing = productToEdit != null
                        viewModel.saveProduct(updatedProduct) { success, message ->
                            Toast.makeText(
                                context,
                                if (success) {
                                    if (isEditing) "Produk berhasil diperbarui" else "Produk berhasil ditambahkan"
                                } else {
                                    message
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                            if (success) {
                                onBack()
                            }
                        }
                    }
                )
            }
        }
    }
}

/**
 * Indeks Pengaturan Aplikasi (bebas duplikasi — Kategori Nota & Aturan langsung di sini).
 */
@Composable
fun NotebookSettingsIndexPage(
    viewModel: NotaViewModel,
    businessProfile: BusinessProfile,
    hasUpdate: Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenPage: (NotebookPage) -> Unit
) {
    val categoryRules by viewModel.categoryRules.collectAsState()
    val defaultDateFilter by viewModel.defaultDateFilter.collectAsState()
    val selectedFontId by viewModel.selectedFontId.collectAsState()
    val downloadedFonts by viewModel.downloadedFonts.collectAsState()
    val notas by viewModel.notas.collectAsState()
    val products by viewModel.products.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val activeFontName = remember(selectedFontId, downloadedFonts) {
        FontManager.getFontDisplayName(selectedFontId, downloadedFonts)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.SETTINGS_INDEX.title,
            onBack = onBack,
            onClose = onClose
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Kartu Profil Bisnis -> 3D balik ke lembar Profil Bisnis
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("notebook_settings_business_profile")
                    .clickable { onOpenPage(NotebookPage.BUSINESS_PROFILE) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ProCardSurface),
                border = BorderStroke(1.dp, CardBorderGradient)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (businessProfile.logoUri != null) {
                        Surface(
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp),
                            border = BorderStroke(1.5.dp, AccentBlue)
                        ) {
                            AsyncImage(
                                model = businessProfile.logoUri,
                                contentDescription = "Logo Bisnis",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                    } else {
                        Surface(
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp),
                            color = AccentBlue.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.4f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Storefront,
                                    contentDescription = "Profil Bisnis",
                                    tint = AccentCyanSoft,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PROFIL BISNIS",
                            style = NotaTheme.typography.label.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = AccentCyanSoft
                        )
                        Text(
                            text = businessProfile.name.ifEmpty { "Atur Profil Bisnis / Toko" },
                            style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 14.5.sp),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = businessProfile.address.ifEmpty { "Logo, kontak, bank & QRIS" },
                            style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                            color = TextGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Buka Profil Bisnis",
                        tint = AccentCyanSoft,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = "PENGATURAN",
                style = NotaTheme.typography.label.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )

            // Kategori Nota Otomatis langsung di halaman Pengaturan (efek 3D balik halaman)
            NotebookNavRowCard(
                icon = Icons.Default.Category,
                accentColor = AccentCyan,
                title = "Kategori Nota Otomatis",
                subtitle = "Otomatis murni dari kata pertama nama barang",
                onClick = { onOpenPage(NotebookPage.CATEGORY_RULES) },
                testTag = "notebook_settings_category_rules"
            )

            NotebookNavRowCard(
                icon = Icons.Default.TextFields,
                accentColor = AccentPurple,
                title = "Tampilan & Gaya",
                subtitle = "$defaultDateFilter • Font: $activeFontName",
                onClick = { onOpenPage(NotebookPage.DISPLAY_STYLE) },
                testTag = "notebook_settings_display_style"
            )

            NotebookNavRowCard(
                icon = Icons.Default.CloudUpload,
                accentColor = AccentEmerald,
                title = "Data & Cadangan",
                subtitle = "Auto-backup ZIP, JSON & pulihkan",
                onClick = { onOpenPage(NotebookPage.DATA_BACKUP) },
                testTag = "notebook_settings_data_backup"
            )

            NotebookNavRowCard(
                icon = Icons.Default.Settings,
                accentColor = AccentBlue,
                title = "Perangkat & Aplikasi",
                subtitle = "Printer thermal, pembaruan & info v${viewModel.currentAppVersion}",
                trailingBadge = if (hasUpdate) "Update" else null,
                onClick = { onOpenPage(NotebookPage.DEVICE_APP) },
                testTag = "notebook_settings_device_app"
            )

            Spacer(modifier = Modifier.height(2.dp))

            NotebookTodayAndTotalsCard(
                notas = notas,
                products = products,
                customers = customers
            )
        }
    }
}

/**
 * Lembar Profil Bisnis di dalam notebook.
 */
@Composable
fun NotebookBusinessProfilePage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.BUSINESS_PROFILE.title,
            onBack = onBack,
            onClose = onClose
        )
        BusinessProfilePageContent(
            viewModel = viewModel,
            onSaved = onBack,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        )
    }
}

/**
 * Lembar Kategori Nota & Aturan Otomatis di dalam notebook (efek 3D balik halaman).
 */
@Composable
fun NotebookCategoryRulesPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.CATEGORY_RULES.title,
            onBack = onBack,
            onClose = onClose
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            CategoryRulesSheet(
                visible = true,
                viewModel = viewModel,
                onDismiss = onBack,
                embeddedInNotebook = true
            )
        }
    }
}

/**
 * Lembar Tampilan & Gaya di dalam notebook.
 */
@Composable
fun NotebookDisplayStylePage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenFontPicker: () -> Unit
) {
    val context = LocalContext.current
    val defaultDateFilter by viewModel.defaultDateFilter.collectAsState()
    val selectedFontId by viewModel.selectedFontId.collectAsState()
    val downloadedFonts by viewModel.downloadedFonts.collectAsState()
    val activeFontName = remember(selectedFontId, downloadedFonts) {
        FontManager.getFontDisplayName(selectedFontId, downloadedFonts)
    }
    val viewOptions = listOf("Harian", "Bulanan", "Tahunan", "All Time")

    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.DISPLAY_STYLE.title,
            onBack = onBack,
            onClose = onClose
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AccentBlue.copy(alpha = 0.16f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = AccentCyanSoft,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Default Tampilan Riwayat",
                                style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                                color = Color.White
                            )
                            Text(
                                text = when (defaultDateFilter) {
                                    "Harian" -> "Tampilkan nota Hari Ini saat dibuka"
                                    "Bulanan" -> "Tampilkan nota Bulan Ini saat dibuka"
                                    "Tahunan" -> "Tampilkan nota Tahun Ini saat dibuka"
                                    else -> "Tampilkan Semua Riwayat (All Time)"
                                },
                                style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                color = TextGray
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        viewOptions.forEach { option ->
                            val isSelected = defaultDateFilter == option
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        viewModel.setDefaultDateFilter(option)
                                        Toast.makeText(context, "Default tampilan diatur ke: $option", Toast.LENGTH_SHORT).show()
                                    }
                                    .testTag("notebook_default_view_${option.lowercase().replace(" ", "_")}"),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) AccentBlue else ProCardSurfaceLight,
                                border = BorderStroke(1.dp, if (isSelected) AccentBlue else ProBorder)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = option,
                                        style = NotaTheme.typography.body.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 12.sp
                                        ),
                                        color = if (isSelected) Color.White else TextGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            NotebookNavRowCard(
                icon = Icons.Default.TextFields,
                accentColor = AccentPurple,
                title = "Gaya Font Aplikasi",
                subtitle = "Aktif: $activeFontName • Pilih preset atau unduh font",
                onClick = onOpenFontPicker,
                testTag = "notebook_display_font_picker"
            )
        }
    }
}

/**
 * Lembar Gaya Font Aplikasi langsung di dalam notebook (efek 3D balik halaman).
 */
@Composable
fun NotebookFontSelectorPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.FONT_SELECTOR.title,
            onBack = onBack,
            onClose = onClose
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            FontSelectorSheet(
                visible = true,
                viewModel = viewModel,
                onDismiss = onBack,
                embeddedInNotebook = true
            )
        }
    }
}

/**
 * Lembar Data & Cadangan di dalam notebook.
 */
@Composable
fun NotebookBackupRestorePage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.DATA_BACKUP.title,
            onBack = onBack,
            onClose = onClose
        )
        BackupRestorePageContent(
            viewModel = viewModel,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

/**
 * Lembar Perangkat & Aplikasi di dalam notebook (tanpa duplikasi Notifikasi Pintas).
 */
@Composable
fun NotebookDeviceAppPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsState()
    val updateInfo by viewModel.updateInfo.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.DEVICE_APP.title,
            onBack = onBack,
            onClose = onClose
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NotebookNavRowCard(
                icon = Icons.Default.Bluetooth,
                accentColor = AccentCyan,
                title = "Printer Thermal Bluetooth",
                subtitle = "Hubungkan printer kasir 58mm / 80mm",
                onClick = {
                    Toast.makeText(viewModel.getApplication(), "Mencari printer thermal bluetooth...", Toast.LENGTH_SHORT).show()
                },
                testTag = "notebook_device_printer"
            )

            // Satu-satunya lokasi tombol cek pembaruan aplikasi
            NotebookNavRowCard(
                icon = Icons.Default.SystemUpdate,
                accentColor = AccentEmerald,
                title = "Pembaruan Aplikasi (GitHub)",
                subtitle = when {
                    isCheckingUpdate -> "Sedang memeriksa pembaruan..."
                    updateInfo?.hasUpdate == true -> "Versi baru ${updateInfo?.latestVersion} tersedia!"
                    else -> "Versi ${viewModel.currentAppVersion} • Periksa rilis terbaru"
                },
                trailingBadge = if (updateInfo?.hasUpdate == true) "Baru" else null,
                onClick = {
                    viewModel.checkForUpdates(manual = true) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                testTag = "notebook_device_update"
            )

            NotebookNavRowCard(
                icon = Icons.Default.Info,
                accentColor = AccentBlue,
                title = "Tentang & Catatan Pembaruan",
                subtitle = "Versi ${viewModel.currentAppVersion} Pro • What's New",
                onClick = onOpenAbout,
                testTag = "notebook_device_about"
            )
        }
    }
}

/**
 * Lembar Tentang Aplikasi & Catatan Pembaruan di dalam notebook.
 */
@Composable
fun NotebookAboutPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.ABOUT_APP.title,
            onBack = onBack,
            onClose = onClose
        )
        AboutAppPageContent(
            viewModel = viewModel,
            showCloseButton = false,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun NotebookNavRowCard(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    trailingBadge: String? = null,
    highlighted: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) ProCardSurfaceLight.copy(alpha = 0.92f) else ProCardSurface.copy(alpha = 0.88f),
        border = BorderStroke(
            width = 1.dp,
            color = if (highlighted) AccentBlue.copy(alpha = 0.6f) else ProBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accentColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = NotaTheme.typography.body.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!trailingBadge.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AccentAmber.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = trailingBadge,
                        style = NotaTheme.typography.label.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                        color = AccentAmber,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Buka $title",
                tint = if (highlighted) AccentCyanSoft else TextMuted,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
internal fun NotebookPanelFooter(
    currentVersion: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ProCardSurface.copy(alpha = 0.72f))
            .testTag("notebook_panel_footer")
    ) {
        HorizontalDivider(color = ProBorder.copy(alpha = 0.65f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Nota Kasir Pro",
                    style = NotaTheme.typography.label.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color.White,
                    maxLines = 1
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AccentBlue.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AccentBlue.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "v$currentVersion",
                        style = NotaTheme.typography.label.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AccentCyanSoft,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp),
                        maxLines = 1
                    )
                }
            }

            Text(
                text = "100% Offline",
                style = NotaTheme.typography.label.copy(fontSize = 10.sp),
                color = TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NotebookTodayAndTotalsCard(
    notas: List<Nota>,
    products: List<Product>,
    customers: List<Customer>
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale("id", "ID")) }
    val todaySummary = remember(notas) {
        val now = Calendar.getInstance()
        val todayYear = now.get(Calendar.YEAR)
        val todayDay = now.get(Calendar.DAY_OF_YEAR)
        var todayOmzet = 0L
        var todayTagihan = 0L
        var todayCount = 0

        notas.forEach { nota ->
            val cal = parseNotaToCalendar(nota.date, nota.id)
            if (cal != null &&
                cal.get(Calendar.YEAR) == todayYear &&
                cal.get(Calendar.DAY_OF_YEAR) == todayDay
            ) {
                todayCount++
                val sub = nota.calculateSubtotal()
                when {
                    nota.status.equals("Lunas", ignoreCase = true) -> todayOmzet += sub
                    nota.status.equals("Tagihan", ignoreCase = true) ||
                        nota.status.equals("Piutang", ignoreCase = true) -> todayTagihan += sub
                }
            }
        }
        Triple(todayOmzet, todayTagihan, todayCount)
    }

    val omzetHariIni = todaySummary.first
    val tagihanHariIni = todaySummary.second
    val notaHariIni = todaySummary.third

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notebook_today_totals_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ProCardSurface.copy(alpha = 0.88f)),
        border = BorderStroke(1.dp, CardBorderGradient)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "RINGKASAN HARI INI",
                    style = NotaTheme.typography.label.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp
                    ),
                    color = TextMuted
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = AccentCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "$notaHariIni Nota Hari Ini",
                        style = NotaTheme.typography.label.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = AccentCyanSoft,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    color = AccentEmerald.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Omzet Lunas",
                            style = NotaTheme.typography.label.copy(fontSize = 10.sp),
                            color = TextGray,
                            maxLines = 1
                        )
                        Text(
                            text = "Rp ${formatter.format(omzetHariIni)}",
                            style = NotaTheme.typography.body.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AccentEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    color = AccentAmber.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Tagihan Hari Ini",
                            style = NotaTheme.typography.label.copy(fontSize = 10.sp),
                            color = TextGray,
                            maxLines = 1
                        )
                        Text(
                            text = "Rp ${formatter.format(tagihanHariIni)}",
                            style = NotaTheme.typography.body.copy(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AccentAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = ProBorder.copy(alpha = 0.55f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NotebookTotalStatChip(
                    label = "Total Nota",
                    value = notas.size.toString(),
                    accent = Color.White,
                    modifier = Modifier.weight(1f)
                )
                NotebookTotalStatChip(
                    label = "Produk",
                    value = products.size.toString(),
                    accent = AccentPurple,
                    modifier = Modifier.weight(1f)
                )
                NotebookTotalStatChip(
                    label = "Pelanggan",
                    value = customers.size.toString(),
                    accent = AccentCyanSoft,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun NotebookTotalStatChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ProCardSurfaceLight.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, ProBorder.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = value,
                style = NotaTheme.typography.body.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = NotaTheme.typography.label.copy(fontSize = 9.5.sp),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

