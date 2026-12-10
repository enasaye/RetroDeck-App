package com.example.finalproject_fall26

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.finalproject_fall26.ui.navigation.SetupNavGraph
import com.example.finalproject_fall26.ui.theme.FinalProjectFall26Theme
import com.example.finalproject_fall26.viewmodel.TranslationViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: TranslationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel.testArabicTranslation()

        setContent {
            /*
            repository.translateText(
                text = "Book",
                sourceLang = "EN",
                targetLang = "AR",
                apiKey = BuildConfig.DEEPL_API_KEY
            )

             */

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
