package com.example.islamicapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class VakitDto(
    @SerializedName("MiladiTarihKisa") val miladiTarihKisa: String,
    @SerializedName("MiladiTarihUzun") val miladiTarihUzun: String,
    @SerializedName("HicriTarihUzun") val hicriTarihUzun: String,
    @SerializedName("Imsak") val imsak: String,
    @SerializedName("Gunes") val gunes: String,
    @SerializedName("Ogle") val ogle: String,
    @SerializedName("Ikindi") val ikindi: String,
    @SerializedName("Aksam") val aksam: String,
    @SerializedName("Yatsi") val yatsi: String
)
