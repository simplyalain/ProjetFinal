package com.example.flightsearch.ui.avions

/** Les routes de la partie « avions en direct » (API OpenSky). */
object RoutesAvions {
    const val LISTE = "avions"

    /** Nom du paramètre de la route du détail. */
    const val ARG_ICAO24 = "icao24"

    /** Route avec une partie variable entre accolades : avion/{icao24}. */
    const val DETAIL = "avion/{$ARG_ICAO24}"

    /** Construit la vraie route d'un avion, ex. : detail("c07b12") donne "avion/c07b12". */
    fun detail(icao24: String) = "avion/$icao24"
}
