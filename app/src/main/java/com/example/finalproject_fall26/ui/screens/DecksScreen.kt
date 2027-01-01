package com.example.finalproject_fall26.ui.screens

import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject_fall26.data.models.Deck
import com.example.finalproject_fall26.data.models.Flashcard
import com.example.finalproject_fall26.data.repository.DeckRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecksScreen(
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val deckRepository = remember { DeckRepository() }
    val coroutineScope = rememberCoroutineScope()

    var decks by remember { mutableStateOf<List<Deck>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // State for viewing cards
    var expandedDeckId by remember { mutableStateOf<String?>(null) }
    var deckCardsMap by remember { mutableStateOf<Map<String, List<Flashcard>>>(emptyMap()) }
    var loadingCardsDeckId by remember { mutableStateOf<String?>(null) }

    // State for Deck Settings Dialog
    var editingDeck by remember { mutableStateOf<Deck?>(null) }
    var editDeckName by remember { mutableStateOf("") }
    var editTargetLang by remember { mutableStateOf("") }

    fun refreshDecks() {
        isLoading = true
        coroutineScope.launch {
            try {
                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                decks = deckRepository.getDecksForUser(currentUserId)
            } catch (e: Exception) {
                // Handle error
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshDecks()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Decks") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else if (decks.isEmpty()) {
                Text(
                    text = "No decks found.\nCreate your first deck to get started!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(decks) { deck ->
                        val isExpanded = expandedDeckId == deck.id
                        val cards = deckCardsMap[deck.id] ?: emptyList()

                        Card(
                            onClick = {
                                if (isExpanded) {
                                    expandedDeckId = null
                                } else {
                                    expandedDeckId = deck.id
                                    if (!deckCardsMap.containsKey(deck.id)) {
                                        loadingCardsDeckId = deck.id
                                        coroutineScope.launch {
                                            try {
                                                val fetchedCards = deckRepository.getCardsForDeck(deck.id)
                                                deckCardsMap = deckCardsMap + (deck.id to fetchedCards)
                                            } catch (e: Exception) {
                                                // Handle error
                                            } finally {
                                                loadingCardsDeckId = null
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = deck.name,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Target Language: ${deck.targetLang}",
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }

                                    // Settings Gear Icon to edit deck
                                    IconButton(
                                        onClick = {
                                            editingDeck = deck
                                            editDeckName = deck.name
                                            editTargetLang = deck.targetLang
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = "Deck Settings",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider()
                                    Spacer(modifier = Modifier.height(12.dp))

                                    if (loadingCardsDeckId == deck.id) {
                                        CircularProgressIndicator(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .align(Alignment.CenterHorizontally)
                                        )
                                    } else if (cards.isEmpty()) {
                                        Text(
                                            text = "No flashcards in this deck yet.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    } else {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            cards.forEach { card ->
                                                Surface(
                                                    shape = MaterialTheme.shapes.medium,
                                                    color = MaterialTheme.colorScheme.surface,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = card.frontText,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 16.sp
                                                        )
                                                        Text(
                                                            text = card.backText,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 16.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Deck Settings Dialog
        editingDeck?.let { deckToEdit ->
            AlertDialog(
                onDismissRequest = { editingDeck = null },
                title = { Text("Deck Settings") },
                text = {
                    Column {
                        OutlinedTextField(
                            value = editDeckName,
                            onValueChange = { editDeckName = it },
                            label = { Text("Deck Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = editTargetLang,
                            onValueChange = { editTargetLang = it },
                            label = { Text("Target Language Code (e.g. AR, ES)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    val updatedDeck = deckToEdit.copy(
                                        name = editDeckName.trim(),
                                        targetLang = editTargetLang.trim().uppercase()
                                    )
                                    deckRepository.updateDeck(updatedDeck)
                                    Toast.makeText(context, "Deck Updated!", Toast.LENGTH_SHORT).show()
                                    editingDeck = null
                                    refreshDecks()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Update failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    ) {
                        Text("Save Changes")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    deckRepository.deleteDeck(deckToEdit.id)
                                    Toast.makeText(context, "Deck Deleted!", Toast.LENGTH_SHORT).show()
                                    editingDeck = null
                                    refreshDecks()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Delete failed: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete Deck")
                    }
                }
            )
        }
    }
}