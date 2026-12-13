package com.example.flightsearch.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Migration 1 -> 2 : ajout des tables utilisateur et profil (partie comptes).
 *
 * IMPORTANT : si une autre personne ajoute aussi des tables ou des colonnes (code ICAO,
 * favoris par aéroport, cache de vols), les instructions SQL doivent être ajoutées DANS CETTE
 * MÊME migration (une seule version 2 pour tout le monde).
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `utilisateur` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`courriel` TEXT NOT NULL, " +
                    "`mot_de_passe_hash` TEXT NOT NULL, " +
                    "`sel` TEXT NOT NULL)"
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_utilisateur_courriel` " +
                    "ON `utilisateur` (`courriel`)"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `profil` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`utilisateur_id` INTEGER NOT NULL, " +
                    "`nom` TEXT NOT NULL, " +
                    "`photo_chemin` TEXT, " +
                    "`role` TEXT NOT NULL, " +
                    "FOREIGN KEY(`utilisateur_id`) REFERENCES `utilisateur`(`id`) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE)"
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_profil_utilisateur_id` " +
                    "ON `profil` (`utilisateur_id`)"
        )
    }
}
