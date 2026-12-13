package com.example.flightsearch.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** Le compte de l'utilisateur connecté : son courriel et son profil (null s'il n'est pas encore créé). */
data class CompteCourant(
    val utilisateurId: Long,
    val courriel: String,
    val profil: Profil?
)

interface ProfilRepository {
    val compteCourant: Flow<CompteCourant?>

    /** Crée le profil s'il n'existe pas, sinon le modifie (Create + Update). */
    suspend fun enregistrerProfil(nom: String, role: Role, photoChemin: String?)

    /** Copie la photo choisie dans l'application et retourne son chemin (null en cas d'échec). */
    suspend fun enregistrerPhoto(uriTexte: String): String?

    fun supprimerFichierPhoto(chemin: String)

    /** Supprime l'utilisateur, son profil, sa photo et termine la session (Delete). */
    suspend fun supprimerCompte()
}

class LocalProfilRepository(
    private val compteDao: CompteDao,
    private val authRepository: AuthRepository,
    private val stockagePhoto: StockagePhoto
) : ProfilRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val compteCourant: Flow<CompteCourant?> = authRepository.utilisateurCourantId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else combine(compteDao.getUtilisateur(id), compteDao.getProfil(id)) { utilisateur, profil ->
                utilisateur?.let { CompteCourant(it.id, it.courriel, profil) }
            }
        }

    override suspend fun enregistrerProfil(nom: String, role: Role, photoChemin: String?) {
        val id = authRepository.utilisateurCourantId.first() ?: return
        val existant = compteDao.getProfilUneFois(id)
        if (existant == null) {
            compteDao.insererProfil(
                Profil(utilisateurId = id, nom = nom.trim(), role = role, photoChemin = photoChemin)
            )
        } else {
            val anciennePhoto = existant.photoChemin
            if (anciennePhoto != null && anciennePhoto != photoChemin) {
                stockagePhoto.supprimer(anciennePhoto)
            }
            compteDao.modifierProfil(
                existant.copy(nom = nom.trim(), role = role, photoChemin = photoChemin)
            )
        }
    }

    override suspend fun enregistrerPhoto(uriTexte: String): String? {
        val id = authRepository.utilisateurCourantId.first() ?: return null
        return stockagePhoto.enregistrer(uriTexte, id)
    }

    override fun supprimerFichierPhoto(chemin: String) {
        stockagePhoto.supprimer(chemin)
    }

    override suspend fun supprimerCompte() {
        val id = authRepository.utilisateurCourantId.first() ?: return
        val photo = compteDao.getProfilUneFois(id)?.photoChemin
        compteDao.supprimerUtilisateur(id)          // le profil est supprimé en cascade
        photo?.let { stockagePhoto.supprimer(it) }
        authRepository.deconnecter()
    }
}
