package com.example.myapplication.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Define a paleta de cores para o tema Claro (Light Theme)
private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = GreenFake,
    tertiary = RedError,
    background = BackgroundLight,
    surface = Surface,
    onSurface = OnSurface,
    error = RedError,
    onError = OnPrimary
)

// Define a paleta de cores para o tema Escuro (Dark Theme)
private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = GreenFake,
    tertiary = RedError,
    background = BackgroundDark,
    surface = Color(0xFF424242),
    onSurface = Color.White,
    error = RedError,
    onError = OnPrimary
)

/**
 * Tema principal do Jetpack Compose usado em todas as Activities.
 */
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Desativa o tema dinâmico para garantir cores consistentes
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            // Não vamos usar dynamicColor
            LightColorScheme
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        content = content
    )
}