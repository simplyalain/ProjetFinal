package com.example.flightsearch.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.Airport
import com.example.flightsearch.data.Favorite
import com.example.flightsearch.ui.theme.BlancCasse
import com.example.flightsearch.ui.theme.BleuPale
import com.example.flightsearch.ui.theme.BleuMarine
import com.example.flightsearch.ui.theme.VertFavori

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchApp(viewModel: FlightViewModel = viewModel(factory = FlightViewModel.Factory)) {
    val recherche by viewModel.recherche.collectAsState()
    val aeroportChoisi by viewModel.aeroportChoisi.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val destinations by viewModel.destinations.collectAsState()
    val favoris by viewModel.favoris.collectAsState()

    Scaffold(
        containerColor = BlancCasse,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Flight Search",
                        color = BleuMarine
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BlancCasse
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = recherche,
                onValueChange = viewModel::majRecherche,
                label = {
                    Text("Aéroport (nom ou code IATA)")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BleuMarine,
                    unfocusedBorderColor = BleuMarine,
                    focusedLabelColor = BleuMarine,
                    unfocusedLabelColor = BleuMarine,
                    cursorColor = BleuMarine,
                    focusedTextColor = BleuMarine,
                    unfocusedTextColor = BleuMarine
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            val choisi = aeroportChoisi
            when {
                choisi != null -> ListeVols(
                    depart = choisi,
                    destinations = destinations,
                    favoris = favoris,
                    onFavori = viewModel::basculerFavori
                )

                recherche.isNotBlank() -> ListeSuggestions(
                    suggestions = suggestions,
                    onClic = viewModel::choisirAeroport
                )

                else -> ListeFavoris(
                    favoris = favoris,
                    onFavori = viewModel::basculerFavori
                )
            }
        }
    }
}

@Composable
fun ListeSuggestions(suggestions: List<Airport>, onClic: (Airport) -> Unit) {
    LazyColumn {
        items(suggestions, key = { it.id }) { aeroport ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClic(aeroport) }
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    aeroport.iataCode,
                    fontWeight = FontWeight.Bold,
                    color = BleuMarine
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    aeroport.name,
                    color = BleuMarine
                )
            }

            HorizontalDivider(color = BleuPale)
        }
    }
}

@Composable
fun ListeVols(
    depart: Airport,
    destinations: List<Airport>,
    favoris: List<Favorite>,
    onFavori: (String, String, Boolean) -> Unit
) {
    Text(
        "Vols depuis ${depart.iataCode}",
        style = MaterialTheme.typography.titleMedium,
        color = BleuMarine
    )

    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(destinations, key = { it.id }) { destination ->
            val estFavori = favoris.any {
                it.departureCode == depart.iataCode &&
                        it.destinationCode == destination.iataCode
            }

            CarteRoute(
                codeDepart = depart.iataCode,
                nomDepart = depart.name,
                codeArrivee = destination.iataCode,
                nomArrivee = destination.name,
                estFavori = estFavori,
                onFavori = {
                    onFavori(depart.iataCode, destination.iataCode, estFavori)
                }
            )
        }
    }
}

@Composable
fun ListeFavoris(favoris: List<Favorite>, onFavori: (String, String, Boolean) -> Unit) {
    Text(
        "Routes favorites",
        style = MaterialTheme.typography.titleMedium,
        color = BleuMarine
    )

    Spacer(modifier = Modifier.height(8.dp))

    if (favoris.isEmpty()) {
        Text(
            "Aucun favori pour l'instant.",
            color = BleuMarine
        )
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(favoris, key = { it.id }) { favori ->
                CarteRoute(
                    codeDepart = favori.departureCode,
                    codeArrivee = favori.destinationCode,
                    estFavori = true,
                    onFavori = {
                        onFavori(favori.departureCode, favori.destinationCode, true)
                    }
                )
            }
        }
    }
}

@Composable
fun CarteRoute(
    codeDepart: String,
    codeArrivee: String,
    estFavori: Boolean,
    onFavori: () -> Unit,
    nomDepart: String = "",
    nomArrivee: String = ""
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = BleuPale
        )
    ) {
        // Row permet de placer les informations et le favori côte à côte
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Informations sur le vol
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "DÉPART",
                    style = MaterialTheme.typography.labelSmall,
                    color = BleuMarine
                )

                Text(
                    "$codeDepart  $nomDepart",
                    fontWeight = FontWeight.Bold,
                    color = BleuMarine
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    "ARRIVÉE",
                    style = MaterialTheme.typography.labelSmall,
                    color = BleuMarine
                )

                Text(
                    "$codeArrivee  $nomArrivee",
                    fontWeight = FontWeight.Bold,
                    color = BleuMarine
                )
            }

            // Bouton pour ajouter ou retirer un favori
            TextButton(onClick = onFavori) {
                Text(
                    if (estFavori) "★" else "☆",
                    fontSize = 28.sp,
                    color = VertFavori
                )
            }
        }
    }
}