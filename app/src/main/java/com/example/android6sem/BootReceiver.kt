package com.example.android6sem

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            CoroutineScope(Dispatchers.IO).launch {
                val preferencesManager = PreferencesManager(context)
                val isEnabled = preferencesManager.isReminderEnabled

                // Собираем последнее значение из Flow
                preferencesManager.isReminderEnabled.collect { enabled ->
                    if (enabled) {
                        val scheduler = PillReminderScheduler(context)
                        scheduler.scheduleReminder()
                    }
                }
            }
        }
    }
}