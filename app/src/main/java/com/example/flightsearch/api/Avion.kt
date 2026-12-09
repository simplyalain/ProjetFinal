package com.example.flightsearch.api

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive

// 1) La réponse brute d'OpenSky, lue par kotlinx
@Serializable
data class ReponseOpenSky(
    val time: Long,
    val states: List<List<JsonElement>>? = null   // null quand aucun avion n'est dans la zone
)

// 2) Notre modèle propre, utilisé par le reste de l'application
data class Avion(
    val icao24: String,
    val indicatif: String,
    val pays: String,
    val longitude: Double?,
    val latitude: Double?,
    val altitude: Double?,
    val auSol: Boolean,
    val vitesse: Double?
)

// 3) La conversion : un tableau JSON devient un Avion, position par position
fun List<JsonElement>.versAvion(): Avion = Avion(
    icao24 = this[0].jsonPrimitive.content,
    indicatif = this[1].jsonPrimitive.contentOrNull?.trim().orEmpty().ifEmpty { "Inconnu" },
    pays = this[2].jsonPrimitive.content,
    longitude = this[5].jsonPrimitive.doubleOrNull,
    latitude = this[6].jsonPrimitive.doubleOrNull,
    altitude = this[7].jsonPrimitive.doubleOrNull,
    auSol = this[8].jsonPrimitive.booleanOrNull ?: false,
    vitesse = this[9].jsonPrimitive.doubleOrNull
)
