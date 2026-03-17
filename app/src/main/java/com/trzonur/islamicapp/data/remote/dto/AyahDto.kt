package com.trzonur.islamicapp.data.remote.dto

// Root response for api.alquran.cloud
data class AyahResponseDto(
    val code: Int,
    val status: String,
    val data: AyahDto
)

// The actual Ayah Data
data class AyahDto(
    val number: Int,
    val text: String,
    val edition: EditionDto,
    val surah: SurahDto,
    val numberInSurah: Int,
    val juz: Int,
    val manzil: Int,
    val page: Int,
    val ruku: Int,
    val hizbQuarter: Int,
    val sajda: Boolean
)

data class EditionDto(
    val identifier: String,
    val language: String,
    val name: String,
    val englishName: String,
    val format: String,
    val type: String,
    val direction: String
)

data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)
