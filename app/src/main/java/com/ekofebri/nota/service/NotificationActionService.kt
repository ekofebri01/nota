package com.ekofebri.nota.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ekofebri.nota.QuickOverlayActivity
import com.ekofebri.nota.R

class NotificationActionService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_HIDE -> {
                setEnabledInPrefs(this, false)
                cancelNotification(this)
            }
            ACTION_SHOW, null -> {
                if (isEnabledInPrefs(this)) {
                    showOrUpdateNotification(this)
                }
            }
        }
        stopSelf(startId)
        return START_NOT_STICKY
    }

    companion object {
        const val LEGACY_CHANNEL_ID = "nota_pintas_channel"
        const val CHANNEL_ID = "nota_pintas_top_channel"
        const val NOTIFICATION_ID = 1001

        private const val PREFS_NAME = "nota_pro_prefs"
        private const val PREF_KEY_ENABLED = "quick_notification_enabled"

        const val EXTRA_QUICK_ACTION = "extra_quick_action"
        const val QUICK_ACTION_CREATE_NOTA = "create_nota"
        const val QUICK_ACTION_PICK_NOTA = "pick_nota"

        const val ACTION_SHOW = "com.ekofebri.nota.action.SHOW_QUICK_NOTIFICATION"
        const val ACTION_HIDE = "com.ekofebri.nota.action.HIDE_QUICK_NOTIFICATION"
        const val ACTION_DISABLE = "com.ekofebri.nota.action.DISABLE_QUICK_NOTIFICATION"
        const val ACTION_DISMISSED = "com.ekofebri.nota.action.DISMISSED_QUICK_NOTIFICATION"

        fun isEnabledInPrefs(context: Context): Boolean {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(PREF_KEY_ENABLED, false)
        }

        fun setEnabledInPrefs(context: Context, enabled: Boolean) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(PREF_KEY_ENABLED, enabled)
                .apply()
        }

        fun hasNotificationPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        fun startShow(context: Context) {
            setEnabledInPrefs(context, true)
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, NotificationActionService::class.java).apply {
                action = ACTION_SHOW
            }
            try {
                appCtx.startService(intent)
            } catch (_: Exception) {
                showOrUpdateNotification(appCtx)
            }
        }

        fun startHide(context: Context) {
            setEnabledInPrefs(context, false)
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, NotificationActionService::class.java).apply {
                action = ACTION_HIDE
            }
            try {
                appCtx.startService(intent)
            } catch (_: Exception) {
                cancelNotification(appCtx)
            }
        }

        fun showOrUpdateNotification(context: Context): Boolean {
            if (!hasNotificationPermission(context)) return false

            ensureChannel(context)

            val createNotaIntent = Intent(context, QuickOverlayActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_QUICK_ACTION, QUICK_ACTION_CREATE_NOTA)
            }
            val createNotaPendingIntent = PendingIntent.getActivity(
                context,
                101,
                createNotaIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val pickNotaIntent = Intent(context, QuickOverlayActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_QUICK_ACTION, QUICK_ACTION_PICK_NOTA)
            }
            val pickNotaPendingIntent = PendingIntent.getActivity(
                context,
                102,
                pickNotaIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val disableIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_DISABLE
            }
            val disablePendingIntent = PendingIntent.getBroadcast(
                context,
                103,
                disableIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val dismissedIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = ACTION_DISMISSED
            }
            val dismissedPendingIntent = PendingIntent.getBroadcast(
                context,
                104,
                dismissedIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val collapsedView = RemoteViews(context.packageName, R.layout.notification_quick_actions).apply {
                setOnClickPendingIntent(R.id.btn_quick_create_nota, createNotaPendingIntent)
                setOnClickPendingIntent(R.id.btn_quick_pick_nota, pickNotaPendingIntent)
            }
            val expandedView = RemoteViews(context.packageName, R.layout.notification_quick_actions_expanded).apply {
                setOnClickPendingIntent(R.id.btn_quick_create_nota, createNotaPendingIntent)
                setOnClickPendingIntent(R.id.btn_quick_pick_nota, pickNotaPendingIntent)
                setOnClickPendingIntent(R.id.btn_quick_disable_notif, disablePendingIntent)
            }

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_nota)
                .setContentTitle(context.getString(R.string.quick_notif_title))
                .setContentText(context.getString(R.string.quick_notif_text))
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                .setCustomContentView(collapsedView)
                .setCustomBigContentView(expandedView)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setAutoCancel(false)
                .setLocalOnly(true)
                .setWhen(System.currentTimeMillis())
                .setShowWhen(false)
                .setSortKey("0")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setContentIntent(createNotaPendingIntent)
                .setDeleteIntent(dismissedPendingIntent)

            return try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
                true
            } catch (_: SecurityException) {
                false
            }
        }

        fun cancelNotification(context: Context) {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }

        fun openChannelSettings(context: Context) {
            ensureChannel(context)
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    putExtra(Settings.EXTRA_CHANNEL_ID, CHANNEL_ID)
                }
            } else {
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra("app_package", context.packageName)
                    putExtra("app_uid", context.applicationInfo.uid)
                }
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
            } catch (_: Exception) {
                val fallback = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                try {
                    context.startActivity(fallback)
                } catch (_: Exception) {
                    // ignore if system settings cannot be launched
                }
            }
        }

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                try {
                    if (manager.getNotificationChannel(LEGACY_CHANNEL_ID) != null) {
                        manager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
                    }
                } catch (_: Exception) {
                    // ignore cleanup failure on OEM ROMs
                }
                val existing = manager.getNotificationChannel(CHANNEL_ID)
                if (existing == null) {
                    val channel = NotificationChannel(
                        CHANNEL_ID,
                        context.getString(R.string.quick_notif_channel_name),
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = context.getString(R.string.quick_notif_channel_desc)
                        setSound(null, null)
                        setShowBadge(false)
                        enableLights(false)
                        enableVibration(false)
                        lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }
    }
}

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            NotificationActionService.ACTION_DISABLE -> {
                NotificationActionService.setEnabledInPrefs(context, false)
                NotificationActionService.cancelNotification(context)
                try {
                    context.stopService(Intent(context, NotificationActionService::class.java))
                } catch (_: Exception) {
                    // ignore
                }
            }
            NotificationActionService.ACTION_DISMISSED -> {
                NotificationActionService.setEnabledInPrefs(context, false)
            }
        }
    }
}
