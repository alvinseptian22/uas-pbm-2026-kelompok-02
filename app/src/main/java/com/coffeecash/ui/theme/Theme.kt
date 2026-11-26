package com.coffeecash.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = CoffeePrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CoffeeContainerLight,
    onPrimaryContainer = CoffeeOnContainerLight,
    secondary = CoffeeSecondaryLight,
    background = CoffeeBackgroundLight,
    surface = CoffeeSurfaceLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CoffeePrimaryDark,
    onPrimary = CoffeeOnPrimaryDark,
    primaryContainer = CoffeeContainerDark,
    onPrimaryContainer = CoffeeOnContainerDark,
    secondary = CoffeeSecondaryDark,
    background = CoffeeBackgroundDark,
    surface = CoffeeSurfaceDark
)

@Composable
fun CoffeeCashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}