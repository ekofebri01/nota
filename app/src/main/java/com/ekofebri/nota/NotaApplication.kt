package com.ekofebri.nota

import android.app.Application
import com.ekofebri.nota.utils.ShortcutSyncHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NotaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val appContext = applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            ShortcutSyncHelper.syncShortcuts(appContext)
        }
    }
}
