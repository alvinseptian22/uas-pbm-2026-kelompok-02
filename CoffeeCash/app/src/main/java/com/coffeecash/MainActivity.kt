package com.coffeecash

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coffeecash.ui.theme.CoffeeCashTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val sharedViewModel: CoffeCashViewModel = viewModel()
            val uiState by sharedViewModel.uiState.collectAsState()

            LaunchedEffect(uiState.isDarkMode) {
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = if (uiState.isDarkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (uiState.isDarkMode) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
            }

            CoffeeCashTheme(
                darkTheme = uiState.isDarkMode,
                dynamicColor = false
            ) {
                CoffeCashApp(sharedViewModel = sharedViewModel)
            }
        }
    }
}