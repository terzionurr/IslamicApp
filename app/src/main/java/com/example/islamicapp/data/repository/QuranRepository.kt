package com.example.islamicapp.data.repository

import com.example.islamicapp.data.remote.AyahApiService
import com.example.islamicapp.data.remote.dto.JuzDetailResponse
import com.example.islamicapp.data.remote.dto.QuranSurahResponse
import com.example.islamicapp.data.remote.dto.SurahDetailResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuranRepository @Inject constructor(
    private val apiService: AyahApiService
) {
    suspend fun getAllSurahs(): QuranSurahResponse {
        return apiService.getAllSurahs()
    }

    suspend fun getSurahDetails(surahNumber: Int): SurahDetailResponse {
        return apiService.getSurahDetails(surahNumber)
    }

    suspend fun getJuzArabic(juzNumber: Int) = apiService.getJuzArabic(juzNumber)
    
    suspend fun getJuzTurkish(juzNumber: Int) = apiService.getJuzTurkish(juzNumber)
}
