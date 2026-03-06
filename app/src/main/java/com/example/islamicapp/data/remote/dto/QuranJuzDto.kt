package com.example.islamicapp.data.remote.dto

data class JuzDetailResponse(
    val code: Int,
    val status: String,
    val data: List<JuzEditionDto> // [0] = Arabic, [1] = Turkish
)

data class SingleJuzDetailResponse(
    val code: Int,
    val status: String,
    val data: JuzEditionDto
)

data class JuzEditionDto(
    val number: Int, // Juz Number
    val ayahs: List<JuzAyahDto>
)

data class JuzAyahDto(
    val number: Int, // Global Ayah Number
    val text: String,
    val surah: JuzSurahMetaDto,
    val numberInSurah: Int,
    val juz: Int
)

data class JuzSurahMetaDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String
)
