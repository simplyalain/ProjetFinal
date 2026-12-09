package com.example.flightsearch.api

interface AvionRepository {
    suspend fun getAvions(): List<Avion>
}

class NetworkAvionRepository(
    private val service: OpenSkyApiService
) : AvionRepository {

    override suspend fun getAvions(): List<Avion> =
        service.getAvions(LAT_MIN, LON_MIN, LAT_MAX, LON_MAX)
            .states.orEmpty()          // null → liste vide
            .map { it.versAvion() }    // chaque tableau JSON → un Avion

    // Rectangle autour de Montréal
    private companion object {
        const val LAT_MIN = 45.3
        const val LON_MIN = -74.1
        const val LAT_MAX = 45.8
        const val LON_MAX = -73.3
    }
}