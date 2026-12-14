
package com.example.flightsearch.ui.comptes

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.flightsearch.FlightSearchApplication
import com.example.flightsearch.data.Role
import com.example.flightsearch.data.ResultatAuth

@Composable
fun TestInscription() {
    val context = LocalContext.current
    val application = context.applicationContext as FlightSearchApplication
    val authRepository = application.container.authRepository
    val scope = rememberCoroutineScope()

    var resultat by remember { mutableStateOf("Aucun compte créé") }

    Button(
        onClick = {
            scope.launch {
                val reponse = authRepository.inscrire(
                    nom = "Alain",
                    courriel = "test@gmail.com",
                    motDePasse = "Test123456",
                    role = Role.PASSAGER
                )

                resultat = when (reponse) {
                    is ResultatAuth.Succes -> {
                        authRepository.deconnecter()
                        "Compte créé ! ID : ${reponse.utilisateurId}"
                    }

                    is ResultatAuth.Echec -> {
                        "Échec de l'inscription : ${reponse.erreur}"
                    }
                }
            }
        },
        modifier = Modifier
    ) {
        Text("Créer un utilisateur de test")
    }
    Text(resultat)
}


