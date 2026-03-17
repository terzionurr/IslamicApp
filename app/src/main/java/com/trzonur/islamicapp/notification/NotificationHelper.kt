package com.trzonur.islamicapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.app.PendingIntent
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.trzonur.islamicapp.R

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
        
        private var mediaPlayer: MediaPlayer? = null

        fun stopAdhan() {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
            mediaPlayer = null
        }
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
                // Sound removed from channel to use manual MediaPlayer with Stop button
                setSound(null, null) 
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
        if (!isSilent) {
            startAdhanSound()
        }

        val stopIntent = Intent(context, AdhanStopReceiver::class.java)
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, ADHAN_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(0, "KAPAT", stopPendingIntent)

        if (isSilent) {
            builder.setSilent(true)
            builder.setChannelId(REMINDER_CHANNEL_ID)
        }

        notificationManager.notify(ADHAN_NOTIFICATION_ID, builder.build())
    }

    private fun startAdhanSound() {
        stopAdhan() // Clear any existing
        try {
            val adhanAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            mediaPlayer = MediaPlayer().apply {
                setDataSource(context, Uri.parse("android.resource://${context.packageName}/${R.raw.ezan_short}"))
                setAudioAttributes(adhanAttributes)
                isLooping = false
                prepare()
                start()
                setOnCompletionListener { stopAdhan() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
