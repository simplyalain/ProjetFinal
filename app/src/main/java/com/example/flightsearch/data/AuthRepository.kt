
package com.example.flightsearch.data

import android.database.sqlite.SQLiteConstraintException
import com.example.flightsearch.util.MotDePasse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

sealed interface ResultatAuth {
    data class Succes(val utilisateurId: Long) : ResultatAuth
    data class Echec(val erreur: ErreurAuth) : ResultatAuth
}

interface AuthRepository {

    /**
     * L'id de l'utilisateur connecté, ou null s'il n'y en a pas
     * (ou si son compte n'existe plus).
     */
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

        // Le compte est créé, mais l'utilisateur n'est pas connecté.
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

        // La session est créée uniquement après une connexion réussie.
        preferences.sauvegarderUtilisateurCourant(utilisateur.id)

        return ResultatAuth.Succes(utilisateur.id)
    }

    override suspend fun deconnecter() {
        preferences.sauvegarderUtilisateurCourant(null)
    }

    private fun normaliser(courriel: String) =
        courriel.trim().lowercase()
}
