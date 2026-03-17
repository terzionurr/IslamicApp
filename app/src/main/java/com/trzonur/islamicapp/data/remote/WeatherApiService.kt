package com.trzonur.islamicapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WeatherApiService {
    @GET("{city}")
    suspend fun getWeather(
        @Path("city") city: String,
        @Query("format") format: String = "%t"
    ): String
}
