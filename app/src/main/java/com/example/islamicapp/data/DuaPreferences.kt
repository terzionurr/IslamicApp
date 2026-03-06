package com.example.islamicapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dualarDataStore by preferencesDataStore(name = "dualar_preferences")

class DuaPreferences(private val context: Context) {

    private val FAVORITES_KEY = stringSetPreferencesKey("favorite_dualar")

    val favoriteDualarFlow: Flow<Set<String>> = context.dualarDataStore.data
        .map { preferences ->
            preferences[FAVORITES_KEY] ?: emptySet()
        }

    suspend fun toggleFavorite(duaTitle: String) {
        context.dualarDataStore.edit { preferences ->
            val currentFavorites = preferences[FAVORITES_KEY] ?: emptySet()
            val newFavorites = currentFavorites.toMutableSet()
            if (newFavorites.contains(duaTitle)) {
                newFavorites.remove(duaTitle)
            } else {
                newFavorites.add(duaTitle)
            }
            preferences[FAVORITES_KEY] = newFavorites
        }
    }
}
