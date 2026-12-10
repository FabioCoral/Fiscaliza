package com.example.fiscaliza.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FiscalizaColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    secondary = Teal,
    onSecondary = Color.White,
    secondaryContainer = TealClaro,
    onSecondaryContainer = TextoPrincipal,
    tertiary = Teal,
    background = Fundo,
    onBackground = TextoPrincipal,
    surface = Fundo,
    onSurface = TextoPrincipal,
    surfaceVariant = Divisoria,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerHighest = Color.White,
    error = Erro,
    onError = Color.White,
)

@Composable
fun FiscalizaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FiscalizaColors,
        typography = Typography,
        content = content,
    )
}