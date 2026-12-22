package com.example.finalproject_fall26.data.models

data class Deck (
    val id: String = "",
    val userId: String = "test_user_123",
    val name: String = "",
    val sourceLang: String = "EN",
    val targetLang: String = "AR",
    val cardCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()

)
