package com.example.android6sem

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.compose.remote.creation.first
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {

            CoroutineScope(Dispatchers.IO).launch {
                val preferencesManager = PreferencesManager(context)
                val enabled = preferencesManager.isReminderEnabled.first()

                if (enabled) {
                    PillReminderScheduler(context).scheduleReminder()
                }
            }
        }
    }
}