package com.example.flightsearch.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.FlightSearchApplication
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite
import com.example.flightsearch.data.FlightRepository
import com.example.flightsearch.data.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FlightViewModel(
    private val flightRepository: FlightRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _recherche = MutableStateFlow("")
    val recherche: StateFlow<String> = _recherche.asStateFlow()

    private val _aeroportChoisi = MutableStateFlow<Airport?>(null)
    val aeroportChoisi: StateFlow<Airport?> = _aeroportChoisi.asStateFlow()

    val suggestions: StateFlow<List<Airport>> = _recherche
        .flatMapLatest { texte ->
            if (texte.isBlank()) flowOf(emptyList())
            else flightRepository.rechercherAeroports(texte)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val destinations: StateFlow<List<Airport>> = _aeroportChoisi
        .flatMapLatest { aeroport ->
            if (aeroport == null) flowOf(emptyList())
            else flightRepository.getDestinations(aeroport.iataCode)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoris: StateFlow<List<Favorite>> = flightRepository.getFavoris()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            _recherche.value = preferencesRepository.texteRecherche.first()
        }
    }

    fun majRecherche(texte: String) {
        _recherche.value = texte
        _aeroportChoisi.value = null
        viewModelScope.launch {
            preferencesRepository.sauvegarderRecherche(texte)
        }
    }

    fun choisirAeroport(aeroport: Airport) {
        _aeroportChoisi.value = aeroport
    }

    fun basculerFavori(depart: String, destination: String, estFavori: Boolean) {
        viewModelScope.launch {
            if (estFavori) flightRepository.supprimerFavori(depart, destination)
            else flightRepository.ajouterFavori(Favorite(departureCode = depart, destinationCode = destination))
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as FlightSearchApplication
                FlightViewModel(
                    application.container.flightRepository,
                    application.container.userPreferencesRepository
                )
            }
        }
    }
}
