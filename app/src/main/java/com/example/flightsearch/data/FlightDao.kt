package com.example.flightsearch.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FlightDao {

    @Query(
        """
        SELECT * FROM airport
        WHERE iata_code LIKE '%' || :recherche || '%'
           OR name LIKE '%' || :recherche || '%'
        ORDER BY passengers DESC
        """
    )
    fun rechercherAeroports(recherche: String): Flow<List<Airport>>

    @Query("SELECT * FROM airport WHERE iata_code = :code")
    fun getAeroport(code: String): Flow<Airport?>

    @Query("SELECT * FROM airport WHERE iata_code != :codeDepart ORDER BY passengers DESC")
    fun getDestinations(codeDepart: String): Flow<List<Airport>>

    @Query("SELECT * FROM favorite")
    fun getFavoris(): Flow<List<Favorite>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun ajouterFavori(favori: Favorite)

    @Query("DELETE FROM favorite WHERE departure_code = :depart AND destination_code = :destination")
    suspend fun supprimerFavori(depart: String, destination: String)
}
