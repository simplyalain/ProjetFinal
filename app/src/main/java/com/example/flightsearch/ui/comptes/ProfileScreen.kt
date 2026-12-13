package com.example.flightsearch.ui.comptes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.Role

/** Écran du profil : consulter, créer, modifier (nom, photo, rôle) et supprimer le compte. */
@Composable
fun ProfilScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = ProfilViewModel.Factory)
) {
    val etat by viewModel.uiState.collectAsState()

    // Sélecteur de photo du système : aucune permission nécessaire
    val lanceurPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.choisirPhoto(uri.toString())
    }

    ProfilContenu(
        etat = etat,
        onModifier = viewModel::commencerEdition,
        onAnnuler = viewModel::annulerEdition,
        onEnregistrer = viewModel::enregistrer,
        onNom = viewModel::majNom,
        onRole = viewModel::majRole,
        onChoisirPhoto = {
            lanceurPhoto.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onRetirerPhoto = viewModel::retirerPhoto,
        onDeconnexion = viewModel::deconnecter,
        onSupprimerCompte = viewModel::supprimerCompte,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilContenu(
    etat: ProfilUiState,
    onModifier: () -> Unit,
    onAnnuler: () -> Unit,
    onEnregistrer: () -> Unit,
    onNom: (String) -> Unit,
    onRole: (Role) -> Unit,
    onChoisirPhoto: () -> Unit,
    onRetirerPhoto: () -> Unit,
    onDeconnexion: () -> Unit,
    onSupprimerCompte: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Mon profil") }) }
    ) { innerPadding ->
        when {
            etat.chargement -> Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            // Formulaire : modification, ou création si l'utilisateur n'a pas encore de profil
            etat.enEdition || etat.profil == null -> FormulaireProfil(
                etat = etat,
                onAnnuler = onAnnuler,
                onEnregistrer = onEnregistrer,
                onNom = onNom,
                onRole = onRole,
                onChoisirPhoto = onChoisirPhoto,
                onRetirerPhoto = onRetirerPhoto,
                modifier = Modifier.padding(innerPadding)
            )

            else -> LectureProfil(
                etat = etat,
                onModifier = onModifier,
                onDeconnexion = onDeconnexion,
                onSupprimerCompte = onSupprimerCompte,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun LectureProfil(
    etat: ProfilUiState,
    onModifier: () -> Unit,
    onDeconnexion: () -> Unit,
    onSupprimerCompte: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profil = etat.profil ?: return
    var afficherConfirmation by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ImageProfil(chemin = profil.photoChemin, nom = profil.nom, taille = 120.dp)

        Text(
            text = profil.nom,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.testTag(TestTags.PROFIL_NOM)
        )
        Text(
            text = profil.role.libelle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag(TestTags.PROFIL_ROLE)
        )
        Text(
            text = etat.courriel,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testTag(TestTags.PROFIL_COURRIEL)
        )

        val largeur = Modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()

        Button(onClick = onModifier, modifier = largeur.testTag(TestTags.BOUTON_MODIFIER)) {
            Text("Modifier le profil")
        }
        OutlinedButton(onClick = onDeconnexion, modifier = largeur.testTag(TestTags.BOUTON_DECONNEXION)) {
            Text("Se déconnecter")
        }
        TextButton(
            onClick = { afficherConfirmation = true },
            modifier = Modifier.testTag(TestTags.BOUTON_SUPPRIMER)
        ) {
            Text("Supprimer mon compte", color = MaterialTheme.colorScheme.error)
        }
    }

    if (afficherConfirmation) {
        AlertDialog(
            onDismissRequest = { afficherConfirmation = false },
            title = { Text("Supprimer le compte ?") },
            text = { Text("Votre compte et votre profil seront supprimés définitivement.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        afficherConfirmation = false
                        onSupprimerCompte()
                    },
                    modifier = Modifier.testTag(TestTags.BOUTON_CONFIRMER_SUPPRESSION)
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { afficherConfirmation = false }) { Text("Annuler") }
            }
        )
    }
}

@Composable
private fun FormulaireProfil(
    etat: ProfilUiState,
    onAnnuler: () -> Unit,
    onEnregistrer: () -> Unit,
    onNom: (String) -> Unit,
    onRole: (Role) -> Unit,
    onChoisirPhoto: () -> Unit,
    onRetirerPhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val largeur = Modifier
        .widthIn(max = 480.dp)
        .fillMaxWidth()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (etat.profil == null) {
            Text(
                "Créez votre profil pour continuer.",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        ImageProfil(chemin = etat.photoChemin, nom = etat.nom, taille = 120.dp)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onChoisirPhoto,
                modifier = Modifier.testTag(TestTags.BOUTON_CHOISIR_PHOTO)
            ) {
                Text("Choisir une photo")
            }
            if (etat.photoChemin != null) {
                TextButton(
                    onClick = onRetirerPhoto,
                    modifier = Modifier.testTag(TestTags.BOUTON_RETIRER_PHOTO)
                ) {
                    Text("Retirer")
                }
            }
        }

        OutlinedTextField(
            value = etat.nom,
            onValueChange = onNom,
            label = { Text("Nom") },
            singleLine = true,
            modifier = largeur.testTag(TestTags.CHAMP_NOM)
        )

        SelecteurRole(roleChoisi = etat.role, onChoix = onRole, modifier = largeur)

        etat.erreur?.let {
            Text(
                text = it.message(),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag(TestTags.MESSAGE_ERREUR)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (etat.profil != null) {
                OutlinedButton(
                    onClick = onAnnuler,
                    modifier = Modifier.testTag(TestTags.BOUTON_ANNULER)
                ) {
                    Text("Annuler")
                }
            }
            Button(
                onClick = onEnregistrer,
                modifier = Modifier.testTag(TestTags.BOUTON_ENREGISTRER)
            ) {
                Text("Enregistrer")
            }
        }
    }
}
