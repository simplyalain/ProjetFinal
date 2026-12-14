
package com.example.flightsearch.ui.comptes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.flightsearch.FlightSearchApplication
import com.example.flightsearch.data.AuthRepository
import com.example.flightsearch.data.ErreurAuth
import com.example.flightsearch.data.ResultatAuth
import com.example.flightsearch.data.Role
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * L'état des formulaires de connexion et d'inscription.
 */
data class AuthUiState(
    val nom: String = "",
    val courriel: String = "",
    val motDePasse: String = "",
    val confirmation: String = "",
    val role: Role = Role.PASSAGER,
    val erreur: ErreurAuth? = null,
    val enCours: Boolean = false,
    val connecte: Boolean = false,
    val inscriptionReussie: Boolean = false   // vrai quand l'inscription vient de réussir
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Observation de la session de l'utilisateur
    val etatSession: StateFlow<EtatSession> =
        authRepository.utilisateurCourantId
            .map { utilisateurId ->
                if (utilisateurId == null) {
                    EtatSession.Deconnecte
                } else {
                    EtatSession.Connecte
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = EtatSession.Chargement
            )

    fun majNom(valeur: String) =
        _uiState.update {
            it.copy(nom = valeur, erreur = null)
        }

    fun majCourriel(valeur: String) =
        _uiState.update {
            it.copy(courriel = valeur, erreur = null)
        }

    fun majMotDePasse(valeur: String) =
        _uiState.update {
            it.copy(motDePasse = valeur, erreur = null)
        }

    fun majConfirmation(valeur: String) =
        _uiState.update {
            it.copy(confirmation = valeur, erreur = null)
        }

    fun majRole(valeur: Role) =
        _uiState.update {
            it.copy(role = valeur)
        }

    fun seConnecter() {
        val etat = _uiState.value

        if (etat.enCours) return

        if (etat.courriel.isBlank() || etat.motDePasse.isEmpty()) {
            _uiState.update {
                it.copy(erreur = ErreurAuth.CHAMPS_VIDES)
            }
            return
        }

        executer(inscription = false) {
            authRepository.connecter(
                etat.courriel,
                etat.motDePasse
            )
        }
    }

    fun sInscrire() {
        val etat = _uiState.value

        if (etat.enCours) return

        val erreur = when {
            etat.nom.isBlank() ->
                ErreurAuth.NOM_VIDE

            !REGEX_COURRIEL.matches(etat.courriel.trim()) ->
                ErreurAuth.COURRIEL_INVALIDE

            etat.motDePasse.length < LONGUEUR_MIN_MOT_DE_PASSE ->
                ErreurAuth.MOT_DE_PASSE_COURT

            etat.motDePasse != etat.confirmation ->
                ErreurAuth.MOT_DE_PASSE_DIFFERENT

            else -> null
        }

        if (erreur != null) {
            _uiState.update {
                it.copy(erreur = erreur)
            }
            return
        }

        executer(inscription = true) {
            authRepository.inscrire(
                etat.nom,
                etat.courriel,
                etat.motDePasse,
                etat.role
            )
        }
    }

    // Déconnexion de l'utilisateur
    fun deconnecter() {
        viewModelScope.launch {
            authRepository.deconnecter()
        }
    }

    private fun executer(
        inscription: Boolean,
        action: suspend () -> ResultatAuth
    ) {
        _uiState.update {
            it.copy(enCours = true, erreur = null)
        }

        viewModelScope.launch {
            val resultat = try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ResultatAuth.Echec(ErreurAuth.INCONNUE)
            }

            _uiState.update {
                when (resultat) {
                    is ResultatAuth.Succes -> it.copy(
                        enCours = false,
                        connecte = !inscription,
                        inscriptionReussie = inscription,
                        motDePasse = "",
                        confirmation = ""
                    )

                    is ResultatAuth.Echec -> it.copy(
                        enCours = false,
                        erreur = resultat.erreur
                    )
                }
            }
        }
    }

    companion object {
        const val LONGUEUR_MIN_MOT_DE_PASSE = 8

        private val REGEX_COURRIEL =
            Regex("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[APPLICATION_KEY] as FlightSearchApplication

                AuthViewModel(application.container.authRepository)
            }
        }
    }
}
