package com.example.flightsearch.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Le profil d'un utilisateur : nom, photo et rôle.
 * Un seul profil par utilisateur. Supprimer l'utilisateur supprime son profil (CASCADE).
 */
@Entity(
    tableName = "profil",
    foreignKeys = [
        ForeignKey(
            entity = Utilisateur::class,
            parentColumns = ["id"],
            childColumns = ["utilisateur_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["utilisateur_id"], unique = true)]
)
data class Profil(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "utilisateur_id")
    val utilisateurId: Long,

    val nom: String,

    /** Chemin du fichier image dans le stockage interne de l'application (null = pas de photo). */
    @ColumnInfo(name = "photo_chemin")
    val photoChemin: String? = null,

    val role: Role
)
