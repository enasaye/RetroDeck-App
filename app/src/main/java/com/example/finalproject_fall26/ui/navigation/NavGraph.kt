package com.example.finalproject_fall26.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finalproject_fall26.ui.screens.AuthScreen
import com.example.finalproject_fall26.ui.screens.CreateDeckScreen
import com.example.finalproject_fall26.ui.screens.DecksScreen
import com.example.finalproject_fall26.ui.screens.TranslationScreen

sealed class Screen(val route: String) {
    object Auth : Screen("auth")
    object Translate : Screen("translate")
    object CreateDeck : Screen("create_deck")
    object Decks : Screen("decks")
}

@Composable
fun SetupNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Auth.route,
        modifier = modifier
    ) {
        // 1. Auth Screen (Login / Signup)
        composable(Screen.Auth.route) {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Screen.Translate.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. Translation Screen (DeepL API Translation)
        composable(Screen.Translate.route) {
            TranslationScreen(
                onNavigateToDecks = {
                    navController.navigate(Screen.Decks.route)
                },
                onNavigateToCreateDeck = {
                    navController.navigate(Screen.CreateDeck.route)
                }
            )
        }

        // 3. Create Deck Screen
        composable(Screen.CreateDeck.route) {
            CreateDeckScreen(
                onBack = { navController.popBackStack() },
                onDeckCreated = { navController.popBackStack() }
            )
        }

        // 4. View Decks & Flashcards Screen
        composable(Screen.Decks.route) {
            DecksScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}