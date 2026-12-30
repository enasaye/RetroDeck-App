package com.example.finalproject_fall26.ui.screens

import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject_fall26.data.models.Deck
import com.example.finalproject_fall26.data.repository.DeckRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateDeckScreen(
    onBack: () -> Unit = {},
    onDeckCreated: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val deckRepository = remember { DeckRepository() }

    var deckName by remember { mutableStateOf("") }
    var targetLang by remember { mutableStateOf("AR") }
    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create New Deck") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "New Flashcard Deck",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = deckName,
                onValueChange = { deckName = it },
                label = { Text("Deck Name (e.g. Arabic Vocabulary)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = targetLang,
                onValueChange = { targetLang = it },
                label = { Text("Target Language Code (e.g. AR, ES, FR)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        if (deckName.isBlank()) {
                            Toast.makeText(context, "Please enter a deck name", Toast.LENGTH_SHORT).show()
                        } else {
                            isLoading = true
                            coroutineScope.launch {
                                try {
                                    // Get current logged-in Firebase user ID
                                    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

                                    val newDeck = Deck(
                                        userId = currentUserId, // Uses real Firebase Auth user ID
                                        name = deckName.trim(),
                                        sourceLang = "EN",
                                        targetLang = targetLang.trim().uppercase()
                                    )
                                    deckRepository.createDeck(newDeck)
                                    Toast.makeText(context, "Deck Created Successfully!", Toast.LENGTH_SHORT).show()
                                    onDeckCreated()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                } finally {
                                    isLoading = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save Deck", fontSize = 16.sp)
                }
            }
        }
    }
}