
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.data.Role

/**
 * Écran du profil : consulter, créer, modifier et supprimer le compte.
 */
@Composable
fun ProfilScreen(
    onRetourAccueil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = ProfilViewModel.Factory)
) {
    val etat by viewModel.uiState.collectAsState()

    val lanceurPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.choisirPhoto(uri.toString())
        }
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
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        },
        onRetirerPhoto = viewModel::retirerPhoto,
        onDeconnexion = viewModel::deconnecter,
        onSupprimerCompte = viewModel::supprimerCompte,
        onAncienMotDePasse = viewModel::majAncienMotDePasse,
        onNouveauMotDePasse = viewModel::majNouveauMotDePasse,
        onConfirmationMotDePasse = viewModel::majConfirmationMotDePasse,
        onRetourAccueil = onRetourAccueil,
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
    onAncienMotDePasse: (String) -> Unit,
    onNouveauMotDePasse: (String) -> Unit,
    onConfirmationMotDePasse: (String) -> Unit,
    onRetourAccueil: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text("Mon profil")
                },
                actions = {
                    TextButton(onClick = onRetourAccueil) {
                        Text("Accueil")
                    }
                }
            )
        }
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

            etat.enEdition || etat.profil == null -> FormulaireProfil(
                etat = etat,
                onAnnuler = onAnnuler,
                onEnregistrer = onEnregistrer,
                onNom = onNom,
                onRole = onRole,
                onChoisirPhoto = onChoisirPhoto,
                onRetirerPhoto = onRetirerPhoto,
                onAncienMotDePasse = onAncienMotDePasse,
                onNouveauMotDePasse = onNouveauMotDePasse,
                onConfirmationMotDePasse = onConfirmationMotDePasse,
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

    var afficherConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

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

        ImageProfil(
            chemin = profil.photoChemin,
            nom = profil.nom,
            taille = 120.dp
        )

        Text(
            text = profil.nom,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = profil.role.libelle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = etat.courriel,
            style = MaterialTheme.typography.bodyMedium
        )

        Button(
            onClick = onModifier,
            modifier = largeur
        ) {
            Text("Modifier le profil")
        }

        OutlinedButton(
            onClick = onDeconnexion,
            modifier = largeur
        ) {
            Text("Se déconnecter")
        }

        TextButton(
            onClick = {
                afficherConfirmation = true
            }
        ) {
            Text(
                "Supprimer mon compte",
                color = MaterialTheme.colorScheme.error
            )
        }
    }

    if (afficherConfirmation) {
        AlertDialog(
            onDismissRequest = {
                afficherConfirmation = false
            },
            title = {
                Text("Supprimer le compte ?")
            },
            text = {
                Text(
                    "Votre compte et votre profil seront supprimés définitivement."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        afficherConfirmation = false
                        onSupprimerCompte()
                    }
                ) {
                    Text(
                        "Supprimer",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        afficherConfirmation = false
                    }
                ) {
                    Text("Annuler")
                }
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
    onAncienMotDePasse: (String) -> Unit,
    onNouveauMotDePasse: (String) -> Unit,
    onConfirmationMotDePasse: (String) -> Unit,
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

        Text(
            text = if (etat.profil == null) {
                "Créer mon profil"
            } else {
                "Modifier mon profil"
            },
            style = MaterialTheme.typography.headlineSmall
        )

        if (etat.profil == null) {
            Text(
                "Créez votre profil pour continuer.",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // ---------- Informations personnelles ----------

        ImageProfil(
            chemin = etat.photoChemin,
            nom = etat.nom,
            taille = 120.dp
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onChoisirPhoto,
                enabled = !etat.changementMotDePasseEnCours
            ) {
                Text("Choisir une photo")
            }

            if (etat.photoChemin != null) {
                TextButton(
                    onClick = onRetirerPhoto,
                    enabled = !etat.changementMotDePasseEnCours
                ) {
                    Text("Retirer")
                }
            }
        }

        OutlinedTextField(
            value = etat.nom,
            onValueChange = onNom,
            label = {
                Text("Nom")
            },
            singleLine = true,
            enabled = !etat.changementMotDePasseEnCours,
            modifier = largeur
        )

        SelecteurRole(
            roleChoisi = etat.role,
            onChoix = onRole,
            modifier = largeur
        )

        etat.erreur?.let {
            Text(
                text = it.message(),
                color = MaterialTheme.colorScheme.error,
                modifier = largeur
            )
        }

        // ---------- Sécurité du compte ----------

        Text(
            text = "Sécurité du compte",
            style = MaterialTheme.typography.titleMedium,
            modifier = largeur
        )

        Text(
            text = "Laissez les trois champs vides si vous ne souhaitez pas changer votre mot de passe.",
            style = MaterialTheme.typography.bodySmall,
            modifier = largeur
        )

        OutlinedTextField(
            value = etat.ancienMotDePasse,
            onValueChange = onAncienMotDePasse,
            label = {
                Text("Ancien mot de passe")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            enabled = !etat.changementMotDePasseEnCours,
            modifier = largeur
        )

        OutlinedTextField(
            value = etat.nouveauMotDePasse,
            onValueChange = onNouveauMotDePasse,
            label = {
                Text("Nouveau mot de passe")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            enabled = !etat.changementMotDePasseEnCours,
            modifier = largeur
        )

        OutlinedTextField(
            value = etat.confirmationMotDePasse,
            onValueChange = onConfirmationMotDePasse,
            label = {
                Text("Confirmer le nouveau mot de passe")
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            enabled = !etat.changementMotDePasseEnCours,
            modifier = largeur
        )

        etat.erreurMotDePasse?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = largeur
            )
        }

        // ---------- Boutons ----------

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (etat.profil != null) {
                OutlinedButton(
                    onClick = onAnnuler,
                    enabled = !etat.changementMotDePasseEnCours
                ) {
                    Text("Annuler")
                }
            }

            Button(
                onClick = onEnregistrer,
                enabled = !etat.changementMotDePasseEnCours
            ) {
                if (etat.changementMotDePasseEnCours) {
                    CircularProgressIndicator()
                } else {
                    Text("Enregistrer")
                }
            }
        }
    }
}
