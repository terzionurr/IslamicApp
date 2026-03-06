package com.example.islamicapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.islamicapp.MainActivity
import com.example.islamicapp.R
import org.json.JSONArray

class DuaNotificationReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "dua_daily_channel"
        const val EXTRA_TYPE = "dua_type"
        const val TYPE_SABAH = "SABAH"
        const val TYPE_AKSAM = "AKSAM"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(EXTRA_TYPE) ?: TYPE_SABAH
        val kategori = if (type == TYPE_SABAH) "Sabah Duaları" else "Akşam Duaları"
        val title = if (type == TYPE_SABAH) "Günün Sabah Duası" else "Günün Gece Duası"

        val dua = pickRandomDua(context, kategori) ?: return

        createNotificationChannel(context)
        showNotification(context, title, dua.first, dua.second, type.hashCode())
    }

    private fun pickRandomDua(context: Context, kategori: String): Pair<String, String>? {
        return try {
            val jsonString = context.assets.open("dualar.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val matching = (0 until jsonArray.length())
                .map { jsonArray.getJSONObject(it) }
                .filter { it.getString("kategori") == kategori }
            if (matching.isEmpty()) return null
            val picked = matching[System.currentTimeMillis().toInt().and(0x7FFFFFFF) % matching.size]
            Pair(picked.getString("baslik"), picked.getString("meal"))
        } catch (e: Exception) {
            null
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Günlük Dua Bildirimleri",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Sabah ve akşam günlük dua hatırlatmaları"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun showNotification(
        context: Context,
        title: String,
        duaBaslik: String,
        duaMeal: String,
        notificationId: Int
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("$title: $duaBaslik")
            .setContentText(duaMeal)
            .setStyle(NotificationCompat.BigTextStyle().bigText(duaMeal))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId, notification)
    }
}
