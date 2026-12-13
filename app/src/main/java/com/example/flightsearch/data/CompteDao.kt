
package com.example.flightsearch.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CompteDao {

    @Insert
    abstract suspend fun insererUtilisateur(utilisateur: Utilisateur): Long

    @Insert
    abstract suspend fun insererProfil(profil: Profil): Long

    @Query("SELECT * FROM utilisateur WHERE courriel = :courriel LIMIT 1")
    abstract suspend fun getUtilisateurParCourriel(courriel: String): Utilisateur?

    @Query("SELECT * FROM utilisateur WHERE id = :id")
    abstract fun getUtilisateur(id: Long): Flow<Utilisateur?>

    @Query("SELECT * FROM utilisateur WHERE id = :id LIMIT 1")
    abstract suspend fun getUtilisateurUneFois(id: Long): Utilisateur?

    @Query("SELECT * FROM profil WHERE utilisateur_id = :utilisateurId LIMIT 1")
    abstract fun getProfil(utilisateurId: Long): Flow<Profil?>

    @Query("SELECT * FROM profil WHERE utilisateur_id = :utilisateurId LIMIT 1")
    abstract suspend fun getProfilUneFois(utilisateurId: Long): Profil?

    @Update
    abstract suspend fun modifierUtilisateur(utilisateur: Utilisateur)

    @Update
    abstract suspend fun modifierProfil(profil: Profil)

    /** Supprime aussi le profil lié si la relation utilise ON DELETE CASCADE. */
    @Query("DELETE FROM utilisateur WHERE id = :id")
    abstract suspend fun supprimerUtilisateur(id: Long)

    /** Crée le compte et son profil dans une seule transaction. */
    @Transaction
    open suspend fun creerCompte(
        utilisateur: Utilisateur,
        nom: String,
        role: Role
    ): Long {
        val id = insererUtilisateur(utilisateur)

        insererProfil(
            Profil(
                utilisateurId = id,
                nom = nom,
                role = role
            )
        )

        return id
    }
}
