package com.example.flightsearch.ui.avions

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.FlightSearchApplication
import com.example.flightsearch.api.Avion
import com.example.flightsearch.api.AvionRepository
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Les 3 états possibles de l'écran
sealed interface AvionsUiState {
    data class Succes(val avions: List<Avion>) : AvionsUiState
    object Erreur : AvionsUiState
    object Chargement : AvionsUiState
}

class AvionsViewModel(
    private val avionRepository: AvionRepository
) : ViewModel() {

    // L'état observé par l'écran. Seul le ViewModel peut le modifier (private set)
    var avionsUiState: AvionsUiState by mutableStateOf(AvionsUiState.Chargement)
        private set

    init {
        getAvions()   // charge les avions dès la création du ViewModel
    }

    fun getAvions() {
        viewModelScope.launch {
            avionsUiState = AvionsUiState.Chargement
            avionsUiState = try {
                AvionsUiState.Succes(avionRepository.getAvions())
            } catch (e: IOException) {       // pas d'Internet, délai dépassé
                AvionsUiState.Erreur
            } catch (e: HttpException) {     // OpenSky répond 4xx / 5xx (ex. 429 = trop de requêtes)
                AvionsUiState.Erreur
            }
        }
    }

    // Pour l'écran Détail : retrouve un avion de la liste déjà chargée
    fun getAvion(icao24: String): Avion? =
        (avionsUiState as? AvionsUiState.Succes)?.avions?.find { it.icao24 == icao24 }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as FlightSearchApplication
                AvionsViewModel(application.container.avionRepository)
            }
        }
    }
}