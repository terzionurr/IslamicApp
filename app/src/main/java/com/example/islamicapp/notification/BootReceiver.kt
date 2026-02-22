package com.example.islamicapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.islamicapp.data.NotificationPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        
        val preferences = NotificationPreferences(context)
        scope.launch {
            val settings = preferences.settingsFlow.first()
            NotificationScheduler(context).scheduleNotifications(settings)
        }
    }
}
