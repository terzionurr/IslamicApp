package com.trzonur.islamicapp.ui.settings

import android.app.Application
import android.os.Build
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.trzonur.islamicapp.data.LocationPreferences
import com.trzonur.islamicapp.data.NotificationPreferences
import com.trzonur.islamicapp.data.SavedCityEntry
import com.trzonur.islamicapp.data.remote.dto.IlceDto
import com.trzonur.islamicapp.data.remote.dto.SehirDto
import com.trzonur.islamicapp.data.repository.PrayerTimeRepository
import com.trzonur.islamicapp.notification.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application,
    private val repository: PrayerTimeRepository,
    private val notificationScheduler: NotificationScheduler
) : AndroidViewModel(application) {

    private val preferences = NotificationPreferences(application)
    private val locationPreferences = LocationPreferences(application)

    val settings: StateFlow<NotificationPreferences.NotificationSettings> = preferences.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = NotificationPreferences.NotificationSettings()
        )

    val savedCities: StateFlow<List<SavedCityEntry>> = locationPreferences.savedCitiesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // For Add City Dialog in Settings
    private val _cities = MutableStateFlow<List<SehirDto>>(emptyList())
    val cities: StateFlow<List<SehirDto>> = _cities.asStateFlow()

    private val _districts = MutableStateFlow<List<IlceDto>>(emptyList())
    val districts: StateFlow<List<IlceDto>> = _districts.asStateFlow()

    private val _selectedCity = MutableStateFlow<SehirDto?>(null)
    val selectedCity: StateFlow<SehirDto?> = _selectedCity.asStateFlow()

    private val _selectedDistrict = MutableStateFlow<IlceDto?>(null)
    val selectedDistrict: StateFlow<IlceDto?> = _selectedDistrict.asStateFlow()

    init {
        loadCities()
    }

    private fun loadCities() {
        viewModelScope.launch {
            runCatching { repository.fetchCities() }.onSuccess { _cities.value = it }
        }
    }

    fun selectCity(city: SehirDto) {
        _selectedCity.value = city
        _selectedDistrict.value = null
        viewModelScope.launch {
            runCatching { repository.fetchDistricts(city.sehirId) }.onSuccess { _districts.value = it }
        }
    }

    fun selectDistrict(district: IlceDto) {
        _selectedDistrict.value = district
    }

    fun addCity() {
        val city = _selectedCity.value ?: return
        val district = _selectedDistrict.value ?: return
        viewModelScope.launch {
            locationPreferences.addCity(
                SavedCityEntry(city.sehirId, city.sehirAdi, district.ilceId, district.ilceAdi)
            )
            _selectedCity.value = null
            _selectedDistrict.value = null
            _districts.value = emptyList()
        }
    }

    fun removeCity(districtId: String) {
        viewModelScope.launch {
            locationPreferences.removeCity(districtId)
        }
    }

    fun saveSettings(newSettings: NotificationPreferences.NotificationSettings) {
        val currentSettings: NotificationPreferences.NotificationSettings = settings.value
        val isEnablingAny: Boolean = (newSettings.imsak.isEnabled && !currentSettings.imsak.isEnabled) ||
                (newSettings.ogle.isEnabled && !currentSettings.ogle.isEnabled) ||
                (newSettings.ikindi.isEnabled && !currentSettings.ikindi.isEnabled) ||
                (newSettings.aksam.isEnabled && !currentSettings.aksam.isEnabled) ||
                (newSettings.yatsi.isEnabled && !currentSettings.yatsi.isEnabled)

        if (isEnablingAny && !notificationScheduler.hasExactAlarmPermission()) {
            Toast.makeText(
                getApplication(),
                "Vakit bildirimlerini açmak için 'Tam Zamanlı Alarm' izni zorunludur. Lütfen yönlendirildiğiniz ekrandan bu izni verin.",
                Toast.LENGTH_LONG
            ).show()
            notificationScheduler.checkAndRequestExactAlarmPermission()
            return
        }

        viewModelScope.launch {
            preferences.saveSettings(newSettings)
            notificationScheduler.scheduleNotifications(newSettings)
            showSaveConfirmation()
        }
    }

    private fun showSaveConfirmation() {
        Toast.makeText(getApplication(), "Ayarlar kaydedildi ✓", Toast.LENGTH_SHORT).show()
    }
}
