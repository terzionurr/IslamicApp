package com.example.islamicapp.data.remote

import com.example.islamicapp.data.remote.dto.AyahResponseDto
import com.example.islamicapp.data.remote.dto.JuzDetailResponse
import com.example.islamicapp.data.remote.dto.SingleJuzDetailResponse
import com.example.islamicapp.data.remote.dto.QuranSurahResponse
import com.example.islamicapp.data.remote.dto.SurahDetailResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface AyahApiService {
    @GET("v1/ayah/random/tr.diyanet")
    suspend fun getRandomAyah(): AyahResponseDto

    @GET("v1/surah")
    suspend fun getAllSurahs(): QuranSurahResponse

    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,tr.diyanet")
    suspend fun getSurahDetails(
        @Path("surahNumber") surahNumber: Int
    ): SurahDetailResponse

    @GET("v1/juz/{juzNumber}/quran-uthmani")
    suspend fun getJuzArabic(
        @Path("juzNumber") juzNumber: Int
    ): SingleJuzDetailResponse

    @GET("v1/juz/{juzNumber}/tr.diyanet")
    suspend fun getJuzTurkish(
        @Path("juzNumber") juzNumber: Int
    ): SingleJuzDetailResponse
}
