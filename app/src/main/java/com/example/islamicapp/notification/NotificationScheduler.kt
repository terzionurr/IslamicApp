package com.example.islamicapp.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.islamicapp.data.NotificationPreferences
import com.example.islamicapp.notification.DuaNotificationReceiver
import java.util.Calendar

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationScheduler @Inject constructor(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleNotifications(settings: NotificationPreferences.NotificationSettings) {
        cancelAllNotifications()

        schedulePrayerAlarmIfEnabled(settings.imsak, "IMSAK", 10, 11)
        schedulePrayerAlarmIfEnabled(settings.gunes, "GUNES", 20, 21)
        schedulePrayerAlarmIfEnabled(settings.ogle, "OGLE", 30, 31)
        schedulePrayerAlarmIfEnabled(settings.ikindi, "IKINDI", 40, 41)
        schedulePrayerAlarmIfEnabled(settings.aksam, "AKSAM", 50, 51)
        schedulePrayerAlarmIfEnabled(settings.yatsi, "YATSI", 60, 61)
    }

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleDailyDuaNotifications() {
        scheduleDuaAlarm(10, 0, DuaNotificationReceiver.TYPE_SABAH, 200)
        scheduleDuaAlarm(13, 30, DuaNotificationReceiver.TYPE_AYET, 202)
        scheduleDuaAlarm(22, 0, DuaNotificationReceiver.TYPE_AKSAM, 201)
    }

    fun cancelDailyDuaNotifications() {
        listOf(200, 201, 202).forEach { code ->
            val intent = Intent(context, DuaNotificationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context, code, intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent?.let { alarmManager.cancel(it) }
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleDuaAlarm(hour: Int, minute: Int, type: String, requestCode: Int) {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, DuaNotificationReceiver::class.java).apply {
            putExtra(DuaNotificationReceiver.EXTRA_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
        } catch (e: Exception) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }

    private fun schedulePrayerAlarmIfEnabled(
        alarm: NotificationPreferences.PrayerAlarm,
        type: String,
        baseReqCode: Int,
        reminderReqCode: Int
    ) {
        if (!alarm.isEnabled) return

        // 1. Exact Time Alarm
        scheduleAlarm(alarm.time, type, alarm.isSilent, 0, baseReqCode)

        // 2. Reminder Alarm
        if (alarm.reminderMinutes > 0) {
            scheduleAlarm(alarm.time, "REMINDER_$type", alarm.isSilent, alarm.reminderMinutes, reminderReqCode)
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleAlarm(
        time: String, 
        type: String, 
        isSilent: Boolean, 
        reminderMinutes: Int = 0,
        requestCode: Int
    ) {
        val calendar = parseTimeToCalendar(time)
        // User requirement: Default prayer time triggers 0 minute before Adhan (at the time)
        val offset = reminderMinutes
        calendar.add(Calendar.MINUTE, -offset)

        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        val intent = Intent(context, PrayerTimeReceiver::class.java).apply {
            putExtra("type", type)
            putExtra("is_silent", isSilent)
            putExtra("minutes", reminderMinutes)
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
        // Base and reminder codes for all 6 prayers
        val codes = listOf(10, 11, 20, 21, 30, 31, 40, 41, 50, 51, 60, 61)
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
