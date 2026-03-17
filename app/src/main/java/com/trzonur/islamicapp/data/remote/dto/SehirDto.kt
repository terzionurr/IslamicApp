package com.trzonur.islamicapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SehirDto(
    @SerializedName("SehirAdi") val sehirAdi: String,
    @SerializedName("SehirAdiEn") val sehirAdiEn: String,
    @SerializedName("SehirID") val sehirId: String
)
