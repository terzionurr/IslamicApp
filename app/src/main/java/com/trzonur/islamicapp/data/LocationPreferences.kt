package com.trzonur.islamicapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.locationDataStore by preferencesDataStore(name = "location_prefs_v2")

private val gson = Gson()

data class SavedCityEntry(
    val cityId: String,
    val cityName: String,
    val districtId: String,
    val districtName: String,
    val isCurrentLocation: Boolean = false
)

class LocationPreferences(private val context: Context) {

    private object Keys {
        val CITIES_JSON = stringPreferencesKey("saved_cities_json")
        val ACTIVE_CITY_ID = stringPreferencesKey("active_city_id")
    }

    val savedCitiesFlow: Flow<List<SavedCityEntry>> = context.locationDataStore.data.map { prefs ->
        val json = prefs[Keys.CITIES_JSON] ?: return@map emptyList()
        val type = object : TypeToken<List<SavedCityEntry>>() {}.type
        runCatching { gson.fromJson<List<SavedCityEntry>>(json, type) }.getOrDefault(emptyList())
    }

    val activeCityIdFlow: Flow<String> = context.locationDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_CITY_ID] ?: ""
    }

    suspend fun addCity(entry: SavedCityEntry) {
        context.locationDataStore.edit { prefs ->
            val current = deserializeCities(prefs[Keys.CITIES_JSON])
            val isFirst = current.isEmpty()
            val alreadyExists = current.any { it.districtId == entry.districtId }
            if (alreadyExists) return@edit
            val updated = current + entry
            prefs[Keys.CITIES_JSON] = gson.toJson(updated)
            if (isFirst) prefs[Keys.ACTIVE_CITY_ID] = entry.cityId + "_" + entry.districtId
        }
    }

    suspend fun removeCity(districtId: String) {
        context.locationDataStore.edit { prefs ->
            val current = deserializeCities(prefs[Keys.CITIES_JSON])
            val updated = current.filter { it.districtId != districtId }
            prefs[Keys.CITIES_JSON] = gson.toJson(updated)
            val activeId = prefs[Keys.ACTIVE_CITY_ID] ?: ""
            if (activeId.endsWith("_$districtId")) {
                prefs[Keys.ACTIVE_CITY_ID] = updated.firstOrNull()
                    ?.let { it.cityId + "_" + it.districtId } ?: ""
            }
        }
    }

    suspend fun setActiveCity(cityId: String, districtId: String) {
        context.locationDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CITY_ID] = "${cityId}_${districtId}"
        }
    }

    suspend fun markCurrentLocationCity(districtId: String) {
        context.locationDataStore.edit { prefs ->
            val current = deserializeCities(prefs[Keys.CITIES_JSON])
            val updated = current.map { it.copy(isCurrentLocation = it.districtId == districtId) }
            prefs[Keys.CITIES_JSON] = gson.toJson(updated)
        }
    }

    private fun deserializeCities(json: String?): List<SavedCityEntry> {
        if (json.isNullOrBlank()) return emptyList()
        val type = object : TypeToken<List<SavedCityEntry>>() {}.type
        return runCatching { gson.fromJson<List<SavedCityEntry>>(json, type) }.getOrDefault(emptyList())
    }
}
