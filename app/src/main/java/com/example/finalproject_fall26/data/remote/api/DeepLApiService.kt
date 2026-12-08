package com.example.finalproject_fall26.data.remote.api

import com.example.finalproject_fall26.data.models.TranslationRequest
import com.example.finalproject_fall26.data.models.TranslationResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface DeepLApiService {
    @POST("translate")
    suspend fun translate(
        @Header("Authorization") authorization: String,
        @Body request: TranslationRequest
    ): TranslationResponse
}
