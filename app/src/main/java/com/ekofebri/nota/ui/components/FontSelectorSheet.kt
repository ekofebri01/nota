package com.ekofebri.nota.ui.components

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.ui.theme.AccentBlue
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentPurple
import com.ekofebri.nota.ui.theme.AccentRose
import com.ekofebri.nota.ui.theme.CardBorderGradient
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.ProBackground
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray
import com.ekofebri.nota.ui.theme.TextMuted
import com.ekofebri.nota.utils.DownloadedWebFont
import com.ekofebri.nota.utils.FontDownloadState
import com.ekofebri.nota.utils.FontManager

@Composable
fun FontSelectorSheet(
    visible: Boolean,
    viewModel: NotaViewModel,
    onDismiss: () -> Unit,
    embeddedInNotebook: Boolean = false
) {
    val context = LocalContext.current
    val selectedFontId by viewModel.selectedFontId.collectAsState()
    val downloadedFonts by viewModel.downloadedFonts.collectAsState()
    val fontDownloadState by viewModel.fontDownloadState.collectAsState()

    var webFontInput by remember { mutableStateOf("") }
    var fontToDelete by remember { mutableStateOf<DownloadedWebFont?>(null) }

    LaunchedEffect(visible) {
        if (!visible) {
            fontToDelete = null
            viewModel.clearFontDownloadState()
        }
    }

    LaunchedEffect(fontDownloadState) {
        if (fontDownloadState is FontDownloadState.Success) {
            val font = (fontDownloadState as FontDownloadState.Success).font
            webFontInput = ""
            Toast.makeText(context, "Font '${font.name}' berhasil diunduh & diterapkan!", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = !embeddedInNotebook && visible) {
        onDismiss()
    }

    if (visible && fontToDelete != null) {
        AlertDialog(
            onDismissRequest = { fontToDelete = null },
            title = {
                Text(
                    text = "Hapus Font Unduhan?",
                    style = NotaTheme.typography.heading.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "Font '${fontToDelete?.name}' akan dihapus dari perangkat.",
                    style = NotaTheme.typography.body.copy(fontSize = 14.sp),
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        fontToDelete?.let { viewModel.deleteDownloadedFont(it.id) }
                        fontToDelete = null
                        Toast.makeText(context, "Font unduhan dihapus", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("font_delete_confirm_button")
                ) {
                    Text("Hapus", color = AccentRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { fontToDelete = null },
                    modifier = Modifier.testTag("font_delete_cancel_button")
                ) {
                    Text("Batal", color = Color(0xFF7DE3FF), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ProCardSurface,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 8.dp
        )
    }

    val activeFontName = remember(selectedFontId, downloadedFonts) {
        FontManager.getFontDisplayName(selectedFontId, downloadedFonts)
    }

    val sheetContent: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!embeddedInNotebook) {
                // Header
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
                                    imageVector = Icons.Default.TextFields,
                                    contentDescription = null,
                                    tint = Color(0xFF7DE3FF),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Gaya Font Aplikasi",
                                style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "Aktif: $activeFontName",
                                style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                color = AccentEmerald,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("font_selector_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color.White
                        )
                    }
                }

                HorizontalDivider(color = ProBorder.copy(alpha = 0.6f))
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(if (embeddedInNotebook) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Preview Banner
                item(key = "font_live_preview") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = ProCardSurface,
                        border = BorderStroke(1.dp, CardBorderGradient)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "PRATINJAU LANGSUNG",
                                style = NotaTheme.typography.label.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = TextMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Toko Maju Jaya",
                                    style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "Rp 250.000",
                                    style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
                                    color = AccentEmerald
                                )
                            }
                            Text(
                                text = "INV-261203-001 • 3 item • Tunai • Lunas",
                                style = NotaTheme.typography.body.copy(fontSize = 12.5.sp),
                                color = TextGray
                            )
                        }
                    }
                }

                // Web Font Downloader Card
                item(key = "web_font_downloader") {
                    val isDownloading = fontDownloadState is FontDownloadState.Downloading
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = ProCardSurfaceLight,
                        border = BorderStroke(1.dp, AccentPurple.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AccentPurple.copy(alpha = 0.18f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDownload,
                                            contentDescription = null,
                                            tint = Color(0xFFC4B5FD),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Unduh Font dari Web",
                                        style = NotaTheme.typography.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Ketik nama Google Font (mis. Outfit) atau tempel URL .ttf / .otf",
                                        style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                                        color = TextGray
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NotaTextField(
                                    value = webFontInput,
                                    onValueChange = {
                                        webFontInput = it
                                        if (fontDownloadState !is FontDownloadState.Idle && !isDownloading) {
                                            viewModel.clearFontDownloadState()
                                        }
                                    },
                                    placeholder = "Nama font atau link https://...ttf",
                                    leadingIcon = Icons.Default.Language,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("font_web_url_input")
                                )

                                Button(
                                    onClick = {
                                        if (webFontInput.isNotBlank()) {
                                            viewModel.downloadFontFromWeb(webFontInput)
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Masukkan nama Google Font atau URL .ttf terlebih dahulu",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    enabled = !isDownloading,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentBlue,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("font_web_download_button")
                                ) {
                                    if (isDownloading) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Download,
                                            contentDescription = "Unduh Font",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Unduh", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }

                            when (val state = fontDownloadState) {
                                is FontDownloadState.Downloading -> {
                                    Text(
                                        text = "Mengunduh '${state.fontName}' dari web...",
                                        style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                        color = Color(0xFF7DE3FF)
                                    )
                                }
                                is FontDownloadState.Error -> {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = AccentRose.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, AccentRose.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = state.message,
                                            style = NotaTheme.typography.label.copy(fontSize = 11.5.sp),
                                            color = AccentRose,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                is FontDownloadState.Success -> {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = AccentEmerald.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Font '${state.font.name}' aktif digunakan!",
                                            style = NotaTheme.typography.label.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                                            color = AccentEmerald,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                FontDownloadState.Idle -> Unit
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "KATALOG FONT WEB POPULER (1-KETUK UNDUH)",
                                    style = NotaTheme.typography.label.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = TextMuted
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FontManager.webCatalogFonts.forEach { catalogFont ->
                                        val alreadyDownloaded = downloadedFonts.find {
                                            it.name.equals(catalogFont.name, ignoreCase = true)
                                        }
                                        val isActive = alreadyDownloaded?.id == selectedFontId
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable(enabled = !isDownloading) {
                                                    if (alreadyDownloaded != null) {
                                                        viewModel.selectFont(alreadyDownloaded.id)
                                                        Toast.makeText(
                                                            context,
                                                            "Font diubah ke ${alreadyDownloaded.name}",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    } else {
                                                        viewModel.downloadFontFromWeb(catalogFont.name, catalogFont.name)
                                                    }
                                                }
                                                .testTag("font_catalog_${catalogFont.name.lowercase().replace(" ", "_")}"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = when {
                                                isActive -> AccentEmerald.copy(alpha = 0.2f)
                                                alreadyDownloaded != null -> AccentBlue.copy(alpha = 0.16f)
                                                else -> ProBackground
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                when {
                                                    isActive -> AccentEmerald
                                                    alreadyDownloaded != null -> AccentBlue.copy(alpha = 0.55f)
                                                    else -> ProBorder
                                                }
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (alreadyDownloaded != null) {
                                                        Icons.Default.CheckCircle
                                                    } else {
                                                        Icons.Default.Download
                                                    },
                                                    contentDescription = null,
                                                    tint = when {
                                                        isActive -> AccentEmerald
                                                        alreadyDownloaded != null -> Color(0xFF7DE3FF)
                                                        else -> TextGray
                                                    },
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = catalogFont.name,
                                                        style = NotaTheme.typography.body.copy(
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = if (isActive) "Aktif" else if (alreadyDownloaded != null) "Terunduh" else catalogFont.category,
                                                        style = NotaTheme.typography.label.copy(fontSize = 9.5.sp),
                                                        color = if (isActive) AccentEmerald else TextGray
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

                // Downloaded Web Fonts Section
                if (downloadedFonts.isNotEmpty()) {
                    item(key = "header_downloaded_fonts") {
                        Text(
                            text = "FONT TERUNDUH DARI WEB (${downloadedFonts.size})",
                            style = NotaTheme.typography.label.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = TextMuted,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }

                    items(downloadedFonts, key = { "dl_${it.id}" }) { font ->
                        val fontFamily = remember(font.id, font.fileName) {
                            FontManager.resolveDownloadedFontFamily(context, font) ?: FontFamily.SansSerif
                        }
                        val isSelected = selectedFontId == font.id

                        FontChoiceRow(
                            title = font.name,
                            subtitle = "Unduhan Web • Siap offline",
                            categoryBadge = "Web",
                            previewFontFamily = fontFamily,
                            isSelected = isSelected,
                            onSelect = {
                                viewModel.selectFont(font.id)
                                Toast.makeText(context, "Font diubah ke ${font.name}", Toast.LENGTH_SHORT).show()
                            },
                            onDelete = { fontToDelete = font },
                            testTag = "font_option_${font.id}"
                        )
                    }
                }

                // Built-in Fonts Section
                item(key = "header_builtin_fonts") {
                    Text(
                        text = "PILIHAN FONT BAWAAN (${FontManager.builtInFonts.size})",
                        style = NotaTheme.typography.label.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = TextMuted,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }

                items(FontManager.builtInFonts, key = { "bi_${it.id}" }) { option ->
                    FontChoiceRow(
                        title = option.displayName,
                        subtitle = option.description,
                        categoryBadge = option.category,
                        previewFontFamily = option.fontFamily,
                        isSelected = selectedFontId == option.id,
                        onSelect = {
                            viewModel.selectFont(option.id)
                            Toast.makeText(context, "Font diubah ke ${option.displayName}", Toast.LENGTH_SHORT).show()
                        },
                        onDelete = null,
                        testTag = "font_option_${option.id}"
                    )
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
            maxWidth = 580.dp,
            heightFraction = 0.90f,
            fillMaxHeight = true,
            windowTestTag = "font_selector_floating_window"
        ) {
            sheetContent()
        }
    }
}

@Composable
private fun FontChoiceRow(
    title: String,
    subtitle: String,
    categoryBadge: String,
    previewFontFamily: FontFamily,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: (() -> Unit)? = null,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) AccentBlue.copy(alpha = 0.14f) else ProCardSurface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) AccentEmerald else ProBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = previewFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ProCardSurfaceLight,
                        border = BorderStroke(1.dp, ProBorder)
                    ) {
                        Text(
                            text = categoryBadge,
                            style = NotaTheme.typography.label.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                            color = Color(0xFF93C5FD),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "Rp 125.000 • $subtitle",
                    fontFamily = previewFontFamily,
                    fontSize = 12.sp,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus font $title",
                        tint = AccentRose,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (isSelected) AccentEmerald else ProCardSurfaceLight,
                border = BorderStroke(1.dp, if (isSelected) AccentEmerald else ProBorder),
                modifier = Modifier.size(26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Aktif",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}
