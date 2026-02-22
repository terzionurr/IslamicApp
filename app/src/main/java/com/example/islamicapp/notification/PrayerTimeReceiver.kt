package com.example.islamicapp.notification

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

        when (type) {
            "IFTAR" -> {
                notificationHelper.showAdhanNotification(
                    title = "İftar Vakti",
                    message = "Hayırlı İftarlar. Allah kabul etsin.",
                    isSilent = isSilent
                )
            }
            "SAHUR" -> {
                notificationHelper.showAdhanNotification(
                    title = "Sahur Vakti",
                    message = "Hayırlı Sahurlar. Niyetiniz kabul olsun.",
                    isSilent = isSilent
                )
            }
            "REMINDER_IFTAR" -> {
                notificationHelper.showReminderNotification(
                    title = "İftara Az Kaldı",
                    message = "İftara $minutes dakika kaldı. Hazırlıklarınızı tamamlayabilirsiniz."
                )
            }
            "REMINDER_SAHUR" -> {
                notificationHelper.showReminderNotification(
                    title = "Sahura Az Kaldı",
                    message = "Sahura $minutes dakika kaldı. Bereketli bir sahur dileriz."
                )
            }
        }
    }
}
