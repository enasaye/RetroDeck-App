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

    // Retain selected language in ViewModel across screen navigation
    private val _selectedLangCode = MutableStateFlow("AR")
    val selectedLangCode: StateFlow<String> = _selectedLangCode.asStateFlow()

    private val _selectedLangName = MutableStateFlow("Arabic (AR)")
    val selectedLangName: StateFlow<String> = _selectedLangName.asStateFlow()

    fun selectLanguage(code: String, name: String) {
        _selectedLangCode.value = code
        _selectedLangName.value = name
    }

    fun translateText(textToTranslate: String, targetLanguage: String) {
        if (textToTranslate.isBlank()) return

        viewModelScope.launch {
            try {
                val response = repository.translateText(
                    text = textToTranslate,
                    sourceLang = "EN",
                    targetLang = targetLanguage,
                    apiKey = BuildConfig.DEEPL_API_KEY
                )
                val result = response.translations.firstOrNull()?.text ?: ""
                _translatedText.value = result
            } catch (e: Exception) {
                Log.e("TranslationViewModel", "API Failure: ${e.message}", e)
            }
        }
    }

    fun clearTranslation() {
        _translatedText.value = ""
    }
}