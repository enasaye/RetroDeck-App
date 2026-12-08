package com.example.finalproject_fall26.data.models


data class TranslationDto(
    val detected_source_language: String,
    val text: String
)

data class TranslationResponse(
    val translations: List<TranslationDto>
)