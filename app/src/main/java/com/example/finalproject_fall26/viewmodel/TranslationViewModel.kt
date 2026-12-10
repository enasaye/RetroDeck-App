package com.example.finalproject_fall26.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalproject_fall26.BuildConfig
import com.example.finalproject_fall26.data.repository.TranslationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TranslationViewModel(
    private val repository: TranslationRepository = TranslationRepository()
) : ViewModel() {

    private val _translatedText = MutableStateFlow("")
    val translatedText: StateFlow<String> = _translatedText.asStateFlow()

    init {
        testArabicTranslation()
    }

    fun testArabicTranslation() {
        viewModelScope.launch {
            try {
                val response = repository.translateText(
                    text = "Welcome to RetroDeck",
                    sourceLang = "EN",
                    targetLang = "AR", // Arabic target language
                    apiKey = BuildConfig.DEEPL_API_KEY
                )
                val result = response.translations.firstOrNull()?.text ?: ""
                _translatedText.value = result

                Log.d("RetroDeck_Milestone1", "DeepL Arabic Translation Success!")
                Log.d("RetroDeck_Milestone1", "Original: Welcome to RetroDeck")
                Log.d("RetroDeck_Milestone1", "Translated (AR): $result")
            } catch (e: Exception) {
                Log.e("RetroDeck_Milestone1", "DeepL API Failed: ${e.message}", e)
            }
        }
    }
}