package com.example.finalproject_fall26.ui.screens

import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject_fall26.data.models.Deck
import com.example.finalproject_fall26.data.models.Flashcard
import com.example.finalproject_fall26.data.repository.DeckRepository
import com.example.finalproject_fall26.viewmodel.TranslationViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslationScreen(
    translationViewModel: TranslationViewModel = viewModel(),
    onNavigateToDecks: () -> Unit = {},
    onNavigateToCreateDeck: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val deckRepository = remember { DeckRepository() }

    val translatedText by translationViewModel.translatedText.collectAsState()
    val selectedLangCode by translationViewModel.selectedLangCode.collectAsState()
    val selectedLangName by translationViewModel.selectedLangName.collectAsState()

    var inputText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    // Dialog state for "Save to Deck"
    var showSaveDialog by remember { mutableStateOf(false) }
    var userDecks by remember { mutableStateOf<List<Deck>>(emptyList()) }
    var isSavingCard by remember { mutableStateOf(false) }

    val languages = listOf(
        "AR" to "Arabic (AR)",
        "ES" to "Spanish (ES)",
        "FR" to "French (FR)",
        "DE" to "German (DE)",
        "IT" to "Italian (IT)",
        "JA" to "Japanese (JA)"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("RetroDeck Translator") },
                actions = {
                    TextButton(onClick = onNavigateToDecks) {
                        Text("My Decks")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Enter text to translate:",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = inputText,
                onValueChange = { text ->
                    inputText = text
                    if (text.isBlank()) {
                        translationViewModel.clearTranslation()
                    }
                },
                label = { Text("Text in English") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Language Selector Dropdown
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedLangName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Target Language") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    languages.forEach { (code, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                translationViewModel.selectLanguage(code, name) // Saves choice in ViewModel!
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Translate Button
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        translationViewModel.translateText(
                            textToTranslate = inputText,
                            targetLanguage = selectedLangCode
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Translate with DeepL", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Translation Result Card
            if (translatedText.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Translation Result:",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = translatedText,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onNavigateToCreateDeck,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    ) {
                        Text("+ Create Deck")
                    }
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                userDecks = deckRepository.getDecksForUser(uid)
                                showSaveDialog = true
                            }
                        },
                        modifier = Modifier.weight(1f).padding(start = 8.dp)
                    ) {
                        Text("Save to Deck")
                    }
                }
            }
        }

        // Save to Deck Dialog
        if (showSaveDialog) {
            AlertDialog(
                onDismissRequest = { showSaveDialog = false },
                title = { Text("Select Deck to Save Card") },
                text = {
                    if (userDecks.isEmpty()) {
                        Text("No decks found. Please create a deck first!")
                    } else {
                        Column {
                            userDecks.forEach { deck ->
                                TextButton(
                                    onClick = {
                                        isSavingCard = true
                                        coroutineScope.launch {
                                            try {
                                                val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                                                val card = Flashcard(
                                                    deckId = deck.id,
                                                    userId = uid,
                                                    frontText = inputText,
                                                    backText = translatedText,
                                                    sourceLang = "EN",
                                                    targetLang = selectedLangCode
                                                )
                                                deckRepository.addFlashcard(card)
                                                Toast.makeText(context, "Saved to ${deck.name}!", Toast.LENGTH_SHORT).show()
                                                showSaveDialog = false
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Error saving card: ${e.message}", Toast.LENGTH_SHORT).show()
                                            } finally {
                                                isSavingCard = false
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(deck.name, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSaveDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}