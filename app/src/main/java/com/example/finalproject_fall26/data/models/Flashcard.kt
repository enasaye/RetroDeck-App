package com.example.finalproject_fall26.data.models

data class Flashcard(
    val id: String = "",
    val deckId: String = "",
    val userId: String = "test_user_123",
    val frontText: String = "",
    val backText: String = "",
    val sourceLang: String = "EN",
    val targetLang: String = "AR",
    val createdAt: Long = System.currentTimeMillis()
)