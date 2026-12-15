package com.ekofebri.nota.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.ekofebri.nota.MainActivity
import com.ekofebri.nota.QuickOverlayActivity
import com.ekofebri.nota.R
import com.ekofebri.nota.service.NotificationActionService

object ShortcutSyncHelper {
    private const val DYNAMIC_ID_CREATE_NOTA = "dynamic_shortcut_create_nota"
    private const val DYNAMIC_ID_PICK_NOTA = "dynamic_shortcut_pick_nota"

    fun syncShortcuts(context: Context) {
        try {
            val manifestShortcuts = ShortcutManagerCompat.getShortcuts(
                context,
                ShortcutManagerCompat.FLAG_MATCH_MANIFEST
            )
            if (manifestShortcuts.size >= 2) {
                // Static manifest shortcuts are indexed cleanly; avoid duplicate dynamic entries.
                ShortcutManagerCompat.removeAllDynamicShortcuts(context)
                return
            }

            val createIntent = Intent(context, QuickOverlayActivity::class.java).apply {
                action = MainActivity.ACTION_SHORTCUT_CREATE_NOTA
                putExtra(
                    NotificationActionService.EXTRA_QUICK_ACTION,
                    NotificationActionService.QUICK_ACTION_CREATE_NOTA
                )
            }
            val pickIntent = Intent(context, QuickOverlayActivity::class.java).apply {
                action = MainActivity.ACTION_SHORTCUT_PICK_NOTA
                putExtra(
                    NotificationActionService.EXTRA_QUICK_ACTION,
                    NotificationActionService.QUICK_ACTION_PICK_NOTA
                )
            }

            val createShortcut = ShortcutInfoCompat.Builder(context, DYNAMIC_ID_CREATE_NOTA)
                .setShortLabel(context.getString(R.string.shortcut_create_nota_short))
                .setLongLabel(context.getString(R.string.shortcut_create_nota_long))
                .setIcon(IconCompat.createWithResource(context, R.drawable.ic_shortcut_create_nota))
                .setIntent(createIntent)
                .setRank(0)
                .build()

            val pickShortcut = ShortcutInfoCompat.Builder(context, DYNAMIC_ID_PICK_NOTA)
                .setShortLabel(context.getString(R.string.shortcut_pick_nota_short))
                .setLongLabel(context.getString(R.string.shortcut_pick_nota_long))
                .setIcon(IconCompat.createWithResource(context, R.drawable.ic_shortcut_pick_nota))
                .setIntent(pickIntent)
                .setRank(1)
                .build()

            ShortcutManagerCompat.setDynamicShortcuts(
                context,
                listOf(createShortcut, pickShortcut)
            )
        } catch (_: Exception) {
            // Safe guard for devices or launchers restricting shortcut queries
        }
    }
}
