package com.example.finalproject_fall26.data.repository

import com.example.finalproject_fall26.data.models.Deck
import com.example.finalproject_fall26.data.models.Flashcard
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class DeckRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    // 1. Write a new Deck to Firestore
    suspend fun createDeck(deck: Deck): String {
        val docRef = firestore.collection("decks").document()
        val newDeck = deck.copy(id = docRef.id)
        docRef.set(newDeck).await()
        return docRef.id
    }

    // 2. Write a new Flashcard to Firestore
    suspend fun addFlashcard(card: Flashcard): String {
        val docRef = firestore.collection("flashcards").document()
        val newCard = card.copy(id = docRef.id)
        docRef.set(newCard).await()
        return docRef.id
    }

    // 3. Read Decks from Firestore
    suspend fun getDecksForUser(userId: String): List<Deck> {
        val snapshot = firestore.collection("decks")
            .whereEqualTo("userId", userId)
            .get()
            .await()
        return snapshot.toObjects(Deck::class.java)
    }

    // 4. Read Flashcards for a Deck from Firestore
    suspend fun getCardsForDeck(deckId: String): List<Flashcard> {
        val snapshot = firestore.collection("flashcards")
            .whereEqualTo("deckId", deckId)
            .get()
            .await()
        return snapshot.toObjects(Flashcard::class.java)
    }

    // 5. Update Deck Settings in Firestore
    suspend fun updateDeck(deck: Deck) {
        if (deck.id.isNotEmpty()) {
            firestore.collection("decks").document(deck.id).set(deck).await()
        }
    }

    // 6. Delete Deck from Firestore
    suspend fun deleteDeck(deckId: String) {
        if (deckId.isNotEmpty()) {
            firestore.collection("decks").document(deckId).delete().await()
        }
    }
}