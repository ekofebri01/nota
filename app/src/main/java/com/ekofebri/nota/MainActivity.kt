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

class MainActivity : ComponentActivity() {
    private var pendingQuickAction by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingQuickAction = intent?.getStringExtra(NotificationActionService.EXTRA_QUICK_ACTION)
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
        val action = intent.getStringExtra(NotificationActionService.EXTRA_QUICK_ACTION)
        if (!action.isNullOrBlank()) {
            pendingQuickAction = action
        }
    }
}
