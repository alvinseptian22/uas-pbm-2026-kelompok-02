package com.coffeecash.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6F4E37),              // Cokelat Kopi Utama
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDD9C8),     // Krem Latte
    onPrimaryContainer = Color(0xFF2C180B),
    secondary = Color(0xFF7D5A44),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6D2C1),   // Warna chip terpilih & tombol Tambah
    onSecondaryContainer = Color(0xFF331E10),
    tertiary = Color(0xFF8C6239),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF3E2D2),
    onTertiaryContainer = Color(0xFF362009),
    background = Color(0xFFFFFBF8),
    onBackground = Color(0xFF221A15),
    surface = Color(0xFFFFFBF8),
    onSurface = Color(0xFF221A15),
    surfaceVariant = Color(0xFFF0E4DA),
    onSurfaceVariant = Color(0xFF52443B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF3ED),
    surfaceContainer = Color(0xFFF5ECE4),     // Latar bilah navigasi bawah
    surfaceContainerHigh = Color(0xFFEFE4DB), // Latar kartu menu & dialog
    surfaceContainerHighest = Color(0xFFE9DDD3),
    outline = Color(0xFF84746A)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFD7B89C),              // Krem Karamel
    onPrimary = Color(0xFF3B2313),
    primaryContainer = Color(0xFF543825),
    onPrimaryContainer = Color(0xFFF5E5D7),
    secondary = Color(0xFFCBB099),
    onSecondary = Color(0xFF342214),
    secondaryContainer = Color(0xFF4B3626),   // Warna chip terpilih & tombol Tambah (Dark)
    onSecondaryContainer = Color(0xFFF2DFCF),
    tertiary = Color(0xFFDFBE9F),
    onTertiary = Color(0xFF3F2A14),
    tertiaryContainer = Color(0xFF574029),
    onTertiaryContainer = Color(0xFFFCE8D5),
    background = Color(0xFF1A1410),
    onBackground = Color(0xFFEDE0D8),
    surface = Color(0xFF1A1410),
    onSurface = Color(0xFFEDE0D8),
    surfaceVariant = Color(0xFF52443B),
    onSurfaceVariant = Color(0xFFD6C3B6),
    surfaceContainerLowest = Color(0xFF140F0C),
    surfaceContainerLow = Color(0xFF221B16),
    surfaceContainer = Color(0xFF271F1A),     // Latar bilah navigasi bawah (Dark)
    surfaceContainerHigh = Color(0xFF322923), // Latar kartu menu & dialog (Dark)
    surfaceContainerHighest = Color(0xFF3D342E),
    outline = Color(0xFF9F8D82)
)

@Composable
fun CoffeeCashTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}