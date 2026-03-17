package com.trzonur.islamicapp.data.repository

import com.trzonur.islamicapp.data.remote.AyahApiService
import com.trzonur.islamicapp.data.remote.DiyanetApiService
import com.trzonur.islamicapp.data.remote.WeatherApiService
import com.trzonur.islamicapp.data.remote.dto.AyahDto
import com.trzonur.islamicapp.data.remote.dto.IlceDto
import com.trzonur.islamicapp.data.remote.dto.SehirDto
import com.trzonur.islamicapp.data.remote.dto.VakitDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrayerTimeRepository @Inject constructor(
    private val diyanetApiService: DiyanetApiService,
    private val weatherApiService: WeatherApiService,
    private val ayahApiService: AyahApiService
) {

    suspend fun fetchWeather(cityName: String): String? = runCatching {
        weatherApiService.getWeather(cityName)
    }.getOrNull()

    suspend fun fetchCities(): List<SehirDto> = diyanetApiService.fetchCities()

    suspend fun fetchDistricts(cityId: String): List<IlceDto> =
        diyanetApiService.fetchDistricts(cityId)

    suspend fun fetchTodayPrayer(districtId: String): VakitDto? {
        val allTimes = diyanetApiService.fetchPrayerTimes(districtId)
        val todayString = buildTodayString()
        return allTimes.firstOrNull { it.miladiTarihKisa == todayString }
    }

    private fun buildTodayString(): String {
        val formatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        return formatter.format(Date())
    }

    suspend fun fetchRandomAyah(): AyahDto? = runCatching {
        ayahApiService.getRandomAyah().data
    }.getOrNull()
}
