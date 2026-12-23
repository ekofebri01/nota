package com.ekofebri.nota.service

import android.app.PendingIntent
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.drawable.Icon
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.widget.Toast
import com.ekofebri.nota.QuickOverlayActivity
import com.ekofebri.nota.R
import java.util.concurrent.Executors

abstract class BaseQuickNotaTileService : TileService() {

    protected abstract val quickAction: String
    protected abstract val requestCode: Int
    protected abstract val labelResId: Int
    protected abstract val iconResId: Int

    override fun onStartListening() {
        super.onStartListening()
        qsTile?.apply {
            state = Tile.STATE_ACTIVE
            label = getString(labelResId)
            icon = Icon.createWithResource(this@BaseQuickNotaTileService, iconResId)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                subtitle = getString(R.string.app_name)
            }
            updateTile()
        }
    }

    override fun onClick() {
        super.onClick()
        val intent = Intent(this, QuickOverlayActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(NotificationActionService.EXTRA_QUICK_ACTION, quickAction)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}

class CreateNotaTileService : BaseQuickNotaTileService() {
    override val quickAction: String = NotificationActionService.QUICK_ACTION_CREATE_NOTA
    override val requestCode: Int = 201
    override val labelResId: Int = R.string.shortcut_create_nota_short
    override val iconResId: Int = R.drawable.ic_tile_create_nota
}

class PickNotaTileService : BaseQuickNotaTileService() {
    override val quickAction: String = NotificationActionService.QUICK_ACTION_PICK_NOTA
    override val requestCode: Int = 202
    override val labelResId: Int = R.string.shortcut_pick_nota_short
    override val iconResId: Int = R.drawable.ic_tile_pick_nota
}

object QuickTileHelper {
    private val callbackExecutor = Executors.newSingleThreadExecutor()

    fun requestAddTile(
        context: Context,
        serviceClass: Class<out TileService>,
        labelResId: Int,
        iconResId: Int
    ) {
        val label = context.getString(labelResId)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBarManager = context.getSystemService(StatusBarManager::class.java)
            if (statusBarManager == null) {
                Toast.makeText(
                    context,
                    context.getString(R.string.quick_tile_manual_hint, label),
                    Toast.LENGTH_LONG
                ).show()
                return
            }
            val componentName = ComponentName(context, serviceClass)
            val icon = Icon.createWithResource(context, iconResId)
            statusBarManager.requestAddTileService(
                componentName,
                label,
                icon,
                callbackExecutor
            ) { resultCode ->
                val messageRes = when (resultCode) {
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED ->
                        R.string.quick_tile_added_msg
                    StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED ->
                        R.string.quick_tile_already_added_msg
                    else -> null
                }
                if (messageRes != null) {
                    android.os.Handler(context.mainLooper).post {
                        Toast.makeText(
                            context,
                            context.getString(messageRes, label),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        } else {
            Toast.makeText(
                context,
                context.getString(R.string.quick_tile_manual_hint, label),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
