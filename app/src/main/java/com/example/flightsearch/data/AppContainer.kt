package com.example.flightsearch.data

import android.content.Context

class AppContainer(private val context: Context) {
    val flightRepository: FlightRepository by lazy {
        FlightRepository(FlightDatabase.getDatabase(context).flightDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }
}
