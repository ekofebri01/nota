package com.eco.nota

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.eco.nota.models.NotaViewModel
import com.eco.nota.service.NotificationActionService
import com.eco.nota.ui.navigation.NotaApp
import com.eco.nota.ui.theme.NotaTheme

class MainActivity : ComponentActivity() {
    private var pendingQuickAction by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingQuickAction = intent?.getStringExtra(NotificationActionService.EXTRA_QUICK_ACTION)
        val viewModel = ViewModelProvider(this)[NotaViewModel::class.java]
        setContent {
            NotaTheme {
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
