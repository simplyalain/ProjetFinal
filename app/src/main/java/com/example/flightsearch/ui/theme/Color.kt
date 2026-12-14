package com.example.flightsearch.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Une palette = les couleurs d'un thème (un rôle, en mode clair OU sombre).
 * Theme.kt transforme chaque palette en ColorScheme de Material 3.
 */
data class Palette(
    val primaire: Color,       // boutons, liens, éléments importants
    val surPrimaire: Color,    // texte posé sur la couleur primaire
    val secondaire: Color,     // éléments secondaires, puces sélectionnées
    val surSecondaire: Color,  // texte posé sur la couleur secondaire
    val tertiaire: Color,      // accents (étoiles des favoris)
    val fond: Color,           // fond des écrans
    val carte: Color,          // fond des cartes et des zones en relief
    val texte: Color           // texte principal
)

// ===== NON CONNECTÉ : palette de base (mode clair de Mariam) =====
val BlancCasse = Color(0xFFF7F9FC)
val BleuPale = Color(0xFFE3F2FD)
val BleuMarine = Color(0xFF12304A)
val VertFavori = Color(0xFF2E8B57)

val BaseClair = Palette(
    primaire = BleuMarine, surPrimaire = Color.White,
    secondaire = BleuPale, surSecondaire = BleuMarine,
    tertiaire = VertFavori,
    fond = BlancCasse, carte = BleuPale, texte = BleuMarine
)
val BaseSombre = Palette(
    primaire = Color(0xFF9CCBEA), surPrimaire = Color(0xFF101C28),
    secondaire = Color(0xFF80CBC4), surSecondaire = Color(0xFF101C28),
    tertiaire = Color(0xFF4CB782),
    fond = Color(0xFF101C28), carte = Color(0xFF1B2B3B), texte = Color(0xFFE5EAF0)
)

// ===== PASSAGER : ciel et corail (le voyage) =====
val PassagerClair = Palette(
    primaire = Color(0xFF0277BD), surPrimaire = Color.White,
    secondaire = Color(0xFFB3E5FC), surSecondaire = Color(0xFF01416B),
    tertiaire = Color(0xFFE8603C),
    fond = Color(0xFFF5FBFF), carte = Color(0xFFE1F3FD), texte = Color(0xFF0D2A3F)
)
val PassagerSombre = Palette(
    primaire = Color(0xFF81D4FA), surPrimaire = Color(0xFF01416B),
    secondaire = Color(0xFF4A6F88), surSecondaire = Color(0xFFE1F3FD),
    tertiaire = Color(0xFFFFAB91),
    fond = Color(0xFF0B1A24), carte = Color(0xFF15293A), texte = Color(0xFFE1F3FD)
)

// ===== PILOTE : bleu nuit et or (les galons) =====
val PiloteClair = Palette(
    primaire = Color(0xFF1A237E), surPrimaire = Color.White,
    secondaire = Color(0xFFFFE082), surSecondaire = Color(0xFF3E2C00),
    tertiaire = Color(0xFFB8860B),
    fond = Color(0xFFF7F7FB), carte = Color(0xFFE8EAF6), texte = Color(0xFF1A1C3A)
)
val PiloteSombre = Palette(
    primaire = Color(0xFFFFD54F), surPrimaire = Color(0xFF2A2000),
    secondaire = Color(0xFF9FA8DA), surSecondaire = Color(0xFF0D1240),
    tertiaire = Color(0xFFFFE082),
    fond = Color(0xFF0D1033), carte = Color(0xFF1A1F4D), texte = Color(0xFFECEDF7)
)

// ===== AGENT DE BORD : bordeaux et gris perle (l'uniforme) =====
val AgentClair = Palette(
    primaire = Color(0xFF8E1B3A), surPrimaire = Color.White,
    secondaire = Color(0xFFF3D9DF), surSecondaire = Color(0xFF4A0E1E),
    tertiaire = Color(0xFFB5657A),
    fond = Color(0xFFFBF7F8), carte = Color(0xFFF3E5E9), texte = Color(0xFF3B0F1C)
)
val AgentSombre = Palette(
    primaire = Color(0xFFF48FB1), surPrimaire = Color(0xFF4A0E1E),
    secondaire = Color(0xFF7D4A57), surSecondaire = Color(0xFFF8E1E7),
    tertiaire = Color(0xFFE6B8C2),
    fond = Color(0xFF1C0D12), carte = Color(0xFF2D1820), texte = Color(0xFFF5E6EA)
)

// ===== ADMINISTRATEUR : graphite et orange (le tableau de bord) =====
val AdminClair = Palette(
    primaire = Color(0xFF37474F), surPrimaire = Color.White,
    secondaire = Color(0xFFCFD8DC), surSecondaire = Color(0xFF263238),
    tertiaire = Color(0xFFE65100),
    fond = Color(0xFFF6F7F8), carte = Color(0xFFE6EAEC), texte = Color(0xFF263238)
)
val AdminSombre = Palette(
    primaire = Color(0xFFFFB74D), surPrimaire = Color(0xFF3A2200),
    secondaire = Color(0xFF90A4AE), surSecondaire = Color(0xFF1C2326),
    tertiaire = Color(0xFFFFCC80),
    fond = Color(0xFF121619), carte = Color(0xFF1F262A), texte = Color(0xFFECEFF1)
)
