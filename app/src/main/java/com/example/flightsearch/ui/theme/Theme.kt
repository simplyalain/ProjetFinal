package com.example.flightsearch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


// PALETTE DU MODE SOMBRE


private val DarkColorScheme = darkColorScheme(
    primary = BleuClairPale,
    secondary = TurquoisePale,
    tertiary = VertFavori,

    background = BleuMarineFonce,
    surface = BleuMarineFonce,

    onPrimary = BleuMarineFonce,
    onSecondary = BleuMarineFonce,
    onTertiary = Color.White,

    onBackground = GrisClair,
    onSurface = GrisClair
)


// PALETTE DU MODE CLAIR


private val LightColorScheme = lightColorScheme(
    primary = BleuMarine,
    secondary = BleuPale,
    tertiary = VertFavori,

    background = BlancCasse,
    surface = BlancCasse,

    onPrimary = Color.White,
    onSecondary = BleuMarine,
    onTertiary = Color.White,

    onBackground = BleuMarine,
    onSurface = BleuMarine
)


// THÈME PRINCIPAL DE L'APPLICATION

@Composable
fun FlightSearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    // Sélection du thème selon le mode du téléphone
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}