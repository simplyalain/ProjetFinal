package com.example.flightsearch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.flightsearch.data.Role

/** Choisit la palette selon le rôle de l'utilisateur (null = personne n'est connecté) et le mode. */
fun paletteDe(role: Role?, sombre: Boolean): Palette = when (role) {
    null -> if (sombre) BaseSombre else BaseClair
    Role.PASSAGER -> if (sombre) PassagerSombre else PassagerClair
    Role.PILOTE -> if (sombre) PiloteSombre else PiloteClair
    Role.AGENT_DE_BORD -> if (sombre) AgentSombre else AgentClair
    Role.ADMINISTRATEUR -> if (sombre) AdminSombre else AdminClair
}

/** Le ColorScheme Material 3 complet pour ce rôle et ce mode. */
fun schemaCouleurs(role: Role?, sombre: Boolean): ColorScheme {
    val p = paletteDe(role, sombre)
    return if (sombre) p.versSchemaSombre() else p.versSchemaClair()
}

// On remplit aussi les rôles « container » : sinon Material 3 garde ses teintes violettes
// par défaut pour les cartes, les dialogues, les puces sélectionnées, etc.
private fun Palette.versSchemaClair(): ColorScheme = lightColorScheme(
    primary = primaire, onPrimary = surPrimaire,
    primaryContainer = secondaire, onPrimaryContainer = surSecondaire,
    secondary = secondaire, onSecondary = surSecondaire,
    secondaryContainer = secondaire, onSecondaryContainer = surSecondaire,
    tertiary = tertiaire, onTertiary = Color.White,
    background = fond, onBackground = texte,
    surface = fond, onSurface = texte,
    surfaceVariant = carte, onSurfaceVariant = texte,
    surfaceContainerLowest = fond, surfaceContainerLow = fond,
    surfaceContainer = carte, surfaceContainerHigh = carte, surfaceContainerHighest = carte
)

private fun Palette.versSchemaSombre(): ColorScheme = darkColorScheme(
    primary = primaire, onPrimary = surPrimaire,
    primaryContainer = secondaire, onPrimaryContainer = surSecondaire,
    secondary = secondaire, onSecondary = surSecondaire,
    secondaryContainer = secondaire, onSecondaryContainer = surSecondaire,
    tertiary = tertiaire, onTertiary = fond,
    background = fond, onBackground = texte,
    surface = fond, onSurface = texte,
    surfaceVariant = carte, onSurfaceVariant = texte,
    surfaceContainerLowest = fond, surfaceContainerLow = fond,
    surfaceContainer = carte, surfaceContainerHigh = carte, surfaceContainerHighest = carte
)

/**
 * Thème de l'application.
 * - role : rôle de l'utilisateur connecté (null avant la connexion) → une palette par rôle
 * - darkTheme : mode sombre du téléphone
 * Pas de couleurs dynamiques (Android 12+) : on veut toujours NOS couleurs.
 */
@Composable
fun FlightSearchTheme(
    role: Role? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = schemaCouleurs(role, darkTheme),
        typography = Typography,
        content = content
    )
}
