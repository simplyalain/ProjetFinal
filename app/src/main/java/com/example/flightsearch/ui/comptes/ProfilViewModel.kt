package com.example.flightsearch.ui.comptes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.FlightSearchApplication
import com.example.flightsearch.data.AuthRepository
import com.example.flightsearch.data.Profil
import com.example.flightsearch.data.ProfilRepository
import com.example.flightsearch.data.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ErreurProfil {
    NOM_VIDE,
    PHOTO_ECHEC
}

fun ErreurProfil.message(): String = when (this) {
    ErreurProfil.NOM_VIDE -> "Veuillez saisir votre nom."
    ErreurProfil.PHOTO_ECHEC -> "Impossible d'enregistrer la photo."
}

/**
 * Les champs nom / role / photoChemin sont le BROUILLON du formulaire d'édition.
 * Le profil enregistré est dans [profil].
 */
data class ProfilUiState(
    val chargement: Boolean = true,
    val courriel: String = "",
    val profil: Profil? = null,
    val enEdition: Boolean = false,
    val nom: String = "",
    val role: Role = Role.PASSAGER,
    val photoChemin: String? = null,
    val erreur: ErreurProfil? = null
)

class ProfilViewModel(
    private val profilRepository: ProfilRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            profilRepository.compteCourant.collect { compte ->
                _uiState.update { etat ->
                    if (compte == null) etat.copy(chargement = true, profil = null)
                    else etat.copy(chargement = false, courriel = compte.courriel, profil = compte.profil)
                }
            }
        }
    }

    // ---------- Édition (Update) ----------

    fun commencerEdition() {
        _uiState.update { etat ->
            etat.copy(
                enEdition = true,
                nom = etat.profil?.nom.orEmpty(),
                role = etat.profil?.role ?: Role.PASSAGER,
                photoChemin = etat.profil?.photoChemin,
                erreur = null
            )
        }
    }

    fun annulerEdition() {
        val etat = _uiState.value
        supprimerPhotoDuBrouillon(etat)
        _uiState.update { it.copy(enEdition = false, photoChemin = null, erreur = null) }
    }

    fun majNom(valeur: String) = _uiState.update { it.copy(nom = valeur, erreur = null) }

    fun majRole(valeur: Role) = _uiState.update { it.copy(role = valeur) }

    fun choisirPhoto(uriTexte: String) {
        viewModelScope.launch {
            val chemin = profilRepository.enregistrerPhoto(uriTexte)
            if (chemin == null) {
                _uiState.update { it.copy(erreur = ErreurProfil.PHOTO_ECHEC) }
            } else {
                supprimerPhotoDuBrouillon(_uiState.value)   // remplace une photo choisie mais pas encore enregistrée
                _uiState.update { it.copy(photoChemin = chemin, erreur = null) }
            }
        }
    }

    fun retirerPhoto() {
        supprimerPhotoDuBrouillon(_uiState.value)
        _uiState.update { it.copy(photoChemin = null) }
    }

    /** Crée le profil s'il n'existe pas (Create), sinon le modifie (Update). */
    fun enregistrer() {
        val etat = _uiState.value
        if (etat.nom.isBlank()) {
            _uiState.update { it.copy(erreur = ErreurProfil.NOM_VIDE) }
            return
        }
        viewModelScope.launch {
            profilRepository.enregistrerProfil(etat.nom, etat.role, etat.photoChemin)
            _uiState.update { it.copy(enEdition = false, erreur = null) }
        }
    }

    // ---------- Suppression (Delete) et session ----------

    fun supprimerCompte() {
        viewModelScope.launch { profilRepository.supprimerCompte() }
    }

    fun deconnecter() {
        viewModelScope.launch { authRepository.deconnecter() }
    }

    /** Supprime le fichier du brouillon seulement s'il n'est pas la photo déjà enregistrée. */
    private fun supprimerPhotoDuBrouillon(etat: ProfilUiState) {
        val brouillon = etat.photoChemin
        if (brouillon != null && brouillon != etat.profil?.photoChemin) {
            profilRepository.supprimerFichierPhoto(brouillon)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as FlightSearchApplication
                ProfilViewModel(
                    application.container.profilRepository,
                    application.container.authRepository
                )
            }
        }
    }
}
