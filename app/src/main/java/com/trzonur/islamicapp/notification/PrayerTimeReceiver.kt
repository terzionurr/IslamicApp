package com.trzonur.islamicapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PrayerTimeReceiver : BroadcastReceiver() {

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra("type") ?: return
        val isSilent = intent.getBooleanExtra("is_silent", false)
        val minutes = intent.getIntExtra("minutes", 0)

        val (title, message) = when {
            type.startsWith("REMINDER_") -> {
                val baseType = type.removePrefix("REMINDER_")
                val prayerName = getPrayerName(baseType)
                Pair(
                    "$prayerName Ezanına Az Kaldı",
                    "$prayerName ezanının okunmasına $minutes dakika kaldı."
                )
            }
            else -> {
                val prayerName = getPrayerName(type)
                Pair(
                    "$prayerName Vakti",
                    "$prayerName ezanı okunuyor. Hayırlı vakitler."
                )
            }
        }

        if (type.startsWith("REMINDER_")) {
            notificationHelper.showReminderNotification(title, message)
        } else {
            notificationHelper.showAdhanNotification(title, message, isSilent)
        }
    }

    private fun getPrayerName(type: String): String {
        return when (type) {
            "IMSAK" -> "İmsak"
            "GUNES" -> "Güneş"
            "OGLE" -> "Öğle"
            "IKINDI" -> "İkindi"
            "AKSAM" -> "Akşam"
            "YATSI" -> "Yatsı"
            else -> "Namaz"
        }
    }
}
