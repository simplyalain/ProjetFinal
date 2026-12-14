package com.example.flightsearch.ui.avions

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Barre du haut avec un titre et un bouton Retour, autour d'un écran.
 * Le contenu reçoit un Modifier qui évite de passer sous la barre.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcranAvecRetour(
    titre: String,
    onRetour: () -> Unit,
    contenu: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titre) },
                navigationIcon = {
                    TextButton(onClick = onRetour) { Text("← Retour") }
                }
            )
        }
    ) { innerPadding ->
        contenu(Modifier.padding(innerPadding))
    }
}
