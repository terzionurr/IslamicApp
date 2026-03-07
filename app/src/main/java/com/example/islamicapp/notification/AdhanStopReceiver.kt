package com.example.islamicapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.islamicapp.notification.NotificationHelper

class AdhanStopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Accessing the static/singleton helper to stop sound
        NotificationHelper.stopAdhan()
    }
}
