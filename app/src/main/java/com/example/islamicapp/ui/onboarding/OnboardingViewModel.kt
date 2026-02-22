package com.example.islamicapp.ui.onboarding

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.islamicapp.data.LocationPreferences
import com.example.islamicapp.data.SavedCityEntry
import com.example.islamicapp.data.remote.dto.IlceDto
import com.example.islamicapp.data.remote.dto.SehirDto
import com.example.islamicapp.data.repository.PrayerTimeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    application: Application,
    private val repository: PrayerTimeRepository
) : AndroidViewModel(application) {

    private val locationPreferences = LocationPreferences(application)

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
            runCatching { repository.fetchCities() }
                .onSuccess { _cities.value = it }
        }
    }

    fun selectCity(city: SehirDto) {
        _selectedCity.value = city
        _selectedDistrict.value = null
        viewModelScope.launch {
            runCatching { repository.fetchDistricts(city.sehirId) }
                .onSuccess { _districts.value = it }
        }
    }

    fun selectDistrict(district: IlceDto) {
        _selectedDistrict.value = district
    }

    fun saveLocationAndComplete(onComplete: () -> Unit) {
        val city = _selectedCity.value ?: return
        val district = _selectedDistrict.value ?: return
        
        viewModelScope.launch {
            locationPreferences.addCity(
                SavedCityEntry(
                    cityId = city.sehirId,
                    cityName = city.sehirAdi,
                    districtId = district.ilceId,
                    districtName = district.ilceAdi
                )
            )
            onComplete()
        }
    }
}
