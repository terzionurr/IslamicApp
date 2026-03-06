package com.example.islamicapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "notification_settings")

class NotificationPreferences(private val context: Context) {

    private object Keys {
        // İmsak
        val IMSAK_ENABLED = booleanPreferencesKey("imsak_enabled")
        val IMSAK_MINUTES = intPreferencesKey("imsak_minutes")
        val IMSAK_SILENT = booleanPreferencesKey("imsak_silent")
        val IMSAK_TIME = stringPreferencesKey("imsak_time")

        // Güneş
        val GUNES_ENABLED = booleanPreferencesKey("gunes_enabled")
        val GUNES_MINUTES = intPreferencesKey("gunes_minutes")
        val GUNES_SILENT = booleanPreferencesKey("gunes_silent")
        val GUNES_TIME = stringPreferencesKey("gunes_time")

        // Öğle
        val OGLE_ENABLED = booleanPreferencesKey("ogle_enabled")
        val OGLE_MINUTES = intPreferencesKey("ogle_minutes")
        val OGLE_SILENT = booleanPreferencesKey("ogle_silent")
        val OGLE_TIME = stringPreferencesKey("ogle_time")

        // İkindi
        val IKINDI_ENABLED = booleanPreferencesKey("ikindi_enabled")
        val IKINDI_MINUTES = intPreferencesKey("ikindi_minutes")
        val IKINDI_SILENT = booleanPreferencesKey("ikindi_silent")
        val IKINDI_TIME = stringPreferencesKey("ikindi_time")

        // Akşam
        val AKSAM_ENABLED = booleanPreferencesKey("aksam_enabled")
        val AKSAM_MINUTES = intPreferencesKey("aksam_minutes")
        val AKSAM_SILENT = booleanPreferencesKey("aksam_silent")
        val AKSAM_TIME = stringPreferencesKey("aksam_time")

        // Yatsı
        val YATSI_ENABLED = booleanPreferencesKey("yatsi_enabled")
        val YATSI_MINUTES = intPreferencesKey("yatsi_minutes")
        val YATSI_SILENT = booleanPreferencesKey("yatsi_silent")
        val YATSI_TIME = stringPreferencesKey("yatsi_time")
    }

    data class PrayerAlarm(
        val isEnabled: Boolean = true,
        val reminderMinutes: Int = 0,
        val isSilent: Boolean = false,
        val time: String = "00:00"
    )

    data class NotificationSettings(
        val imsak: PrayerAlarm = PrayerAlarm(),
        val gunes: PrayerAlarm = PrayerAlarm(),
        val ogle: PrayerAlarm = PrayerAlarm(),
        val ikindi: PrayerAlarm = PrayerAlarm(),
        val aksam: PrayerAlarm = PrayerAlarm(),
        val yatsi: PrayerAlarm = PrayerAlarm()
    )

    val settingsFlow: Flow<NotificationSettings> = context.dataStore.data.map { prefs ->
        NotificationSettings(
            imsak = PrayerAlarm(
                isEnabled = prefs[Keys.IMSAK_ENABLED] ?: true,
                reminderMinutes = prefs[Keys.IMSAK_MINUTES] ?: 5,
                isSilent = prefs[Keys.IMSAK_SILENT] ?: false,
                time = prefs[Keys.IMSAK_TIME] ?: "04:15"
            ),
            gunes = PrayerAlarm(
                isEnabled = prefs[Keys.GUNES_ENABLED] ?: true,
                reminderMinutes = prefs[Keys.GUNES_MINUTES] ?: 5,
                isSilent = prefs[Keys.GUNES_SILENT] ?: false,
                time = prefs[Keys.GUNES_TIME] ?: "06:00"
            ),
            ogle = PrayerAlarm(
                isEnabled = prefs[Keys.OGLE_ENABLED] ?: true,
                reminderMinutes = prefs[Keys.OGLE_MINUTES] ?: 5,
                isSilent = prefs[Keys.OGLE_SILENT] ?: false,
                time = prefs[Keys.OGLE_TIME] ?: "13:00"
            ),
            ikindi = PrayerAlarm(
                isEnabled = prefs[Keys.IKINDI_ENABLED] ?: true,
                reminderMinutes = prefs[Keys.IKINDI_MINUTES] ?: 5,
                isSilent = prefs[Keys.IKINDI_SILENT] ?: false,
                time = prefs[Keys.IKINDI_TIME] ?: "16:30"
            ),
            aksam = PrayerAlarm(
                isEnabled = prefs[Keys.AKSAM_ENABLED] ?: true,
                reminderMinutes = prefs[Keys.AKSAM_MINUTES] ?: 5,
                isSilent = prefs[Keys.AKSAM_SILENT] ?: false,
                time = prefs[Keys.AKSAM_TIME] ?: "19:40"
            ),
            yatsi = PrayerAlarm(
                isEnabled = prefs[Keys.YATSI_ENABLED] ?: true,
                reminderMinutes = prefs[Keys.YATSI_MINUTES] ?: 5,
                isSilent = prefs[Keys.YATSI_SILENT] ?: false,
                time = prefs[Keys.YATSI_TIME] ?: "21:00"
            )
        )
    }

    suspend fun saveSettings(settings: NotificationSettings) {
        context.dataStore.edit { prefs ->
            // İmsak
            prefs[Keys.IMSAK_ENABLED] = settings.imsak.isEnabled
            prefs[Keys.IMSAK_MINUTES] = settings.imsak.reminderMinutes
            prefs[Keys.IMSAK_SILENT] = settings.imsak.isSilent
            prefs[Keys.IMSAK_TIME] = settings.imsak.time

            // Güneş
            prefs[Keys.GUNES_ENABLED] = settings.gunes.isEnabled
            prefs[Keys.GUNES_MINUTES] = settings.gunes.reminderMinutes
            prefs[Keys.GUNES_SILENT] = settings.gunes.isSilent
            prefs[Keys.GUNES_TIME] = settings.gunes.time

            // Öğle
            prefs[Keys.OGLE_ENABLED] = settings.ogle.isEnabled
            prefs[Keys.OGLE_MINUTES] = settings.ogle.reminderMinutes
            prefs[Keys.OGLE_SILENT] = settings.ogle.isSilent
            prefs[Keys.OGLE_TIME] = settings.ogle.time

            // İkindi
            prefs[Keys.IKINDI_ENABLED] = settings.ikindi.isEnabled
            prefs[Keys.IKINDI_MINUTES] = settings.ikindi.reminderMinutes
            prefs[Keys.IKINDI_SILENT] = settings.ikindi.isSilent
            prefs[Keys.IKINDI_TIME] = settings.ikindi.time

            // Akşam
            prefs[Keys.AKSAM_ENABLED] = settings.aksam.isEnabled
            prefs[Keys.AKSAM_MINUTES] = settings.aksam.reminderMinutes
            prefs[Keys.AKSAM_SILENT] = settings.aksam.isSilent
            prefs[Keys.AKSAM_TIME] = settings.aksam.time

            // Yatsı
            prefs[Keys.YATSI_ENABLED] = settings.yatsi.isEnabled
            prefs[Keys.YATSI_MINUTES] = settings.yatsi.reminderMinutes
            prefs[Keys.YATSI_SILENT] = settings.yatsi.isSilent
            prefs[Keys.YATSI_TIME] = settings.yatsi.time
        }
    }
}
