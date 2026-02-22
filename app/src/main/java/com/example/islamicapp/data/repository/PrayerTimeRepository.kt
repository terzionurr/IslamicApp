package com.example.islamicapp.data.repository

import com.example.islamicapp.data.remote.RetrofitInstance
import com.example.islamicapp.data.remote.dto.IlceDto
import com.example.islamicapp.data.remote.dto.SehirDto
import com.example.islamicapp.data.remote.dto.VakitDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerTimeRepository {

    private val apiService = RetrofitInstance.diyanetApiService
    private val weatherService = RetrofitInstance.weatherApiService

    suspend fun fetchWeather(cityName: String): String? = runCatching {
        weatherService.getWeather(cityName)
    }.getOrNull()

    suspend fun fetchCities(): List<SehirDto> = apiService.fetchCities()

    suspend fun fetchDistricts(cityId: String): List<IlceDto> =
        apiService.fetchDistricts(cityId)

    suspend fun fetchTodayPrayer(districtId: String): VakitDto? {
        val allTimes = apiService.fetchPrayerTimes(districtId)
        val todayString = buildTodayString()
        return allTimes.firstOrNull { it.miladiTarihKisa == todayString }
    }

    private fun buildTodayString(): String {
        val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        return formatter.format(Date())
    }
}
