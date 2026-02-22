package com.example.islamicapp.ui.home

import android.os.Build

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.example.islamicapp.data.LocationPreferences
import com.example.islamicapp.data.SavedCityEntry
import com.example.islamicapp.data.remote.dto.IlceDto
import com.example.islamicapp.data.remote.dto.SehirDto
import com.example.islamicapp.data.remote.dto.VakitDto
import com.example.islamicapp.data.repository.PrayerTimeRepository
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.example.islamicapp.data.NotificationPreferences
import com.example.islamicapp.notification.NotificationScheduler

data class CountdownState(
    val label: String,
    val remainingTime: String,
    val subLabel: String,
    val progressFraction: Float
)


@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val repository: PrayerTimeRepository,
    private val notificationScheduler: NotificationScheduler
) : AndroidViewModel(application) {

    private val locationPreferences = LocationPreferences(application)
    private val notificationPreferences = NotificationPreferences(application)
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

    val savedCities: StateFlow<List<SavedCityEntry>> = locationPreferences.savedCitiesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCity: StateFlow<SavedCityEntry?> = combine(
        locationPreferences.savedCitiesFlow,
        locationPreferences.activeCityIdFlow
    ) { cities, activeId ->
        cities.firstOrNull { "${it.cityId}_${it.districtId}" == activeId } ?: cities.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _todayPrayer = MutableStateFlow<VakitDto?>(null)
    val todayPrayer: StateFlow<VakitDto?> = _todayPrayer.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _countdownState = MutableStateFlow(
        CountdownState(
            label = "Şehir Seçin",
            remainingTime = "--:--:--",
            subLabel = "",
            progressFraction = 0f
        )
    )
    val countdownState: StateFlow<CountdownState> = _countdownState.asStateFlow()

    private val _currentDateText = MutableStateFlow("")
    val currentDateText: StateFlow<String> = _currentDateText.asStateFlow()

    private val _weatherTemperature = MutableStateFlow<String?>(null)
    val weatherTemperature: StateFlow<String?> = _weatherTemperature.asStateFlow()

    init {
        loadInitialData()
        startRealTimeClock()
        detectCurrentLocation()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _isLoading.value = true
            runCatching { repository.fetchCities() }
                .onSuccess { cityList ->
                    _cities.value = cityList
                }
                .onFailure { _errorMessage.value = "Şehirler yüklenemedi" }
            
            _isLoading.value = false
        }

        viewModelScope.launch {
            activeCity.collect { city ->
                city?.let { 
                    fetchPrayerTimes(it.districtId)
                    fetchWeather(it.cityName)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun detectCurrentLocation() {
        viewModelScope.launch {
            runCatching {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    location?.let {
                        val geocoder = Geocoder(getApplication(), Locale("tr"))
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            geocoder.getFromLocation(it.latitude, it.longitude, 1) { addresses ->
                                handleAddressResult(addresses)
                            }
                        } else {
                            @Suppress("DEPRECATION")
                            val addresses = geocoder.getFromLocation(it.latitude, it.longitude, 1)
                            handleAddressResult(addresses)
                        }
                    }
                }
            }
        }
    }

    private fun handleAddressResult(addresses: List<android.location.Address>?) {
        val cityName = addresses?.firstOrNull()?.adminArea?.uppercase(Locale("tr"))
        
        viewModelScope.launch {
            val cities = savedCities.value
            val matchingCity = cities.firstOrNull { it.cityName == cityName }
            if (matchingCity != null) {
                locationPreferences.markCurrentLocationCity(matchingCity.districtId)
            } else {
                locationPreferences.markCurrentLocationCity("")
            }
        }
    }

    private fun startRealTimeClock() {
        viewModelScope.launch {
            while (true) {
                updateCurrentDate()
                updateCountdown()
                delay(1000L)
            }
        }
    }

    private fun updateCurrentDate() {
        val formatter = SimpleDateFormat("dd MMMM yyyy EEEE", Locale("tr"))
        _currentDateText.value = formatter.format(Date())
    }

    private fun updateCountdown() {
        val prayer = _todayPrayer.value ?: return
        val now = Calendar.getInstance()
        val imsakMinutes = parseTimeToMinutes(prayer.imsak)
        val aksamMinutes = parseTimeToMinutes(prayer.aksam)
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val isBeforeIftar = nowMinutes in imsakMinutes until aksamMinutes
        if (isBeforeIftar) {
            val remainingMinutes = aksamMinutes - nowMinutes
            val totalMinutes = aksamMinutes - imsakMinutes
            val elapsed = totalMinutes - remainingMinutes
            val fraction = elapsed.toFloat() / totalMinutes.coerceAtLeast(1)
            _countdownState.value = CountdownState(
                label = "İFTARA KALAN",
                remainingTime = formatCountdown(prayer.aksam),
                subLabel = "Sahur: ${prayer.imsak}",
                progressFraction = fraction.coerceIn(0f, 1f)
            )
        } else {
            val remainingMinutes = if (nowMinutes >= aksamMinutes) {
                (24 * 60 - nowMinutes) + imsakMinutes
            } else {
                imsakMinutes - nowMinutes
            }
            val totalMinutes = (24 * 60 - aksamMinutes) + imsakMinutes
            val elapsed = totalMinutes - remainingMinutes
            val fraction = elapsed.toFloat() / totalMinutes.coerceAtLeast(1)
            _countdownState.value = CountdownState(
                label = "SAHURA KALAN",
                remainingTime = formatCountdown(prayer.imsak),
                subLabel = "İftar: ${prayer.aksam}",
                progressFraction = fraction.coerceIn(0f, 1f)
            )
        }
    }

    private fun parseTimeToMinutes(timeString: String): Int {
        val parts = timeString.split(":")
        if (parts.size != 2) return 0
        val hours = parts[0].toIntOrNull() ?: 0
        val minutes = parts[1].toIntOrNull() ?: 0
        return hours * 60 + minutes
    }

    private fun formatCountdown(targetTimeString: String): String {
        val targetMinutes = parseTimeToMinutes(targetTimeString)
        val now = Calendar.getInstance()
        val nowTotalSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600 +
                now.get(Calendar.MINUTE) * 60 +
                now.get(Calendar.SECOND)
        val targetSeconds = targetMinutes * 60
        val remainingSeconds = if (targetSeconds > nowTotalSeconds) {
            targetSeconds - nowTotalSeconds
        } else {
            24 * 3600 - nowTotalSeconds + targetSeconds
        }
        val hours = remainingSeconds / 3600
        val minutes = (remainingSeconds % 3600) / 60
        val seconds = remainingSeconds % 60
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }

    fun selectCity(city: SehirDto) {
        _selectedCity.value = city
        _selectedDistrict.value = null
        viewModelScope.launch {
            runCatching { repository.fetchDistricts(city.sehirId) }
                .onSuccess { _districts.value = it }
                .onFailure { _errorMessage.value = "İlçeler yüklenemedi" }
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
                    districtName = district.ilceAdi
                )
            )
            // Reset selection
            _selectedCity.value = null
            _selectedDistrict.value = null
            _districts.value = emptyList()
        }
    }

    fun switchCity(entry: SavedCityEntry) {
        viewModelScope.launch {
            locationPreferences.setActiveCity(entry.cityId, entry.districtId)
            fetchPrayerTimes(entry.districtId)
            fetchWeather(entry.cityName)
        }
    }

    fun removeCity(districtId: String) {
        viewModelScope.launch {
            locationPreferences.removeCity(districtId)
        }
    }

    private fun fetchPrayerTimes(districtId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            runCatching { repository.fetchTodayPrayer(districtId) }
                .onSuccess { prayer ->
                    _todayPrayer.value = prayer
                    updateCountdown()
                    
                    // Update notification times
                    prayer?.let {
                        // Basic format validation: hh:mm
                        if (it.aksam.contains(":") && it.imsak.contains(":")) {
                            val currentSettings = notificationPreferences.settingsFlow.first()
                            val newSettings = currentSettings.copy(
                                iftarTime = it.aksam,
                                sahurTime = it.imsak
                            )
                            notificationPreferences.saveSettings(newSettings)
                            notificationScheduler.scheduleNotifications(newSettings)
                        }
                    }
                }
                .onFailure { _errorMessage.value = "Vakitler yüklenemedi" }
            _isLoading.value = false
        }
    }

    private fun fetchWeather(cityName: String) {
        viewModelScope.launch {
            runCatching { repository.fetchWeather(cityName) }
                .onSuccess { temp ->
                    // wttr.in usually returns something like "+12°C"
                    // We can clean it up if needed. The user just wants "derecesini".
                    _weatherTemperature.value = temp?.trim()?.replace("+", "")
                }
                .onFailure { _weatherTemperature.value = null }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
