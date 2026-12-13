package com.example.flightsearch.data

/** Rôles possibles d'un profil. Room les enregistre par leur nom (PASSAGER, PILOTE, ...). */
enum class Role(val libelle: String) {
    PASSAGER("Passager"),
    PILOTE("Pilote"),
    AGENT_DE_BORD("Agent de bord"),
    ADMINISTRATEUR("Administrateur")
}
