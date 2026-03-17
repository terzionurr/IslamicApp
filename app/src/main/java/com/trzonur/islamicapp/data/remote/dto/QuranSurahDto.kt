package com.trzonur.islamicapp.data.remote.dto

data class QuranSurahResponse(
    val code: Int,
    val status: String,
    val data: List<QuranSurahDto>
)

data class QuranSurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)
