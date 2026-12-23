package com.example.finalproject_fall26

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.example.finalproject_fall26.data.models.Deck
import com.example.finalproject_fall26.data.models.Flashcard
import com.example.finalproject_fall26.data.repository.DeckRepository
import com.example.finalproject_fall26.ui.navigation.SetupNavGraph
import com.example.finalproject_fall26.ui.theme.FinalProjectFall26Theme
import com.example.finalproject_fall26.viewmodel.TranslationViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: TranslationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Milestone 1: API Test
        viewModel.testArabicTranslation()

        // Milestone 2: Firestore Test (Write & Read Sequence)
        lifecycleScope.launch {
            try {
                val deckRepository = DeckRepository()
                val testUserId = "test_user_123"

                // 1. Write Deck to Firestore
                val sampleDeck = Deck(
                    name = "Arabic Vocabulary",
                    sourceLang = "EN",
                    targetLang = "AR",
                    cardCount = 1
                )
                val newDeckId = deckRepository.createDeck(sampleDeck)
                Log.d("RetroDeck_Milestone2", "Created Deck in Firestore with ID: $newDeckId")

                // 2. Write Flashcard to Firestore
                val sampleCard = Flashcard(
                    deckId = newDeckId,
                    frontText = "Book",
                    backText = "كتاب",
                    sourceLang = "EN",
                    targetLang = "AR"
                )
                val newCardId = deckRepository.addFlashcard(sampleCard)
                Log.d("RetroDeck_Milestone2", "Saved Flashcard to Firestore with ID: $newCardId")

                // 3. Read Decks from Firestore
                val savedDecks = deckRepository.getDecksForUser(testUserId)
                Log.d("RetroDeck_Milestone2", "Fetched ${savedDecks.size} deck(s) from Firestore:")
                savedDecks.forEach { deck ->
                    Log.d("RetroDeck_Milestone2", "-> Deck: ${deck.name} (ID: ${deck.id})")
                }

                // 4. Read Flashcards from Firestore
                val savedCards = deckRepository.getCardsForDeck(newDeckId)
                Log.d("RetroDeck_Milestone2", "Fetched ${savedCards.size} card(s) from Firestore:")
                savedCards.forEach { card ->
                    Log.d("RetroDeck_Milestone2", "-> Card: '${card.frontText}' = '${card.backText}'")
                }

            } catch (e: Exception) {
                Log.e("RetroDeck_Milestone2", "Firestore Operation Failed: ${e.message}", e)
            }
        }

        setContent {
            FinalProjectFall26Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SetupNavGraph(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
