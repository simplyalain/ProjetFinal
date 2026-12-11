package com.example.flightsearch.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Cyan,
    onPrimary = BleuMarine,
    secondary = GrisClair,
    onSecondary = BleuMarine,
    tertiary = CyanClair,
    onTertiary = BleuMarine,
    background = FondNuit,
    onBackground = TexteNuit,
    surface = SurfaceNuit,
    onSurface = TexteNuit,
    surfaceVariant = BleuMarineClair,
    onSurfaceVariant = GrisClair,
    surfaceContainerHighest = CarteNuit
)

private val LightColorScheme = lightColorScheme(
    primary = BleuMarine,
    onPrimary = Color.White,
    secondary = GrisArdoise,
    onSecondary = Color.White,
    tertiary = Cyan,
    onTertiary = BleuMarine,
    background = FondJour,
    onBackground = BleuMarine,
    surface = Color.White,
    onSurface = BleuMarine,
    surfaceVariant = CarteJour,
    onSurfaceVariant = BleuMarineClair,
    surfaceContainerHighest = CarteJour
)


@Composable
fun FlightSearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}