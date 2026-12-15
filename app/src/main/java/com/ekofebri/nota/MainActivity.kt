package com.ekofebri.nota

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.ekofebri.nota.models.NotaViewModel
import com.ekofebri.nota.service.NotificationActionService
import com.ekofebri.nota.ui.navigation.NotaApp
import com.ekofebri.nota.ui.theme.NotaTheme
import com.ekofebri.nota.utils.FontManager
import com.ekofebri.nota.utils.ShortcutSyncHelper
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    companion object {
        const val ACTION_SHORTCUT_CREATE_NOTA = "com.ekofebri.nota.action.SHORTCUT_CREATE_NOTA"
        const val ACTION_SHORTCUT_PICK_NOTA = "com.ekofebri.nota.action.SHORTCUT_PICK_NOTA"
    }

    private var pendingQuickAction by mutableStateOf<String?>(null)

    private fun resolveQuickAction(intent: Intent?): String? {
        if (intent == null) return null
        val fromExtra = intent.getStringExtra(NotificationActionService.EXTRA_QUICK_ACTION)
        if (!fromExtra.isNullOrBlank()) return fromExtra
        return when (intent.action) {
            ACTION_SHORTCUT_CREATE_NOTA -> NotificationActionService.QUICK_ACTION_CREATE_NOTA
            ACTION_SHORTCUT_PICK_NOTA -> NotificationActionService.QUICK_ACTION_PICK_NOTA
            else -> null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appCtx = applicationContext
        lifecycleScope.launch(Dispatchers.IO) {
            ShortcutSyncHelper.syncShortcuts(appCtx)
        }
        pendingQuickAction = resolveQuickAction(intent)
        val viewModel = ViewModelProvider(this)[NotaViewModel::class.java]
        setContent {
            val selectedFontId by viewModel.selectedFontId.collectAsState()
            val downloadedFonts by viewModel.downloadedFonts.collectAsState()
            val activeFontFamily = remember(selectedFontId, downloadedFonts) {
                FontManager.resolveFontFamily(this, selectedFontId, downloadedFonts)
            }
            NotaTheme(fontFamily = activeFontFamily) {
                NotaApp(
                    viewModel = viewModel,
                    pendingQuickAction = pendingQuickAction,
                    onQuickActionConsumed = { pendingQuickAction = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val action = resolveQuickAction(intent)
        if (!action.isNullOrBlank()) {
            pendingQuickAction = action
        }
    }
}
