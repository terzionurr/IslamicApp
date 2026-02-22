package com.example.islamicapp.model
// Bu sınıf, API'den gelecek tek bir günün verisini temsil eder.

data class NamazVaktiInfo(
    val tarih: String,
    val imsak: String,
    val gunes: String,
    val ogle: String,
    val ikindi: String,
    val aksam: String,
    val yatsi: String
)
