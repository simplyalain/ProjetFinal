package com.example.flightsearch.ui.comptes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import com.example.flightsearch.data.message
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.Role

/**
 * Écran d'inscription : crée le compte ET le profil (nom, rôle).
 * Quand l'inscription réussit, on appelle onInscriptionReussie (retour à la connexion avec un message).
 */
@Composable
fun InscriptionScreen(
    onVersConnexion: () -> Unit,
    modifier: Modifier = Modifier,
    onInscriptionReussie: () -> Unit = onVersConnexion,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val etat by viewModel.uiState.collectAsState()

    // Quand l'inscription réussit, on quitte cette page (une seule fois, pas à chaque redessin)
    LaunchedEffect(etat.inscriptionReussie) {
        if (etat.inscriptionReussie) onInscriptionReussie()
    }

    InscriptionContenu(
        etat = etat,
        onNom = viewModel::majNom,
        onCourriel = viewModel::majCourriel,
        onMotDePasse = viewModel::majMotDePasse,
        onConfirmation = viewModel::majConfirmation,
        onRole = viewModel::majRole,
        onInscription = viewModel::sInscrire,
        onVersConnexion = onVersConnexion,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InscriptionContenu(
    etat: AuthUiState,
    onNom: (String) -> Unit,
    onCourriel: (String) -> Unit,
    onMotDePasse: (String) -> Unit,
    onConfirmation: (String) -> Unit,
    onRole: (Role) -> Unit,
    onInscription: () -> Unit,
    onVersConnexion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Créer un compte") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val largeur = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()

            OutlinedTextField(
                value = etat.nom,
                onValueChange = onNom,
                label = { Text("Nom") },
                singleLine = true,
                modifier = largeur//.testTag(TestTags.CHAMP_NOM)
            )
            OutlinedTextField(
                value = etat.courriel,
                onValueChange = onCourriel,
                label = { Text("Courriel") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = largeur//.testTag(TestTags.CHAMP_COURRIEL)
            )
            OutlinedTextField(
                value = etat.motDePasse,
                onValueChange = onMotDePasse,
                label = { Text("Mot de passe (8 caractères minimum)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = largeur//.testTag(TestTags.CHAMP_MOT_DE_PASSE)
            )
            OutlinedTextField(
                value = etat.confirmation,
                onValueChange = onConfirmation,
                label = { Text("Confirmer le mot de passe") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = largeur//.testTag(TestTags.CHAMP_CONFIRMATION)
            )

            SelecteurRole(
                roleChoisi = etat.role,
                onChoix = onRole,
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
            )

            etat.erreur?.let {
                Text(
                    text = it.message(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier//.testTag(TestTags.MESSAGE_ERREUR)
                )
            }

            Button(
                onClick = onInscription,
                enabled = !etat.enCours,
                modifier = largeur//.testTag(TestTags.BOUTON_INSCRIPTION)
            ) {
                if (etat.enCours) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Créer mon compte")
                }
            }

            TextButton(
                onClick = onVersConnexion,
                modifier = Modifier//.testTag(TestTags.BOUTON_VERS_CONNEXION)
            ) {
                Text("J'ai déjà un compte")
            }
        }
    }
}
