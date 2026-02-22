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
        val IS_IFTAR_ENABLED = booleanPreferencesKey("is_iftar_enabled")
        val IS_SAHUR_ENABLED = booleanPreferencesKey("is_sahur_enabled")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        val IS_SILENT = booleanPreferencesKey("is_silent")
        val IFTAR_TIME = stringPreferencesKey("iftar_time")
        val SAHUR_TIME = stringPreferencesKey("sahur_time")
    }

    data class NotificationSettings(
        val isIftarEnabled: Boolean = true,
        val isSahurEnabled: Boolean = true,
        val reminderMinutes: Int = 120,
        val isSilent: Boolean = false,
        val iftarTime: String = "19:45",
        val sahurTime: String = "04:15"
    )

    val settingsFlow: Flow<NotificationSettings> = context.dataStore.data.map { prefs ->
        NotificationSettings(
            isIftarEnabled = prefs[Keys.IS_IFTAR_ENABLED] ?: true,
            isSahurEnabled = prefs[Keys.IS_SAHUR_ENABLED] ?: true,
            reminderMinutes = prefs[Keys.REMINDER_MINUTES] ?: 120,
            isSilent = prefs[Keys.IS_SILENT] ?: false,
            iftarTime = prefs[Keys.IFTAR_TIME] ?: "19:45",
            sahurTime = prefs[Keys.SAHUR_TIME] ?: "04:15"
        )
    }

    suspend fun saveSettings(settings: NotificationSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_IFTAR_ENABLED] = settings.isIftarEnabled
            prefs[Keys.IS_SAHUR_ENABLED] = settings.isSahurEnabled
            prefs[Keys.REMINDER_MINUTES] = settings.reminderMinutes
            prefs[Keys.IS_SILENT] = settings.isSilent
            prefs[Keys.IFTAR_TIME] = settings.iftarTime
            prefs[Keys.SAHUR_TIME] = settings.sahurTime
        }
    }
}
