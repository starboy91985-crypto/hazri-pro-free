package com.starboyzind.hazripro.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.starboyzind.hazripro.data.db.UserSettingsEntity
import java.util.Calendar

object ReminderScheduler {

    private const val REQ_LUNCH = 2001
    private const val REQ_CHHUTTI = 2002
    private const val REQ_CHECKIN = 2003

    fun scheduleAll(context: Context, settings: UserSettingsEntity) {
        ReminderReceiver.createNotificationChannel(context)

        if (settings.lunchReminderEnabled) {
            scheduleDaily(
                context = context,
                requestCode = REQ_LUNCH,
                type = ReminderReceiver.TYPE_LUNCH,
                minutesOfDay = settings.lunchTimeMinutes
            )
        } else {
            cancel(context, REQ_LUNCH, ReminderReceiver.TYPE_LUNCH)
        }

        if (settings.chhuttiReminderEnabled) {
            scheduleDaily(
                context = context,
                requestCode = REQ_CHHUTTI,
                type = ReminderReceiver.TYPE_CHHUTTI,
                minutesOfDay = settings.defaultOutMinutes
            )
        } else {
            cancel(context, REQ_CHHUTTI, ReminderReceiver.TYPE_CHHUTTI)
        }

        if (settings.checkInReminderEnabled) {
            scheduleDaily(
                context = context,
                requestCode = REQ_CHECKIN,
                type = ReminderReceiver.TYPE_CHECKIN,
                minutesOfDay = settings.defaultInMinutes
            )
        } else {
            cancel(context, REQ_CHECKIN, ReminderReceiver.TYPE_CHECKIN)
        }
    }

    private fun scheduleDaily(
        context: Context,
        requestCode: Int,
        type: String,
        minutesOfDay: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val hour = (minutesOfDay / 60).coerceIn(0, 23)
        val minute = (minutesOfDay % 60).coerceIn(0, 59)

        val now = Calendar.getInstance()
        val trigger = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            trigger.timeInMillis,
            pendingIntent
        )
    }

    private fun cancel(context: Context, requestCode: Int, type: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_REMINDER_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }
}
