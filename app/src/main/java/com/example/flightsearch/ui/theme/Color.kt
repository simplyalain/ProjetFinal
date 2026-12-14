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

// ===== PASSAGER : BLEU =====
val PassagerClair = Palette(
    primaire = Color(0xFF1565C0), surPrimaire = Color.White,
    secondaire = Color(0xFF90CAF9), surSecondaire = Color(0xFF0D2A4F),
    tertiaire = Color(0xFFFF6F00),
    fond = Color(0xFFBBDEFB), carte = Color(0xFFE3F2FD), texte = Color(0xFF0D2A4F)
)
val PassagerSombre = Palette(
    primaire = Color(0xFF90CAF9), surPrimaire = Color(0xFF0D2A4F),
    secondaire = Color(0xFF1E4E79), surSecondaire = Color(0xFFE3F2FD),
    tertiaire = Color(0xFFFFB74D),
    fond = Color(0xFF0A1929), carte = Color(0xFF13304D), texte = Color(0xFFE3F2FD)
)

// ===== PILOTE : VERT =====
val PiloteClair = Palette(
    primaire = Color(0xFF2E7D32), surPrimaire = Color.White,
    secondaire = Color(0xFFA5D6A7), surSecondaire = Color(0xFF1B3D1E),
    tertiaire = Color(0xFFF9A825),
    fond = Color(0xFFC8E6C9), carte = Color(0xFFE8F5E9), texte = Color(0xFF1B3D1E)
)
val PiloteSombre = Palette(
    primaire = Color(0xFF81C784), surPrimaire = Color(0xFF0F2A12),
    secondaire = Color(0xFF2E5A31), surSecondaire = Color(0xFFE8F5E9),
    tertiaire = Color(0xFFFFD54F),
    fond = Color(0xFF0D1F10), carte = Color(0xFF18331B), texte = Color(0xFFE8F5E9)
)

// ===== AGENT DE BORD : JAUNE =====
// Texte foncé sur le jaune : du blanc sur du jaune serait illisible
val AgentClair = Palette(
    primaire = Color(0xFFF9A825), surPrimaire = Color(0xFF3E2C00),
    secondaire = Color(0xFFFFE082), surSecondaire = Color(0xFF3E2C00),
    tertiaire = Color(0xFFC62828),
    fond = Color(0xFFFFF59D), carte = Color(0xFFFFFDE7), texte = Color(0xFF3E2C00)
)
val AgentSombre = Palette(
    primaire = Color(0xFFFFD54F), surPrimaire = Color(0xFF3E2C00),
    secondaire = Color(0xFF5C4A00), surSecondaire = Color(0xFFFFF8E1),
    tertiaire = Color(0xFFFF8A65),
    fond = Color(0xFF1F1A00), carte = Color(0xFF33290A), texte = Color(0xFFFFF8E1)
)

// ===== ADMINISTRATEUR : ROUGE-ORANGÉ =====
val AdminClair = Palette(
    primaire = Color(0xFFD84315), surPrimaire = Color.White,
    secondaire = Color(0xFFFFAB91), surSecondaire = Color(0xFF4E1A0A),
    tertiaire = Color(0xFF37474F),
    fond = Color(0xFFFFCCBC), carte = Color(0xFFFBE9E7), texte = Color(0xFF4E1A0A)
)
val AdminSombre = Palette(
    primaire = Color(0xFFFF8A65), surPrimaire = Color(0xFF4E1A0A),
    secondaire = Color(0xFF6D2E1A), surSecondaire = Color(0xFFFBE9E7),
    tertiaire = Color(0xFFFFCC80),
    fond = Color(0xFF1F0F0A), carte = Color(0xFF3A1D13), texte = Color(0xFFFBE9E7)
)
