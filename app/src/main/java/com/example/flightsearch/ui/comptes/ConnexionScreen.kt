package com.example.flightsearch.ui.comptes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.message
/**
 * Écran de connexion. Après une connexion réussie, la navigation change d'écran toute seule
 * (voir NavigationSelonSession) : cet écran n'a pas besoin de callback de succès.
 */
@Composable
fun ConnexionScreen(
    onVersInscription: () -> Unit,
    modifier: Modifier = Modifier,
    messageConfirmation: String? = null,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val etat by viewModel.uiState.collectAsState()
    ConnexionContenu(
        etat = etat,
        onCourriel = viewModel::majCourriel,
        onMotDePasse = viewModel::majMotDePasse,
        onConnexion = viewModel::seConnecter,
        onVersInscription = onVersInscription,
        messageConfirmation = messageConfirmation,
        modifier = modifier
    )
    //TestInscription()
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnexionContenu(
    etat: AuthUiState,
    onCourriel: (String) -> Unit,
    onMotDePasse: (String) -> Unit,
    onConnexion: () -> Unit,
    onVersInscription: () -> Unit,
    modifier: Modifier = Modifier,
    messageConfirmation: String? = null
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Flight Search") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Connexion", style = MaterialTheme.typography.headlineMedium)

            OutlinedTextField(
                value = etat.courriel,
                onValueChange = onCourriel,
                label = { Text("Courriel") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    //.testTag(TestTags.CHAMP_COURRIEL)
            )
            OutlinedTextField(
                value = etat.motDePasse,
                onValueChange = onMotDePasse,
                label = { Text("Mot de passe") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    //.testTag(TestTags.CHAMP_MOT_DE_PASSE)
            )

            // Message de confirmation (ex. : après une inscription réussie)
            messageConfirmation?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            etat.erreur?.let {
                Text(
                    text = it.message(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier//.testTag(TestTags.MESSAGE_ERREUR)
                )
            }

            Button(
                onClick = onConnexion,
                enabled = !etat.enCours,
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    //.testTag(TestTags.BOUTON_CONNEXION)
            ) {
                if (etat.enCours) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Se connecter")
                }
            }

            TextButton(
                onClick = onVersInscription,
                modifier = Modifier//.testTag(TestTags.BOUTON_VERS_INSCRIPTION)
            ) {
                Text("Pas encore de compte ? S'inscrire")
            }
        }
    }
}
