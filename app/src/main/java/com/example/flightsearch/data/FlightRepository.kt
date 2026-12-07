package com.example.flightsearch.data

import kotlinx.coroutines.flow.Flow

class FlightRepository(private val flightDao: FlightDao) {

    fun rechercherAeroports(recherche: String): Flow<List<Airport>> =
        flightDao.rechercherAeroports(recherche)

    fun getAeroport(code: String): Flow<Airport?> =
        flightDao.getAeroport(code)

    fun getDestinations(codeDepart: String): Flow<List<Airport>> =
        flightDao.getDestinations(codeDepart)

    fun getFavoris(): Flow<List<Favorite>> =
        flightDao.getFavoris()

    suspend fun ajouterFavori(favori: Favorite) =
        flightDao.ajouterFavori(favori)

    suspend fun supprimerFavori(depart: String, destination: String) =
        flightDao.supprimerFavori(depart, destination)
}
