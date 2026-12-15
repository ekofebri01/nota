package com.ekofebri.nota

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.service.NotificationActionService
import com.ekofebri.nota.ui.components.QuickNotaPickerSheet
import com.ekofebri.nota.ui.screens.CreateNotaScreen
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.utils.FontManager

class QuickOverlayActivity : ComponentActivity() {
    private var activeQuickAction by mutableStateOf<String?>(null)

    private fun resolveQuickAction(intent: Intent?): String? {
        if (intent == null) return null
        val fromExtra = intent.getStringExtra(NotificationActionService.EXTRA_QUICK_ACTION)
        if (!fromExtra.isNullOrBlank()) return fromExtra
        return when (intent.action) {
            MainActivity.ACTION_SHORTCUT_CREATE_NOTA -> NotificationActionService.QUICK_ACTION_CREATE_NOTA
            MainActivity.ACTION_SHORTCUT_PICK_NOTA -> NotificationActionService.QUICK_ACTION_PICK_NOTA
            else -> null
        }
    }

    private fun finishOverlay() {
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        val initialAction = resolveQuickAction(intent)
        if (initialAction.isNullOrBlank()) {
            finishOverlay()
            return
        }
        activeQuickAction = initialAction

        val viewModel = ViewModelProvider(this)[NotaViewModel::class.java]
        setContent {
            val selectedFontId by viewModel.selectedFontId.collectAsState()
            val downloadedFonts by viewModel.downloadedFonts.collectAsState()
            val notas by viewModel.notas.collectAsState()
            val businessProfile by viewModel.businessProfile.collectAsState()
            val lifecycleOwner = LocalLifecycleOwner.current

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

            val activeFontFamily = remember(selectedFontId, downloadedFonts) {
                FontManager.resolveFontFamily(this, selectedFontId, downloadedFonts)
            }

            NotaTheme(fontFamily = activeFontFamily) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (activeQuickAction) {
                        NotificationActionService.QUICK_ACTION_CREATE_NOTA -> {
                            CreateNotaScreen(
                                visible = true,
                                viewModel = viewModel,
                                notaToEdit = null,
                                scrimAlpha = 0.42f,
                                onDismiss = {
                                    activeQuickAction = null
                                    finishOverlay()
                                }
                            )
                        }
                        NotificationActionService.QUICK_ACTION_PICK_NOTA -> {
                            QuickNotaPickerSheet(
                                visible = true,
                                notas = notas,
                                businessProfile = businessProfile,
                                scrimAlpha = 0.42f,
                                onDismiss = {
                                    activeQuickAction = null
                                    finishOverlay()
                                },
                                onSelectNota = {},
                                onCreateNewNota = {
                                    activeQuickAction = NotificationActionService.QUICK_ACTION_CREATE_NOTA
                                },
                                onUpdateNotaStatus = { notaId, newStatus ->
                                    viewModel.updateNotaStatus(notaId, newStatus)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val action = resolveQuickAction(intent)
        if (!action.isNullOrBlank()) {
            activeQuickAction = action
        }
    }
}
