package com.trzonur.islamicapp.data.remote

import com.trzonur.islamicapp.data.remote.dto.DuaDto
import retrofit2.http.GET

interface DuaApiService {
    @GET("terzionurr/islamicapp-api/main/dualar_turkce.json.txt")
    suspend fun getDualar(): List<DuaDto>
}
