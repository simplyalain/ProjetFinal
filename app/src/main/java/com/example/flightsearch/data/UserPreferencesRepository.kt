package com.example.flightsearch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "preferences_recherche")

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private companion object {
        val TEXTE_RECHERCHE = stringPreferencesKey("texte_recherche")
        val UTILISATEUR_COURANT = longPreferencesKey("utilisateur_courant_id")
    }

    val texteRecherche: Flow<String> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { preferences -> preferences[TEXTE_RECHERCHE] ?: "" }

    suspend fun sauvegarderRecherche(texte: String) {
        dataStore.edit { preferences -> preferences[TEXTE_RECHERCHE] = texte }
    }

    /** L'id de l'utilisateur connecté (session conservée même après la fermeture de l'application). */
    val utilisateurCourantId: Flow<Long?> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { preferences -> preferences[UTILISATEUR_COURANT] }

    suspend fun sauvegarderUtilisateurCourant(id: Long?) {
        dataStore.edit { preferences ->
            if (id == null) preferences.remove(UTILISATEUR_COURANT)
            else preferences[UTILISATEUR_COURANT] = id
        }
    }
}
