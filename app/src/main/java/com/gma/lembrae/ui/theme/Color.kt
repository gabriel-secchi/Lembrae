package com.gma.lembrae.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val SelectedYellow = Color(0xFFFFDD26)

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF6A35D3),
    secondary = Color(0xFFa474d4),
    tertiary = Color(0xFFEFB8C8),

    onPrimary = Color(0xFFFFFFFF)
)

val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6650a4),
    secondary = Color(0xFF625b71),
    tertiary = Color(0xFF7D5260)

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)