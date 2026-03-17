package com.trzonur.islamicapp.data.remote.dto

data class SurahDetailResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDto> // [0] = Arabic, [1] = Turkish
)

data class SurahEditionDto(
    val number: Int, // Surah Number
    val name: String,
    val englishName: String,
    val ayahs: List<AyahTextDto>
)

data class AyahTextDto(
    val numberInSurah: Int,
    val juz: Int,
    val text: String
)
