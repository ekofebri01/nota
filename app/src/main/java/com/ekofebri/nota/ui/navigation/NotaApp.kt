package com.ekofebri.nota.ui.navigation

import com.ekofebri.nota.ui.theme.bottomGlowLine
import com.ekofebri.nota.ui.theme.ambientGlow
import android.Manifest
import android.app.Activity
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.zIndex
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarViewMonth
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.ekofebri.nota.models.Nota
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.service.NotificationActionService
import com.ekofebri.nota.ui.components.QuickNotaPickerSheet
import com.ekofebri.nota.ui.screens.CreateNotaScreen
import com.ekofebri.nota.ui.screens.CustomerMasterScreen
import com.ekofebri.nota.ui.screens.DetailNotaScreen
import com.ekofebri.nota.ui.screens.HomeScreen
import com.ekofebri.nota.ui.screens.NotaListScreen
import com.ekofebri.nota.ui.screens.ProductMasterScreen
import com.ekofebri.nota.ui.screens.SettingsScreen
import com.ekofebri.nota.ui.screens.SplashScreen
import com.ekofebri.nota.ui.theme.AccentEmerald
import com.ekofebri.nota.ui.theme.AccentRose
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.ui.theme.PrimaryGradient
import com.ekofebri.nota.ui.theme.ProBorder
import com.ekofebri.nota.ui.theme.ProCardSurface
import com.ekofebri.nota.ui.theme.ProCardSurfaceLight
import com.ekofebri.nota.ui.theme.TextGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotaApp(
    viewModel: NotaViewModel,
    pendingQuickAction: String? = null,
    onQuickActionConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showSplash by remember { mutableStateOf(pendingQuickAction == null) }
    var selectedNota by remember { mutableStateOf<Nota?>(null) }
    var showCreateNota by remember { mutableStateOf(false) }
    var showQuickNotaPicker by remember { mutableStateOf(false) }
    var showProductMaster by remember { mutableStateOf(false) }
    var showCustomerMaster by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showSideDrawer by remember { mutableStateOf(false) }
    var notaToEdit by remember { mutableStateOf<Nota?>(null) }
    var cachedNotaToEdit by remember { mutableStateOf<Nota?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }

    val notas by viewModel.notas.collectAsState()
    val businessProfile by viewModel.businessProfile.collectAsState()
    val quickNotificationEnabled by viewModel.quickNotificationEnabled.collectAsState()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setQuickNotificationEnabled(true)
            Toast.makeText(context, "Notifikasi Pintas aktif di bar notifikasi", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.setQuickNotificationEnabled(false)
            Toast.makeText(context, "Izin notifikasi diperlukan untuk fitur Notifikasi Pintas", Toast.LENGTH_SHORT).show()
        }
    }

    val toggleQuickNotification: () -> Unit = {
        if (quickNotificationEnabled) {
            viewModel.setQuickNotificationEnabled(false)
            Toast.makeText(context, "Notifikasi Pintas dimatikan", Toast.LENGTH_SHORT).show()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationActionService.hasNotificationPermission(context)
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setQuickNotificationEnabled(true)
            Toast.makeText(context, "Notifikasi Pintas aktif di bar notifikasi", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.syncQuickNotificationState()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(pendingQuickAction) {
        when (pendingQuickAction) {
            NotificationActionService.QUICK_ACTION_CREATE_NOTA -> {
                showSplash = false
                selectedNota = null
                showSettings = false
                showProductMaster = false
                showCustomerMaster = false
                showQuickNotaPicker = false
                cachedNotaToEdit = null
                notaToEdit = null
                showCreateNota = true
                onQuickActionConsumed()
            }
            NotificationActionService.QUICK_ACTION_PICK_NOTA -> {
                showSplash = false
                selectedNota = null
                showSettings = false
                showProductMaster = false
                showCustomerMaster = false
                showCreateNota = false
                notaToEdit = null
                showQuickNotaPicker = true
                onQuickActionConsumed()
            }
        }
    }

    // Back handler for confirmation before exiting app on home screen
    BackHandler(enabled = !showSettings && selectedNota == null && !showCreateNota && !showQuickNotaPicker && notaToEdit == null && !showProductMaster && !showCustomerMaster && !showSideDrawer) {
        showExitDialog = true
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(
                    text = "Keluar Aplikasi",
                    style = NotaTheme.typography.heading.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "Apakah Anda yakin ingin keluar dari Nota Kasir Pro?",
                    style = NotaTheme.typography.body.copy(fontSize = 14.sp),
                    color = TextGray
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    (context as? Activity)?.finish()
                }) {
                    Text(
                        text = "Keluar",
                        style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold),
                        color = AccentRose
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(
                        text = "Batal",
                        style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF7DE3FF)
                    )
                }
            },
            containerColor = ProCardSurface,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 8.dp
        )
    }

    val updateInfo by viewModel.updateInfo.collectAsState()
    val updateDialogDismissed by viewModel.updateDialogDismissed.collectAsState()
    val updateBannerDismissed by viewModel.updateBannerDismissed.collectAsState()
    val updateDownloadState by viewModel.updateDownloadState.collectAsState()
    val defaultDateFilter by viewModel.defaultDateFilter.collectAsState()
    val categoryRules by viewModel.categoryRules.collectAsState()

    if (showSplash) {
        SplashScreen(onTimeout = { showSplash = false })
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (selectedNota != null) {
            val currentNota = notas.find { it.id == selectedNota!!.id } ?: selectedNota!!
            DetailNotaScreen(
                nota = currentNota,
                viewModel = viewModel,
                onDismiss = { selectedNota = null },
                onEditClick = {
                    cachedNotaToEdit = currentNota
                    notaToEdit = currentNota
                    selectedNota = null
                }
            )
        } else {
            Scaffold(
                modifier = Modifier.ambientGlow(),
                containerColor = NotaTheme.colors.backgroundMain,
                topBar = {
                    MainAppBar(
                        title = "Nota Kasir",
                        appVersion = viewModel.currentAppVersion,
                        onLogoClick = { showSideDrawer = true }
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    HomeScreen(
                        notas = notas,
                        categoryRules = categoryRules,
                        onNotaClick = { selectedNota = it },
                        onCreateNotaClick = {
                            cachedNotaToEdit = null
                            showCreateNota = true
                        },
                        defaultDateFilter = defaultDateFilter,
                        updateInfo = if (updateBannerDismissed) null else updateInfo,
                        downloadState = updateDownloadState,
                        onUpdateClick = { viewModel.showUpdateDialog() },
                        onDismissUpdate = { viewModel.dismissUpdateBanner() },
                        onToggleItemDone = { notaId, index -> viewModel.toggleNotaItemDone(notaId, index) },
                        onSetItemDoneQuantity = { notaId, index, doneQty -> viewModel.setNotaItemDoneQuantity(notaId, index, doneQty) },
                        onSetAllItemsDone = { notaId, allDone -> viewModel.setAllNotaItemsDone(notaId, allDone) },
                        onTogglePickedUp = { notaId, isPickedUp -> viewModel.updateNotaPickedUp(notaId, isPickedUp) },
                        onTogglePaymentStatus = { notaId, newStatus -> viewModel.updateNotaStatus(notaId, newStatus) }
                    )
                }
            }
        }

        SettingsScreen(
            visible = showSettings,
            viewModel = viewModel,
            onDismiss = { showSettings = false }
        )

        ProductMasterScreen(
            visible = showProductMaster,
            viewModel = viewModel,
            onDismiss = { showProductMaster = false }
        )

        CustomerMasterScreen(
            visible = showCustomerMaster,
            viewModel = viewModel,
            onDismiss = { showCustomerMaster = false }
        )

        CreateNotaScreen(
            visible = showCreateNota || notaToEdit != null,
            viewModel = viewModel,
            notaToEdit = cachedNotaToEdit,
            onDismiss = {
                showCreateNota = false
                notaToEdit = null
            }
        )

        QuickNotaPickerSheet(
            visible = showQuickNotaPicker,
            notas = notas,
            businessProfile = businessProfile,
            onDismiss = { showQuickNotaPicker = false },
            onSelectNota = { nota ->
                showQuickNotaPicker = false
                selectedNota = nota
            },
            onCreateNewNota = {
                showQuickNotaPicker = false
                cachedNotaToEdit = null
                notaToEdit = null
                showCreateNota = true
            }
        )

        MechanicalPneumaticDrawer(
            visible = showSideDrawer,
            onDismiss = { showSideDrawer = false },
            businessProfile = businessProfile,
            quickNotificationEnabled = quickNotificationEnabled,
            onQuickNotificationToggle = toggleQuickNotification,
            onProductsClicked = { showProductMaster = true },
            onCustomersClicked = { showCustomerMaster = true },
            onSettingsClicked = { showSettings = true },
            currentVersion = viewModel.currentAppVersion
        )
    }

    if (updateInfo != null && updateInfo!!.hasUpdate && !updateDialogDismissed) {
        com.ekofebri.nota.ui.components.UpdateAvailableDialog(
            updateInfo = updateInfo!!,
            downloadState = updateDownloadState,
            onStartDownload = { viewModel.startInAppUpdateDownload(updateInfo!!) },
            onCancelDownload = { viewModel.cancelInAppUpdateDownload() },
            onInstallClick = { file -> viewModel.installDownloadedApk(context, file) },
            onHide = { viewModel.dismissUpdateDialog() },
            onDismissAndCleanup = { viewModel.dismissAndCleanupUpdate() }
        )
    }
}

@Composable
fun MainAppBar(
    title: String,
    appVersion: String,
    onLogoClick: () -> Unit
) {
    Surface(
        color = NotaTheme.colors.backgroundMain,
        modifier = Modifier
            .fillMaxWidth()
            .bottomGlowLine()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(48.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onLogoClick)
                    .testTag("topbar_logo_drawer_button")
                    .padding(vertical = 4.dp, horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF4C6FFF).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color(0xFF4C6FFF).copy(alpha = 0.4f)),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ReceiptLong,
                            contentDescription = null,
                            tint = Color(0xFF7DE3FF),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Text(
                    title,
                    style = NotaTheme.typography.heading.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    color = NotaTheme.colors.textPrimary,
                    maxLines = 1
                )
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color(0xFF10C48C).copy(alpha = 0.2f)
                ) {
                    Text(
                        "PRO",
                        style = NotaTheme.typography.label.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = Color(0xFF10C48C),
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ProCardSurfaceLight,
                border = BorderStroke(1.dp, ProBorder),
                modifier = Modifier.testTag("topbar_app_version_badge")
            ) {
                Text(
                    text = "v${appVersion.removePrefix("v")}",
                    style = NotaTheme.typography.label.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp
                    ),
                    color = TextGray,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@OptIn(androidx.compose.animation.core.ExperimentalTransitionApi::class)
@Composable
fun MechanicalPneumaticDrawer(
    visible: Boolean,
    onDismiss: () -> Unit,
    businessProfile: com.ekofebri.nota.models.BusinessProfile,
    quickNotificationEnabled: Boolean,
    onQuickNotificationToggle: () -> Unit,
    onProductsClicked: () -> Unit,
    onCustomersClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    currentVersion: String
) {
    val transitionState = remember { MutableTransitionState(false) }
    transitionState.targetState = visible

    if (!transitionState.currentState && !transitionState.targetState && transitionState.isIdle) {
        return
    }

    BackHandler(enabled = visible) {
        onDismiss()
    }

    val transition = rememberTransition(transitionState, label = "FloatingDrawerTransition")
    val slideProgress by transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(
                    durationMillis = 360,
                    easing = CubicBezierEasing(0.18f, 0.90f, 0.24f, 1.0f)
                )
            } else {
                tween(
                    durationMillis = 280,
                    easing = CubicBezierEasing(0.36f, 0.04f, 0.20f, 1.0f)
                )
            }
        },
        label = "SlideProgress"
    ) { isOpen ->
        if (isOpen) 1f else 0f
    }

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(100f)
    ) {
        val maxW = maxWidth
        val maxH = maxHeight
        val leftMarginDp = 14.dp
        val panelWidthDp = (maxW * 0.72f).coerceIn(248.dp, 304.dp)

        val panelWidthPx = with(density) { panelWidthDp.toPx() }
        val leftMarginPx = with(density) { leftMarginDp.toPx() }
        val hiddenOffsetPx = -panelWidthPx - with(density) { 16.dp.toPx() }
        val currentPanelLeftPx = hiddenOffsetPx + (leftMarginPx - hiddenOffsetPx) * slideProgress

        // Scrim backdrop
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.66f * slideProgress))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )

        // Content-sized Floating Side Panel
        Surface(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(currentPanelLeftPx.roundToInt(), 0) }
                .width(panelWidthDp)
                .wrapContentHeight()
                .heightIn(max = (maxH - 72.dp).coerceAtLeast(240.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            color = ProCardSurface,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, com.ekofebri.nota.ui.theme.CardBorderGradient),
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .ambientGlow()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Store Profile / App Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF4C6FFF).copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, Color(0xFF4C6FFF)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = Color(0xFF7DE3FF),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = businessProfile.name.ifBlank { "Nota Kasir Pro" },
                            style = NotaTheme.typography.heading.copy(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "Versi $currentVersion • Pro Edition",
                            style = NotaTheme.typography.label.copy(fontSize = 11.sp),
                            color = Color(0xFF7DE3FF)
                        )
                    }
                }

                HorizontalDivider(color = com.ekofebri.nota.ui.theme.ProBorder)

                // Menu Items
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Notifikasi Pintas
                    ListItem(
                        headlineContent = { Text("Notifikasi Pintas", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp), color = Color.White) },
                        supportingContent = { Text(if (quickNotificationEnabled) "Aktif di bar status" else "Ketuk untuk mengaktifkan", style = NotaTheme.typography.label.copy(fontSize = 11.sp), color = TextGray) },
                        leadingContent = {
                            Icon(
                                imageVector = if (quickNotificationEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsNone,
                                contentDescription = null,
                                tint = if (quickNotificationEnabled) AccentEmerald else TextGray
                            )
                        },
                        trailingContent = {
                            Switch(
                                checked = quickNotificationEnabled,
                                onCheckedChange = { onQuickNotificationToggle() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = AccentEmerald
                                )
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onQuickNotificationToggle() }
                            .testTag("drawer_quick_notification_item")
                    )

                    // Database Pelanggan
                    ListItem(
                        headlineContent = { Text("Database Pelanggan", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp), color = Color.White) },
                        supportingContent = { Text("Kelola data & alamat pelanggan", style = NotaTheme.typography.label.copy(fontSize = 11.sp), color = TextGray) },
                        leadingContent = {
                            Icon(Icons.Default.People, contentDescription = null, tint = Color(0xFF7DE3FF))
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onDismiss()
                                onCustomersClicked()
                            }
                            .testTag("drawer_customers_item")
                    )

                    // Master Produk
                    ListItem(
                        headlineContent = { Text("Master Produk & Harga", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp), color = Color.White) },
                        supportingContent = { Text("Daftar barang, kategori, & satuan", style = NotaTheme.typography.label.copy(fontSize = 11.sp), color = TextGray) },
                        leadingContent = {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = Color(0xFF7DE3FF))
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onDismiss()
                                onProductsClicked()
                            }
                            .testTag("drawer_products_item")
                    )

                    // Pengaturan
                    ListItem(
                        headlineContent = { Text("Pengaturan Aplikasi", style = NotaTheme.typography.body.copy(fontWeight = FontWeight.Bold, fontSize = 13.5.sp), color = Color.White) },
                        supportingContent = { Text("Profil toko, QRIS, & tema font", style = NotaTheme.typography.label.copy(fontSize = 11.sp), color = TextGray) },
                        leadingContent = {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF7DE3FF))
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onDismiss()
                                onSettingsClicked()
                            }
                            .testTag("drawer_settings_item")
                    )
                }
            }
        }
    }
}
