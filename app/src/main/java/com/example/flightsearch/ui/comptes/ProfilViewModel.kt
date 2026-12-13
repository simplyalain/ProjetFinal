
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
import com.example.flightsearch.data.ResultatChangementMotDePasse
import com.example.flightsearch.data.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ErreurProfil {
    NOM_VIDE,
    PHOTO_ECHEC,
    ENREGISTREMENT_ECHEC
}

fun ErreurProfil.message(): String = when (this) {
    ErreurProfil.NOM_VIDE ->
        "Veuillez saisir votre nom."

    ErreurProfil.PHOTO_ECHEC ->
        "Impossible d'enregistrer la photo."

    ErreurProfil.ENREGISTREMENT_ECHEC ->
        "Une erreur est survenue pendant l'enregistrement du profil."
}

data class ProfilUiState(
    val chargement: Boolean = true,
    val courriel: String = "",
    val profil: Profil? = null,
    val enEdition: Boolean = false,
    val nom: String = "",
    val role: Role = Role.PASSAGER,
    val photoChemin: String? = null,
    val erreur: ErreurProfil? = null,

    // Changement du mot de passe
    val ancienMotDePasse: String = "",
    val nouveauMotDePasse: String = "",
    val confirmationMotDePasse: String = "",
    val messageMotDePasse: String? = null,
    val erreurMotDePasse: String? = null,
    val changementMotDePasseEnCours: Boolean = false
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
                    if (compte == null) {
                        etat.copy(
                            chargement = true,
                            profil = null
                        )
                    } else {
                        etat.copy(
                            chargement = false,
                            courriel = compte.courriel,
                            profil = compte.profil
                        )
                    }
                }
            }
        }
    }

    // ---------- Édition du profil ----------

    fun commencerEdition() {
        _uiState.update { etat ->
            etat.copy(
                enEdition = true,
                nom = etat.profil?.nom.orEmpty(),
                role = etat.profil?.role ?: Role.PASSAGER,
                photoChemin = etat.profil?.photoChemin,
                erreur = null,
                ancienMotDePasse = "",
                nouveauMotDePasse = "",
                confirmationMotDePasse = "",
                erreurMotDePasse = null,
                messageMotDePasse = null,
                changementMotDePasseEnCours = false
            )
        }
    }

    fun annulerEdition() {
        val etat = _uiState.value
        supprimerPhotoDuBrouillon(etat)

        _uiState.update {
            it.copy(
                enEdition = false,
                photoChemin = null,
                erreur = null,
                ancienMotDePasse = "",
                nouveauMotDePasse = "",
                confirmationMotDePasse = "",
                erreurMotDePasse = null,
                messageMotDePasse = null,
                changementMotDePasseEnCours = false
            )
        }
    }

    fun majNom(valeur: String) {
        _uiState.update {
            it.copy(
                nom = valeur,
                erreur = null
            )
        }
    }

    fun majRole(valeur: Role) {
        _uiState.update {
            it.copy(role = valeur)
        }
    }

    fun choisirPhoto(uriTexte: String) {
        viewModelScope.launch {
            val chemin = profilRepository.enregistrerPhoto(uriTexte)

            if (chemin == null) {
                _uiState.update {
                    it.copy(erreur = ErreurProfil.PHOTO_ECHEC)
                }
            } else {
                supprimerPhotoDuBrouillon(_uiState.value)

                _uiState.update {
                    it.copy(
                        photoChemin = chemin,
                        erreur = null
                    )
                }
            }
        }
    }

    fun retirerPhoto() {
        supprimerPhotoDuBrouillon(_uiState.value)

        _uiState.update {
            it.copy(photoChemin = null)
        }
    }

    // ---------- Champs du mot de passe ----------

    fun majAncienMotDePasse(valeur: String) {
        _uiState.update {
            it.copy(
                ancienMotDePasse = valeur,
                erreurMotDePasse = null,
                messageMotDePasse = null
            )
        }
    }

    fun majNouveauMotDePasse(valeur: String) {
        _uiState.update {
            it.copy(
                nouveauMotDePasse = valeur,
                erreurMotDePasse = null,
                messageMotDePasse = null
            )
        }
    }

    fun majConfirmationMotDePasse(valeur: String) {
        _uiState.update {
            it.copy(
                confirmationMotDePasse = valeur,
                erreurMotDePasse = null,
                messageMotDePasse = null
            )
        }
    }

    // ---------- Enregistrement du profil et du mot de passe ----------

    fun enregistrer() {
        val etat = _uiState.value

        if (etat.changementMotDePasseEnCours) return

        if (etat.nom.isBlank()) {
            _uiState.update {
                it.copy(erreur = ErreurProfil.NOM_VIDE)
            }
            return
        }

        val champsMotDePasseVides =
            etat.ancienMotDePasse.isBlank() &&
                    etat.nouveauMotDePasse.isBlank() &&
                    etat.confirmationMotDePasse.isBlank()

        // Si un seul ou deux champs sont remplis, on refuse.
        if (!champsMotDePasseVides) {

            if (
                etat.ancienMotDePasse.isBlank() ||
                etat.nouveauMotDePasse.isBlank() ||
                etat.confirmationMotDePasse.isBlank()
            ) {
                _uiState.update {
                    it.copy(
                        erreurMotDePasse = "Veuillez remplir les trois champs du mot de passe."
                    )
                }
                return
            }

            if (etat.nouveauMotDePasse.length < 8) {
                _uiState.update {
                    it.copy(
                        erreurMotDePasse =
                            "Le nouveau mot de passe doit contenir au moins 8 caractères."
                    )
                }
                return
            }

            if (etat.ancienMotDePasse == etat.nouveauMotDePasse) {
                _uiState.update {
                    it.copy(
                        erreurMotDePasse =
                            "Choisissez un mot de passe différent de l'ancien."
                    )
                }
                return
            }

            if (etat.nouveauMotDePasse != etat.confirmationMotDePasse) {
                _uiState.update {
                    it.copy(
                        erreurMotDePasse =
                            "Les mots de passe ne correspondent pas."
                    )
                }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    changementMotDePasseEnCours = true,
                    erreur = null,
                    erreurMotDePasse = null,
                    messageMotDePasse = null
                )
            }

            try {
                // 1. Changer le mot de passe si les champs sont remplis.
                if (!champsMotDePasseVides) {
                    when (
                        authRepository.changerMotDePasse(
                            etat.ancienMotDePasse,
                            etat.nouveauMotDePasse
                        )
                    ) {
                        ResultatChangementMotDePasse.Succes -> {
                            // Le changement est réussi.
                        }

                        ResultatChangementMotDePasse.AncienMotDePasseIncorrect -> {
                            _uiState.update {
                                it.copy(
                                    erreurMotDePasse =
                                        "Votre ancien mot de passe est incorrect."
                                )
                            }
                            return@launch
                        }

                        ResultatChangementMotDePasse.CompteIntrouvable -> {
                            _uiState.update {
                                it.copy(
                                    erreurMotDePasse =
                                        "Impossible de retrouver votre compte."
                                )
                            }
                            return@launch
                        }
                    }
                }

                // 2. Enregistrer les informations du profil.
                profilRepository.enregistrerProfil(
                    etat.nom,
                    etat.role,
                    etat.photoChemin
                )

                // 3. Fermer le formulaire et effacer les champs sensibles.
                _uiState.update {
                    it.copy(
                        enEdition = false,
                        erreur = null,
                        erreurMotDePasse = null,
                        ancienMotDePasse = "",
                        nouveauMotDePasse = "",
                        confirmationMotDePasse = "",
                        messageMotDePasse = null
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        erreur = ErreurProfil.ENREGISTREMENT_ECHEC
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(changementMotDePasseEnCours = false)
                }
            }
        }
    }

    // ---------- Suppression et session ----------

    fun supprimerCompte() {
        viewModelScope.launch {
            profilRepository.supprimerCompte()
        }
    }

    fun deconnecter() {
        viewModelScope.launch {
            authRepository.deconnecter()
        }
    }

    // ---------- Gestion des photos ----------

    private fun supprimerPhotoDuBrouillon(etat: ProfilUiState) {
        val brouillon = etat.photoChemin

        if (brouillon != null && brouillon != etat.profil?.photoChemin) {
            profilRepository.supprimerFichierPhoto(brouillon)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application =
                    this[APPLICATION_KEY] as FlightSearchApplication

                ProfilViewModel(
                    application.container.profilRepository,
                    application.container.authRepository
                )
            }
        }
    }
}
