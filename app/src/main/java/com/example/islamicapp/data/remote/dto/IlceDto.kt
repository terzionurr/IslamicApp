package com.example.islamicapp.data.remote.dto

import com.google.gson.annotations.SerializedName

data class IlceDto(
    @SerializedName("IlceAdi") val ilceAdi: String,
    @SerializedName("IlceAdiEn") val ilceAdiEn: String,
    @SerializedName("IlceID") val ilceId: String
)
