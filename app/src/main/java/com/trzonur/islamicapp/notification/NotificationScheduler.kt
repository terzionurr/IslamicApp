package com.trzonur.islamicapp.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.trzonur.islamicapp.data.NotificationPreferences
import java.util.Calendar

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationScheduler @Inject constructor(private val context: Context) {

    private val alarmManager: AlarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun hasExactAlarmPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return alarmManager.canScheduleExactAlarms()
        }
        return true
    }

    fun checkAndRequestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent: Intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    fun scheduleNotifications(settings: NotificationPreferences.NotificationSettings) {
        cancelAllNotifications()
        if (!hasExactAlarmPermission()) {
            Log.w("NotificationScheduler", "Skipping scheduling: Exact alarm permission missing")
            return
        }
        schedulePrayerAlarmIfEnabled(settings.imsak, "IMSAK", 10, 11)
        schedulePrayerAlarmIfEnabled(settings.ogle, "OGLE", 30, 31)
        schedulePrayerAlarmIfEnabled(settings.ikindi, "IKINDI", 40, 41)
        schedulePrayerAlarmIfEnabled(settings.aksam, "AKSAM", 50, 51)
        schedulePrayerAlarmIfEnabled(settings.yatsi, "YATSI", 60, 61)
    }

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleDailyDuaNotifications() {
        if (!hasExactAlarmPermission()) {
            Log.w("NotificationScheduler", "Skipping dualar: Exact alarm permission missing")
            return
        }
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
        val pendingIntent: PendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        Log.d("NotificationScheduler", "Scheduling Dua Alarm for: ${calendar.time} (Millis: ${calendar.timeInMillis})")
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                } else {
                    checkAndRequestExactAlarmPermission()
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            Log.e("NotificationScheduler", "SecurityException while scheduling exact alarm", e)
            checkAndRequestExactAlarmPermission()
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        } catch (e: Exception) {
            Log.e("NotificationScheduler", "Error scheduling alarm", e)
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
        // If reminderMinutes > 0, we subtract it from the calendar time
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
        val pendingIntent: PendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        Log.d("NotificationScheduler", "Scheduling Prayer Alarm ($type) for: ${calendar.time} (Millis: ${calendar.timeInMillis})")
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                } else {
                    checkAndRequestExactAlarmPermission()
                    // Fallback but request permission for next time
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
        } catch (e: SecurityException) {
            Log.e("NotificationScheduler", "SecurityException while scheduling exact prayer alarm", e)
            checkAndRequestExactAlarmPermission()
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (e: Exception) {
            Log.e("NotificationScheduler", "Error scheduling prayer alarm", e)
            // Ultimate fallback to avoid crash
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAllNotifications() {
        // Base and reminder codes for all 5 prayers (Imsak, Ogle, Ikindi, Aksam, Yatsi)
        // Gunes (20, 21) is removed.
        val codes: List<Int> = listOf(10, 11, 30, 31, 40, 41, 50, 51, 60, 61)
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
        val parts: List<String> = time.split(":")
        if (parts.size < 2) {
            // Fallback to a safe default if parsing fails
            return Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }
        val hours: Int = parts[0].toIntOrNull() ?: 0
        val minutes: Int = parts[1].toIntOrNull() ?: 0
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hours)
            set(Calendar.MINUTE, minutes)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}
