package com.eco.nota.ui.navigation

import com.eco.nota.ui.theme.bottomGlowLine
import com.eco.nota.ui.theme.ambientGlow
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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eco.nota.models.Nota
import com.eco.nota.models.NotaViewModel
import com.eco.nota.service.NotificationActionService
import com.eco.nota.ui.components.QuickNotaPickerSheet
import com.eco.nota.ui.screens.CreateNotaScreen
import com.eco.nota.ui.screens.CustomerMasterScreen
import com.eco.nota.ui.screens.DetailNotaScreen
import com.eco.nota.ui.screens.HomeScreen
import com.eco.nota.ui.screens.NotaListScreen
import com.eco.nota.ui.screens.ProductMasterScreen
import com.eco.nota.ui.screens.SettingsScreen
import com.eco.nota.ui.screens.SplashScreen
import com.eco.nota.ui.theme.AccentEmerald
import com.eco.nota.ui.theme.AccentRose
import com.eco.nota.ui.theme.NotaTheme
import com.eco.nota.ui.theme.PrimaryGradient
import com.eco.nota.ui.theme.ProCardSurface
import com.eco.nota.ui.theme.TextGray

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
    BackHandler(enabled = !showSettings && selectedNota == null && !showCreateNota && !showQuickNotaPicker && notaToEdit == null && !showProductMaster && !showCustomerMaster) {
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
                        quickNotificationEnabled = quickNotificationEnabled,
                        onQuickNotificationToggle = toggleQuickNotification,
                        onProductsClicked = { showProductMaster = true },
                        onCustomersClicked = { showCustomerMaster = true },
                        onSettingsClicked = { showSettings = true }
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
    }

    if (updateInfo != null && updateInfo!!.hasUpdate && !updateDialogDismissed) {
        com.eco.nota.ui.components.UpdateAvailableDialog(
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
    quickNotificationEnabled: Boolean = false,
    onQuickNotificationToggle: () -> Unit = {},
    onProductsClicked: () -> Unit = {},
    onCustomersClicked: () -> Unit = {},
    onSettingsClicked: () -> Unit
) {
    Surface(
        color = NotaTheme.colors.backgroundMain,
        modifier = Modifier.fillMaxWidth().bottomGlowLine()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(48.dp)
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF4C6FFF).copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF4C6FFF).copy(alpha = 0.4f)),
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onQuickNotificationToggle,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("topbar_quick_notification_toggle")
                ) {
                    Icon(
                        imageVector = if (quickNotificationEnabled) {
                            Icons.Default.NotificationsActive
                        } else {
                            Icons.Default.NotificationsNone
                        },
                        contentDescription = if (quickNotificationEnabled) {
                            "Matikan Notifikasi Pintas"
                        } else {
                            "Aktifkan Notifikasi Pintas"
                        },
                        tint = if (quickNotificationEnabled) AccentEmerald else TextGray,
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = onCustomersClicked,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        Icons.Default.People,
                        contentDescription = "Database Pelanggan",
                        tint = Color(0xFF7DE3FF),
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = onProductsClicked,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        Icons.Default.Inventory2,
                        contentDescription = "Master Produk",
                        tint = Color(0xFF7DE3FF),
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = onSettingsClicked,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Pengaturan",
                        tint = NotaTheme.colors.textPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
