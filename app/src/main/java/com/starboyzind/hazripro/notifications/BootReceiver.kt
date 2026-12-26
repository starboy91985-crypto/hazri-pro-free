package com.starboyzind.hazripro.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.starboyzind.hazripro.data.db.HazriDatabase
import com.starboyzind.hazripro.data.db.UserSettingsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settings = HazriDatabase.getInstance(context).settingsDao().getSettings()
                        ?: UserSettingsEntity()
                    ReminderScheduler.scheduleAll(context, settings)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
