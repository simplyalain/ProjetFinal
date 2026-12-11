package com.example.flightsearch.fake

import com.example.flightsearch.api.Avion

object FakeDataSource {
    val avion1 = Avion("c07b12", "ACA871", "Canada", -73.74, 45.47, 1524.0, false, 120.3)
    val avion2 = Avion("a1b2c3", "WJA123", "Canada", -73.60, 45.50, 0.0, true, 0.0)
    val avions = listOf(avion1, avion2)
}
