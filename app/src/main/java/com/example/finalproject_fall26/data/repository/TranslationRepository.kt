package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.models.TranslationRequest
import com.example.finalproject_fall26.data.models.TranslationResponse
import com.example.finalproject_fall26.data.remote.api.DeepLApiService
import com.example.finalproject_fall26.data.remote.api.RetrofitInstance

/**
 * Example Repository structure.
 *
 * Repositories act as a single source of truth for data in the application, coordinating
 * between remote data sources (Retrofit REST API) and local/cloud databases (Firebase Firestore).
 *
 * Students will implement their own repository methods during Milestones 1 and 2:
 *
 * 1. API Requests (Milestone 1):
 *    - Use RetrofitInstance to make network calls to your approved REST API.
 *    - Example: val response = RetrofitInstance.apiService.getData()
 *
 * 2. Firestore Write Operations (Milestone 2):
 *    - Use FirebaseFirestore to save data to Firestore.
 *    - Example: FirebaseFirestore.getInstance().collection("items").add(itemData)
 *
 * 3. Firestore Read Operations (Milestone 2):
 *    - Use FirebaseFirestore to query or listen to data from Firestore.
 *    - Example: FirebaseFirestore.getInstance().collection("items").get()
 */
class TranslationRepository {
    private val api = RetrofitInstance.retrofit
        .create(DeepLApiService::class.java)


    suspend fun translateText(
        text: String,
        sourceLang: String,
        targetLang: String,
        apiKey: String
    ): TranslationResponse {
        val request = TranslationRequest(
            text = listOf(text),
            source_lang = sourceLang,
            target_lang = targetLang
        )
        return api.translate(
            authorization = "DeepL-Auth-Key $apiKey",
            request = request
        )
    }
}