package com.example.flightsearch.ui.avions

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.flightsearch.api.Avion
import com.example.flightsearch.ui.theme.FlightSearchTheme

// ===================== ÉCRAN LISTE =====================

@Composable
fun AvionsScreen(
    uiState: AvionsUiState,
    onReessayer: () -> Unit,
    onAvionClic: (Avion) -> Unit,
    modifier: Modifier = Modifier
) {
    when (uiState) {
        is AvionsUiState.Chargement -> EcranChargement(modifier)
        is AvionsUiState.Erreur -> EcranErreur(onReessayer, modifier)
        is AvionsUiState.Succes -> ListeAvions(uiState.avions, onAvionClic, modifier)
    }
}

@Composable
private fun EcranChargement(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EcranErreur(onReessayer: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Impossible de charger les avions.")
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onReessayer) { Text("Réessayer") }
    }
}

@Composable
private fun ListeAvions(
    avions: List<Avion>,
    onAvionClic: (Avion) -> Unit,
    modifier: Modifier = Modifier
) {
    if (avions.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Aucun avion dans la zone pour le moment.")
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(avions, key = { it.icao24 }) { avion ->
            CarteAvion(avion = avion, onClic = { onAvionClic(avion) })
        }
    }
}

@Composable
private fun CarteAvion(avion: Avion, onClic: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClic)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(avion.indicatif, style = MaterialTheme.typography.titleMedium)
            Text(avion.pays, style = MaterialTheme.typography.bodyMedium)
            Text(
                if (avion.auSol) "Au sol"
                else "Altitude : ${avion.altitude?.toInt() ?: "?"} m"
            )
        }
    }
}

// ===================== ÉCRAN DÉTAIL =====================

@Composable
fun AvionDetailScreen(avion: Avion?, modifier: Modifier = Modifier) {
    if (avion == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Avion introuvable.")
        }
        return
    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(avion.indicatif, style = MaterialTheme.typography.headlineMedium)
        LigneInfo("Identifiant ICAO24", avion.icao24)
        LigneInfo("Pays d'origine", avion.pays)
        LigneInfo("Statut", if (avion.auSol) "Au sol" else "En vol")
        LigneInfo("Altitude", avion.altitude?.let { "${it.toInt()} m" } ?: "Inconnue")
        LigneInfo("Vitesse", avion.vitesse?.let { "${(it * 3.6).toInt()} km/h" } ?: "Inconnue")
        LigneInfo(
            "Position",
            if (avion.latitude != null && avion.longitude != null)
                "%.4f, %.4f".format(avion.latitude, avion.longitude)
            else "Inconnue"
        )
    }
}

@Composable
private fun LigneInfo(libelle: String, valeur: String) {
    Column {
        Text(libelle, style = MaterialTheme.typography.labelMedium)
        Text(valeur, style = MaterialTheme.typography.bodyLarge)
    }
}

// ===================== TABLETTE : LISTE + DÉTAIL =====================

/**
 * Pour les grands écrans : la liste à gauche, le détail de l'avion choisi à droite.
 * Réutilise les deux écrans existants ; chaque moitié prend la même largeur (weight 1f).
 */
@Composable
fun AvionsListeEtDetail(
    uiState: AvionsUiState,
    onReessayer: () -> Unit,
    avionChoisi: Avion?,
    onAvionClic: (Avion) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        AvionsScreen(
            uiState = uiState,
            onReessayer = onReessayer,
            onAvionClic = onAvionClic,
            modifier = Modifier.weight(1f)
        )

        VerticalDivider()

        if (avionChoisi == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Text("Choisissez un avion dans la liste.")
            }
        } else {
            AvionDetailScreen(
                avion = avionChoisi,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ===================== APERÇUS =====================

private val avionExemple = Avion(
    icao24 = "c07b12", indicatif = "ACA871", pays = "Canada",
    longitude = -73.74, latitude = 45.47, altitude = 1524.0, auSol = false, vitesse = 120.3
)

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Nuit")
@Composable
private fun AvionsScreenPreview() {
    FlightSearchTheme {
        Surface {
            AvionsScreen(
                uiState = AvionsUiState.Succes(
                    listOf(avionExemple, avionExemple.copy(icao24 = "a1b2c3", indicatif = "WJA123"))
                ),
                onReessayer = {},
                onAvionClic = {}
            )
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Nuit")
@Composable
private fun AvionDetailScreenPreview() {
    FlightSearchTheme {
        Surface {
            AvionDetailScreen(avion = avionExemple)
        }
    }
}

@Preview(showBackground = true, device = Devices.TABLET, name = "Tablette")
@Composable
private fun AvionsListeEtDetailPreview() {
    FlightSearchTheme {
        Surface {
            AvionsListeEtDetail(
                uiState = AvionsUiState.Succes(
                    listOf(avionExemple, avionExemple.copy(icao24 = "a1b2c3", indicatif = "WJA123"))
                ),
                onReessayer = {},
                avionChoisi = avionExemple,
                onAvionClic = {}
            )
        }
    }
}
