package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.ChronicleApp
import com.example.ui.theme.ChronicleTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.ChronicleViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: ChronicleViewModel by viewModels {
        ChronicleViewModel.provideFactory(
            (application as ChronicleApplication).container.historyRepository,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefs by viewModel.prefs.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (prefs.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            DisposableEffect(isDarkTheme) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDarkTheme
                controller.isAppearanceLightNavigationBars = !isDarkTheme
                onDispose {}
            }

            ChronicleTheme(themeMode = prefs.themeMode) {
                ChronicleApp(viewModel = viewModel)
            }
        }
    }
}
