package com.ekofebri.nota.ui.components

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import coil.compose.AsyncImage
import com.ekofebri.nota.models.BusinessProfile
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.service.NotificationActionService
import com.ekofebri.nota.ui.screens.AboutAppPageContent
import com.ekofebri.nota.ui.screens.BackupRestorePageContent
import com.ekofebri.nota.ui.screens.BusinessProfilePageContent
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

/**
 * Header halaman notebook untuk Halaman 2 ke atas dengan tombol Kembali yang jelas,
 * judul halaman, nomor halaman, dan tombol tutup.
 */
@Composable
fun NotebookPageHeader(
    title: String,
    pageLabel: String,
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
                            contentDescription = "Kembali ke halaman sebelumnya",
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ProCardSurfaceLight,
                    border = BorderStroke(1.dp, ProBorder)
                ) {
                    Text(
                        text = pageLabel,
                        style = NotaTheme.typography.label.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = TextGray,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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
        }

        // Sub-header Judul Halaman di atas garis catatan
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
 * HALAMAN 1: Menu Utama / Daftar Isi Buku Catatan Spiral.
 */
@Composable
fun NotebookMainMenuPage(
    businessProfile: BusinessProfile,
    currentVersion: String,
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAFTAR MENU",
                    style = NotaTheme.typography.label.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = TextMuted
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ProCardSurfaceLight,
                    border = BorderStroke(1.dp, ProBorder)
                ) {
                    Text(
                        text = "Hal. 1",
                        style = NotaTheme.typography.label.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                        color = TextGray,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // 1. Notifikasi Pintas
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
                            text = if (quickNotificationEnabled) "Aktif di bar status" else "Pintasan cepat buat nota",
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

            // 2. Database Pelanggan
            NotebookNavRowCard(
                icon = Icons.Default.People,
                accentColor = AccentCyan,
                title = "Database Pelanggan",
                subtitle = "Kelola data & alamat pelanggan",
                onClick = onCustomersClicked,
                testTag = "drawer_customers_item"
            )

            // 3. Master Produk & Harga
            NotebookNavRowCard(
                icon = Icons.Default.Inventory2,
                accentColor = AccentPurple,
                title = "Master Produk & Harga",
                subtitle = "Daftar barang, kategori, & satuan",
                onClick = onProductsClicked,
                testTag = "drawer_products_item"
            )

            Spacer(modifier = Modifier.height(2.dp))

            // 4. Pengaturan Aplikasi (Membalik halaman 3D ke Hal. 2!)
            NotebookNavRowCard(
                icon = Icons.Default.Settings,
                accentColor = AccentBlue,
                title = "Pengaturan Aplikasi",
                subtitle = "Profil toko, QRIS, cadangan & tema",
                trailingBadge = "Hal. 2",
                highlighted = true,
                onClick = onSettingsClicked,
                testTag = "drawer_settings_item"
            )
        }

        // Catatan kaki notebook
        HorizontalDivider(color = ProBorder.copy(alpha = 0.5f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Ketuk Pengaturan untuk membalik halaman",
                style = NotaTheme.typography.label.copy(fontSize = 10.5.sp),
                color = TextMuted
            )
        }
    }
}

/**
 * HALAMAN 2: Indeks Pengaturan Aplikasi.
 * Memilih salah satu menu membalik halaman secara 3D ke halaman detailnya.
 */
@Composable
fun NotebookSettingsIndexPage(
    viewModel: NotaViewModel,
    businessProfile: BusinessProfile,
    quickNotificationEnabled: Boolean,
    hasUpdate: Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenPage: (NotebookPage) -> Unit
) {
    val categoryRules by viewModel.categoryRules.collectAsState()
    val defaultDateFilter by viewModel.defaultDateFilter.collectAsState()
    val selectedFontId by viewModel.selectedFontId.collectAsState()
    val downloadedFonts by viewModel.downloadedFonts.collectAsState()
    val activeFontName = remember(selectedFontId, downloadedFonts) {
        FontManager.getFontDisplayName(selectedFontId, downloadedFonts)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = "Pengaturan Aplikasi",
            pageLabel = NotebookPage.SETTINGS_INDEX.pageLabel,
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
            // Kartu Hero Profil Bisnis -> 3D flip ke halaman Profil Bisnis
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
                text = "KATEGORI PENGATURAN",
                style = NotaTheme.typography.label.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = TextMuted,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )

            NotebookNavRowCard(
                icon = Icons.Default.Inventory2,
                accentColor = AccentCyan,
                title = "Database & Katalog",
                subtitle = "Produk, pelanggan & ${categoryRules.size} aturan",
                onClick = { onOpenPage(NotebookPage.DATABASE_CATALOG) },
                testTag = "notebook_settings_database_catalog"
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
                subtitle = "Notif ${if (quickNotificationEnabled) "Aktif" else "Nonaktif"} • v${viewModel.currentAppVersion}",
                trailingBadge = if (hasUpdate) "Update" else null,
                onClick = { onOpenPage(NotebookPage.DEVICE_APP) },
                testTag = "notebook_settings_device_app"
            )

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Nota Kasir Pro • v${viewModel.currentAppVersion}",
                    style = NotaTheme.typography.label.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = TextGray
                )
                Text(
                    text = "100% Penyimpanan Lokal Offline",
                    style = NotaTheme.typography.label.copy(fontSize = 10.sp),
                    color = TextMuted
                )
            }
        }
    }
}

/**
 * HALAMAN 3A: Profil Bisnis di dalam halaman notebook.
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
            pageLabel = NotebookPage.BUSINESS_PROFILE.pageLabel,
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
 * HALAMAN 3B: Database & Katalog di dalam halaman notebook.
 */
@Composable
fun NotebookDatabaseCatalogPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenCategoryRules: () -> Unit
) {
    val categoryRules by viewModel.categoryRules.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.DATABASE_CATALOG.title,
            pageLabel = NotebookPage.DATABASE_CATALOG.pageLabel,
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
                icon = Icons.Default.Inventory2,
                accentColor = AccentCyan,
                title = "Database & Master Produk",
                subtitle = "Daftar barang, kategori, SKU & harga standar",
                onClick = onOpenProducts,
                testTag = "notebook_catalog_products"
            )
            NotebookNavRowCard(
                icon = Icons.Default.People,
                accentColor = AccentBlue,
                title = "Database Kontak Pelanggan",
                subtitle = "Kelola kontak, nomor HP & alamat tersimpan",
                onClick = onOpenCustomers,
                testTag = "notebook_catalog_customers"
            )
            NotebookNavRowCard(
                icon = Icons.Default.Category,
                accentColor = AccentPurple,
                title = "Kategori Nota & Aturan Otomatis",
                subtitle = "${categoryRules.size} aturan aktif • Kata kunci & terapkan nota lama",
                onClick = onOpenCategoryRules,
                testTag = "notebook_catalog_category_rules"
            )
        }
    }
}

/**
 * HALAMAN 3C: Tampilan & Gaya di dalam halaman notebook.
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
            pageLabel = NotebookPage.DISPLAY_STYLE.pageLabel,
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
 * HALAMAN 3D: Data & Cadangan di dalam halaman notebook.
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
            pageLabel = NotebookPage.DATA_BACKUP.pageLabel,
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
 * HALAMAN 3E: Perangkat & Aplikasi di dalam halaman notebook.
 */
@Composable
fun NotebookDeviceAppPage(
    viewModel: NotaViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val quickNotifEnabled by viewModel.quickNotificationEnabled.collectAsState()
    val isCheckingUpdate by viewModel.isCheckingUpdate.collectAsState()
    val updateInfo by viewModel.updateInfo.collectAsState()

    val quickNotifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setQuickNotificationEnabled(true)
            Toast.makeText(context, "Notifikasi Pintas aktif di bar notifikasi", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.setQuickNotificationEnabled(false)
            Toast.makeText(context, "Izin notifikasi diperlukan untuk Notifikasi Pintas", Toast.LENGTH_SHORT).show()
        }
    }

    val toggleQuickNotif: (Boolean) -> Unit = { enable ->
        if (!enable) {
            viewModel.setQuickNotificationEnabled(false)
            Toast.makeText(context, "Notifikasi Pintas dimatikan", Toast.LENGTH_SHORT).show()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationActionService.hasNotificationPermission(context)
        ) {
            quickNotifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setQuickNotificationEnabled(true)
            Toast.makeText(context, "Notifikasi Pintas aktif di bar notifikasi", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NotebookPageHeader(
            title = NotebookPage.DEVICE_APP.title,
            pageLabel = NotebookPage.DEVICE_APP.pageLabel,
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
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { toggleQuickNotif(!quickNotifEnabled) }
                    .testTag("notebook_device_quick_notif"),
                shape = RoundedCornerShape(14.dp),
                color = ProCardSurface,
                border = BorderStroke(
                    1.dp,
                    if (quickNotifEnabled) AccentEmerald.copy(alpha = 0.55f) else ProBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (quickNotifEnabled) AccentEmerald.copy(alpha = 0.18f) else AccentBlue.copy(alpha = 0.15f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (quickNotifEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                contentDescription = "Notifikasi Pintas",
                                tint = if (quickNotifEnabled) AccentEmerald else AccentCyanSoft,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Notifikasi Pintas",
                            style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp),
                            color = Color.White
                        )
                        Text(
                            text = if (quickNotifEnabled) "Aktif • Pintasan cepat di bar status" else "Pintasan cepat nota di bar notifikasi",
                            style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                            color = if (quickNotifEnabled) AccentEmerald else TextGray
                        )
                    }
                    Switch(
                        checked = quickNotifEnabled,
                        onCheckedChange = toggleQuickNotif,
                        modifier = Modifier.testTag("notebook_device_quick_notif_switch"),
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
                trailingBadge = "Hal. 4",
                onClick = onOpenAbout,
                testTag = "notebook_device_about"
            )
        }
    }
}

/**
 * HALAMAN 4: Tentang Aplikasi & Catatan Pembaruan di dalam halaman notebook.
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
            pageLabel = NotebookPage.ABOUT_APP.pageLabel,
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
                    color = if (trailingBadge == "Update" || trailingBadge == "Baru") AccentAmber.copy(alpha = 0.2f) else AccentBlue.copy(alpha = 0.2f),
                    border = BorderStroke(
                        1.dp,
                        if (trailingBadge == "Update" || trailingBadge == "Baru") AccentAmber.copy(alpha = 0.55f) else AccentBlue.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = trailingBadge,
                        style = NotaTheme.typography.label.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                        color = if (trailingBadge == "Update" || trailingBadge == "Baru") AccentAmber else AccentCyanSoft,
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
