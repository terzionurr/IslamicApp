package com.example.islamicapp.data.remote

import com.example.islamicapp.data.remote.dto.IlceDto
import com.example.islamicapp.data.remote.dto.SehirDto
import com.example.islamicapp.data.remote.dto.VakitDto
import retrofit2.http.GET
import retrofit2.http.Path

private const val TURKEY_COUNTRY_ID = "2"

interface DiyanetApiService {

    @GET("sehirler/$TURKEY_COUNTRY_ID")
    suspend fun fetchCities(): List<SehirDto>

    @GET("ilceler/{cityId}")
    suspend fun fetchDistricts(
        @Path("cityId") cityId: String
    ): List<IlceDto>

    @GET("vakitler/{districtId}")
    suspend fun fetchPrayerTimes(
        @Path("districtId") districtId: String
    ): List<VakitDto>
}
