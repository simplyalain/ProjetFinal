package com.example.flightsearch.data

import android.content.Context
import com.example.flightsearch.api.AvionRepository
import com.example.flightsearch.api.NetworkAvionRepository
import com.example.flightsearch.api.OpenSkyApiService
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class AppContainer(private val context: Context) {
    val flightRepository: FlightRepository by lazy {
        FlightRepository(FlightDatabase.getDatabase(context).flightDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    // ---------- API OpenSky ----------
    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://opensky-network.org/api/")
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val openSkyService: OpenSkyApiService by lazy {
        retrofit.create(OpenSkyApiService::class.java)
    }

    val avionRepository: AvionRepository by lazy {
        NetworkAvionRepository(openSkyService)
    }
}