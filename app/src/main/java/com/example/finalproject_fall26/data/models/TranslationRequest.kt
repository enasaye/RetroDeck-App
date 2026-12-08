package com.example.finalproject_fall26.data.models

data class TranslationRequest(
    val text: List<String>,
    val source_lang: String,
    val target_lang: String
)