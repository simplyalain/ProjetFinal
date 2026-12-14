package com.example.flightsearch.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.FlightSearchApplication
import com.example.flightsearch.data.ProfilRepository
import com.example.flightsearch.data.Role
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Donne au thème le rôle de l'utilisateur connecté (null si personne n'est connecté).
 * C'est un Flow : si le rôle change dans le profil, le thème change tout de suite.
 */
class ThemeViewModel(
    profilRepository: ProfilRepository
) : ViewModel() {

    val role: StateFlow<Role?> = profilRepository.compteCourant
        .map { compte -> compte?.profil?.role }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as FlightSearchApplication
                ThemeViewModel(application.container.profilRepository)
            }
        }
    }
}
