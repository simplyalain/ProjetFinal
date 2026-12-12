package com.example.flightsearch.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Le compte : courriel + mot de passe haché */
@Entity(
    tableName = "utilisateur",
    indices = [Index(value = ["courriel"], unique = true)]
)
data class Utilisateur(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val courriel: String,

    @ColumnInfo(name = "mot_de_passe_hash")
    val motDePasseHash: String,

    val sel: String
)
