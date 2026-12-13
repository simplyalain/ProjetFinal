
package com.example.flightsearch.data

import android.database.sqlite.SQLiteConstraintException
import com.example.flightsearch.util.MotDePasse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

sealed interface ResultatAuth {
    data class Succes(val utilisateurId: Long) : ResultatAuth
    data class Echec(val erreur: ErreurAuth) : ResultatAuth
}

sealed interface ResultatChangementMotDePasse {
    data object Succes : ResultatChangementMotDePasse
    data object AncienMotDePasseIncorrect : ResultatChangementMotDePasse
    data object CompteIntrouvable : ResultatChangementMotDePasse
}

interface AuthRepository {

    val utilisateurCourantId: Flow<Long?>

    suspend fun inscrire(
        nom: String,
        courriel: String,
        motDePasse: String,
        role: Role
    ): ResultatAuth

    suspend fun connecter(
        courriel: String,
        motDePasse: String
    ): ResultatAuth

    suspend fun deconnecter()

    suspend fun changerMotDePasse(
        ancienMotDePasse: String,
        nouveauMotDePasse: String
    ): ResultatChangementMotDePasse
}

class LocalAuthRepository(
    private val compteDao: CompteDao,
    private val preferences: UserPreferencesRepository
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val utilisateurCourantId: Flow<Long?> =
        preferences.utilisateurCourantId
            .flatMapLatest { id ->
                if (id == null) flowOf(null)
                else compteDao.getUtilisateur(id).map { it?.id }
            }
            .distinctUntilChanged()

    override suspend fun inscrire(
        nom: String,
        courriel: String,
        motDePasse: String,
        role: Role
    ): ResultatAuth {

        val courrielNormalise = normaliser(courriel)

        if (compteDao.getUtilisateurParCourriel(courrielNormalise) != null) {
            return ResultatAuth.Echec(ErreurAuth.COURRIEL_DEJA_UTILISE)
        }

        val sel = MotDePasse.genererSel()

        val hash = withContext(Dispatchers.Default) {
            MotDePasse.hacher(motDePasse, sel)
        }

        val id = try {
            compteDao.creerCompte(
                Utilisateur(
                    courriel = courrielNormalise,
                    motDePasseHash = hash,
                    sel = sel
                ),
                nom.trim(),
                role
            )
        } catch (e: SQLiteConstraintException) {
            return ResultatAuth.Echec(ErreurAuth.COURRIEL_DEJA_UTILISE)
        }

        return ResultatAuth.Succes(id)
    }

    override suspend fun connecter(
        courriel: String,
        motDePasse: String
    ): ResultatAuth {

        val utilisateur =
            compteDao.getUtilisateurParCourriel(normaliser(courriel))
                ?: return ResultatAuth.Echec(
                    ErreurAuth.IDENTIFIANTS_INCORRECTS
                )

        val valide = withContext(Dispatchers.Default) {
            MotDePasse.verifier(
                motDePasse,
                utilisateur.sel,
                utilisateur.motDePasseHash
            )
        }

        if (!valide) {
            return ResultatAuth.Echec(
                ErreurAuth.IDENTIFIANTS_INCORRECTS
            )
        }

        preferences.sauvegarderUtilisateurCourant(utilisateur.id)

        return ResultatAuth.Succes(utilisateur.id)
    }

    override suspend fun deconnecter() {
        preferences.sauvegarderUtilisateurCourant(null)
    }

    override suspend fun changerMotDePasse(
        ancienMotDePasse: String,
        nouveauMotDePasse: String
    ): ResultatChangementMotDePasse {

        val id = utilisateurCourantId.first()
            ?: return ResultatChangementMotDePasse.CompteIntrouvable

        val utilisateur = compteDao.getUtilisateurUneFois(id)
            ?: return ResultatChangementMotDePasse.CompteIntrouvable

        val ancienValide = withContext(Dispatchers.Default) {
            MotDePasse.verifier(
                ancienMotDePasse,
                utilisateur.sel,
                utilisateur.motDePasseHash
            )
        }

        if (!ancienValide) {
            return ResultatChangementMotDePasse.AncienMotDePasseIncorrect
        }

        val nouveauSel = MotDePasse.genererSel()

        val nouveauHash = withContext(Dispatchers.Default) {
            MotDePasse.hacher(nouveauMotDePasse, nouveauSel)
        }

        compteDao.modifierUtilisateur(
            utilisateur.copy(
                motDePasseHash = nouveauHash,
                sel = nouveauSel
            )
        )

        return ResultatChangementMotDePasse.Succes
    }

    private fun normaliser(courriel: String) =
        courriel.trim().lowercase()
}
