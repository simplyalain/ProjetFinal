package com.example.flightsearch.api

import retrofit2.http.GET
import retrofit2.http.Query

interface OpenSkyApiService {

    // GET https://opensky-network.org/api/states/all?lamin=..&lomin=..&lamax=..&lomax=..
    @GET("states/all")
    suspend fun getAvions(
        @Query("lamin") latMin: Double,
        @Query("lomin") lonMin: Double,
        @Query("lamax") latMax: Double,
        @Query("lomax") lonMax: Double
    ): ReponseOpenSky
}