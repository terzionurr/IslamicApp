package com.example.islamicapp.ui.onboarding

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.islamicapp.data.LocationPreferences
import com.example.islamicapp.data.SavedCityEntry
import com.example.islamicapp.data.preferences.OnboardingPreferences
import com.example.islamicapp.data.remote.dto.IlceDto
import com.example.islamicapp.data.remote.dto.SehirDto
import com.example.islamicapp.data.repository.PrayerTimeRepository
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import android.widget.Toast
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    application: Application,
    private val onboardingPreferences: OnboardingPreferences,
    private val repository: PrayerTimeRepository
) : AndroidViewModel(application) {

    private val locationPreferences = LocationPreferences(application)
    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(application)
    }

    private val _cities = MutableStateFlow<List<SehirDto>>(emptyList())
    val cities: StateFlow<List<SehirDto>> = _cities.asStateFlow()

    private val _districts = MutableStateFlow<List<IlceDto>>(emptyList())
    val districts: StateFlow<List<IlceDto>> = _districts.asStateFlow()

    private val _selectedCity = MutableStateFlow<SehirDto?>(null)
    val selectedCity: StateFlow<SehirDto?> = _selectedCity.asStateFlow()

    private val _selectedDistrict = MutableStateFlow<IlceDto?>(null)
    val selectedDistrict: StateFlow<IlceDto?> = _selectedDistrict.asStateFlow()

    private val _isLocationLoading = MutableStateFlow(false)
    val isLocationLoading: StateFlow<Boolean> = _isLocationLoading.asStateFlow()

    private val _onLocationSaved = MutableStateFlow(false)
    val onLocationSaved: StateFlow<Boolean> = _onLocationSaved.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _startDestination = MutableStateFlow<String>("onboarding")
    val startDestination: StateFlow<String> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            onboardingPreferences.isOnboardingCompleted.collect { completed ->
                if (completed) {
                    _startDestination.value = "home"
                } else {
                    _startDestination.value = "onboarding"
                }
                _isLoading.value = false
            }
        }
        fetchCities()
    }

    private fun fetchCities() {
        viewModelScope.launch {
            runCatching { repository.fetchCities() }
                .onSuccess { cityList -> _cities.value = cityList }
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

    fun addSelectedCity() {
        val city = _selectedCity.value ?: return
        val district = _selectedDistrict.value ?: return
        viewModelScope.launch {
            locationPreferences.addCity(
                SavedCityEntry(
                    cityId = city.sehirId,
                    cityName = city.sehirAdi,
                    districtId = district.ilceId,
                    districtName = district.ilceAdi,
                    isCurrentLocation = false
                )
            )
            _onLocationSaved.value = true
        }
    }

    @SuppressLint("MissingPermission")
    fun detectCurrentLocation() {
        _isLocationLoading.value = true
        viewModelScope.launch {
            runCatching {
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            val geocoder = Geocoder(getApplication(), Locale.forLanguageTag("tr-TR"))
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                                    handleAddressResult(addresses)
                                }
                            } else {
                                @Suppress("DEPRECATION")
                                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                handleAddressResult(addresses)
                            }
                        } else {
                            showErrorToast("Konum alınamadı, lütfen manuel seçin.")
                            _isLocationLoading.value = false
                        }
                    }.addOnFailureListener {
                        showErrorToast("Konum alınırken bir hata oluştu.")
                        _isLocationLoading.value = false
                    }
            }.onFailure {
                showErrorToast("Konum servisi hatası.")
                _isLocationLoading.value = false
            }
        }
    }

    private fun handleAddressResult(addresses: List<android.location.Address>?) {
        val address = addresses?.firstOrNull()
        if (address == null) {
            showErrorToast("Adres çözümlenemedi.")
            _isLocationLoading.value = false
            return
        }

        val getNormalized = { name: String? -> name?.uppercase(Locale.forLanguageTag("tr-TR"))?.replace(" PROVINCE", "")?.trim() }
        
        val cityName1 = getNormalized(address.adminArea)
        val cityName2 = getNormalized(address.subAdminArea)
        val cityName3 = getNormalized(address.locality)

        viewModelScope.launch {
            val cityList = _cities.value
            val matchingCity = cityList.firstOrNull { 
                it.sehirAdi == cityName1 || it.sehirAdi == cityName2 || it.sehirAdi == cityName3 ||
                (cityName1 != null && cityName1.contains(it.sehirAdi)) ||
                (cityName2 != null && cityName2.contains(it.sehirAdi))
            }
            
            if (matchingCity != null) {
                // If we found the city, automatically fetch its districts and pick the central/first one to save
                runCatching { repository.fetchDistricts(matchingCity.sehirId) }
                    .onSuccess { dList ->
                        val district = dList.firstOrNull { it.ilceAdi == matchingCity.sehirAdi } ?: dList.firstOrNull()
                        if (district != null) {
                            locationPreferences.addCity(
                                SavedCityEntry(
                                    cityId = matchingCity.sehirId,
                                    cityName = matchingCity.sehirAdi,
                                    districtId = district.ilceId,
                                    districtName = district.ilceAdi,
                                    isCurrentLocation = true
                                )
                            )
                            _onLocationSaved.value = true
                        } else {
                            showErrorToast("İlçe bulunamadı.")
                        }
                        _isLocationLoading.value = false
                    }.onFailure {
                        showErrorToast("İlçeler yüklenemedi.")
                        _isLocationLoading.value = false
                    }
            } else {
                showErrorToast("Şehriniz sistemde bulunamadı ($cityName1), manuel seçin.")
                _isLocationLoading.value = false
            }
        }
    }

    private fun showErrorToast(message: String) {
        viewModelScope.launch {
            Toast.makeText(getApplication(), message, Toast.LENGTH_LONG).show()
        }
    }

    fun saveOnboardingState(completed: Boolean) {
        viewModelScope.launch {
            onboardingPreferences.saveOnboardingState(completed)
        }
    }
}
