package com.example.flightsearch.fake

import com.example.flightsearch.api.Avion
import com.example.flightsearch.api.AvionRepository
import java.io.IOException

class FakeAvionRepository(
    private val avions: List<Avion> = FakeDataSource.avions,
    private val leverErreur: Boolean = false
) : AvionRepository {

    override suspend fun getAvions(): List<Avion> {
        if (leverErreur) throw IOException("Pas d'Internet (simulé)")
        return avions
    }
}
