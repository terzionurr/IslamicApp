package com.example.islamicapp.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.islamicapp.data.NotificationPreferences
import java.util.Calendar

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationScheduler @Inject constructor(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleNotifications(settings: NotificationPreferences.NotificationSettings) {
        cancelAllNotifications()

        if (settings.isIftarEnabled) {
            scheduleAlarm(settings.iftarTime, "IFTAR", settings.isSilent)
            if (settings.reminderMinutes > 0) {
                scheduleAlarm(settings.iftarTime, "REMINDER_IFTAR", settings.isSilent, settings.reminderMinutes)
            }
        }

        if (settings.isSahurEnabled) {
            scheduleAlarm(settings.sahurTime, "SAHUR", settings.isSilent)
            if (settings.reminderMinutes > 0) {
                scheduleAlarm(settings.sahurTime, "REMINDER_SAHUR", settings.isSilent, settings.reminderMinutes)
            }
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleAlarm(time: String, type: String, isSilent: Boolean, reminderMinutes: Int = 0) {
        val calendar = parseTimeToCalendar(time)
        if (reminderMinutes > 0) {
            calendar.add(Calendar.MINUTE, -reminderMinutes)
        }

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        val intent = Intent(context, PrayerTimeReceiver::class.java).apply {
            putExtra("type", type)
            putExtra("is_silent", isSilent)
            putExtra("minutes", reminderMinutes)
        }

        val requestCode = when (type) {
            "IFTAR" -> 10
            "SAHUR" -> 20
            "REMINDER_IFTAR" -> 30
            "REMINDER_SAHUR" -> 40
            else -> type.hashCode()
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    // Fallback to non-exact but power-safe alarm
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Ultimate fallback to avoid crash
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAllNotifications() {
        val codes = listOf(10, 20, 30, 40)
        codes.forEach { code ->
            val intent = Intent(context, PrayerTimeReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let { alarmManager.cancel(it) }
        }
    }

    private fun parseTimeToCalendar(time: String): Calendar {
        val parts = time.split(":")
        if (parts.size < 2) {
            // Fallback to a safe default if parsing fails
            return Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        
        val hours = parts[0].toIntOrNull() ?: 0
        val minutes = parts[1].toIntOrNull() ?: 0

        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}
