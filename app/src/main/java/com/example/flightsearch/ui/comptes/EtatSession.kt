package com.example.flightsearch.ui.comptes

sealed interface EtatSession {
    data object Chargement : EtatSession
    data object Connecte : EtatSession
    data object Deconnecte : EtatSession
}
