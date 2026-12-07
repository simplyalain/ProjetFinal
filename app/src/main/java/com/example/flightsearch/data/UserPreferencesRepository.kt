package com.example.flightsearch.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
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
    }

    val texteRecherche: Flow<String> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { preferences -> preferences[TEXTE_RECHERCHE] ?: "" }

    suspend fun sauvegarderRecherche(texte: String) {
        dataStore.edit { preferences -> preferences[TEXTE_RECHERCHE] = texte }
    }
}
