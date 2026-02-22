package com.example.islamicapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.islamicapp.R

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(private val context: Context) {

    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val ADHAN_CHANNEL_ID = "adhan_channel"
        const val REMINDER_CHANNEL_ID = "reminder_channel"
        const val ADHAN_NOTIFICATION_ID = 1001
        const val REMINDER_NOTIFICATION_ID = 1002
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // 1. Ezan Kanalı (Sesli)
            val adhanSoundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.ezan_short}")
            val adhanAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val adhanChannel = NotificationChannel(
                ADHAN_CHANNEL_ID,
                "Ezan Bildirimleri",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "İftar ve Sahur vakti ezan okur"
                setSound(adhanSoundUri, adhanAttributes)
                enableVibration(true)
            }

            // 2. Hatırlatıcı Kanalı (Varsayılan Ses/Sessiz)
            val reminderChannel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Hatırlatıcı Bildirimleri",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "İftar ve Sahur öncesi hatırlatma yapar"
            }

            notificationManager.createNotificationChannel(adhanChannel)
            notificationManager.createNotificationChannel(reminderChannel)
        }
    }

    fun showAdhanNotification(title: String, message: String, isSilent: Boolean) {
        val builder = NotificationCompat.Builder(context, ADHAN_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Placeholder, should use a proper icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (isSilent) {
            builder.setSilent(true)
            builder.setChannelId(REMINDER_CHANNEL_ID) // Reuse reminder channel for silent adhan
        }

        notificationManager.notify(ADHAN_NOTIFICATION_ID, builder.build())
    }

    fun showReminderNotification(title: String, message: String) {
        val builder = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify(REMINDER_NOTIFICATION_ID, builder.build())
    }
}
