package com.starboyzind.hazripro.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.starboyzind.hazripro.AppConfig
import com.starboyzind.hazripro.MainActivity
import com.starboyzind.hazripro.R
import com.starboyzind.hazripro.data.db.HazriDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(EXTRA_REMINDER_TYPE) ?: return

        createNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                rescheduleNextDay(context, type)
                return
            }
        }

        val (titleRes, bodyRes, notifId) = when (type) {
            TYPE_LUNCH -> Triple(
                R.string.notif_lunch_title,
                R.string.notif_lunch_body,
                1001
            )
            TYPE_CHHUTTI -> Triple(
                R.string.notif_chhutti_title,
                R.string.notif_chhutti_body,
                1002
            )
            TYPE_CHECKIN -> Triple(
                R.string.notif_checkin_title,
                R.string.notif_checkin_body,
                1003
            )
            else -> return
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, AppConfig.REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(titleRes))
            .setContentText(context.getString(bodyRes))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notifId, notification)

        rescheduleNextDay(context, type)
    }

    private fun rescheduleNextDay(context: Context, type: String) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = HazriDatabase.getInstance(context).settingsDao().getSettings()
                if (settings != null) {
                    ReminderScheduler.scheduleAll(context, settings)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_REMINDER_TYPE = "reminder_type"
        const val TYPE_LUNCH = "lunch"
        const val TYPE_CHHUTTI = "chhutti"
        const val TYPE_CHECKIN = "checkin"

        fun createNotificationChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(AppConfig.REMINDER_CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    AppConfig.REMINDER_CHANNEL_ID,
                    context.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notif_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}
