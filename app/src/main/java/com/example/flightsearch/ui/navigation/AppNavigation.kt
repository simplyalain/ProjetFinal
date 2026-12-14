
package com.example.flightsearch.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import com.example.flightsearch.ui.comptes.AuthViewModel
import com.example.flightsearch.ui.comptes.ConnexionScreen
import com.example.flightsearch.ui.comptes.EtatSession
import com.example.flightsearch.ui.comptes.InscriptionScreen
import com.example.flightsearch.ui.comptes.ProfilScreen
import com.example.flightsearch.ui.comptes.RoutesComptes
import com.example.flightsearch.ui.FlightSearchApp

/** Clé utilisée pour dire à l'écran de connexion qu'un compte vient d'être créé. */
private const val CLE_COMPTE_CREE = "compte_cree"

@Composable

fun AppNavigation(
    etatSession: EtatSession,
    navController: NavHostController = rememberNavController()
) {

    val authViewModel: AuthViewModel =
        viewModel(factory = AuthViewModel.Factory)

    NavHost(
        navController = navController,
        startDestination = RoutesComptes.CONNEXION
    ) {
        composable(RoutesComptes.CONNEXION) { entree ->
            // Devient vrai quand on revient ici après une inscription réussie
            val compteCree by entree.savedStateHandle
                .getStateFlow(CLE_COMPTE_CREE, false)
                .collectAsState()

            ConnexionScreen(
                onVersInscription = {
                    navController.navigate(RoutesComptes.INSCRIPTION)
                },
                messageConfirmation =
                    if (compteCree) "Compte créé ! Vous pouvez maintenant vous connecter." else null
            )
        }

        composable(RoutesComptes.INSCRIPTION) {
            InscriptionScreen(
                onVersConnexion = {
                    navController.popBackStack()
                },
                onInscriptionReussie = {
                    // On prévient l'écran de connexion (l'écran précédent), puis on y retourne
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(CLE_COMPTE_CREE, true)
                    navController.popBackStack()
                }
            )
        }

        composable(RoutesComptes.PROFIL) {
            ProfilScreen(
                onRetourAccueil = {
                    navController.popBackStack()
                }
            )
        }

        composable(RoutesComptes.ACCUEIL) {
            FlightSearchApp(
                onVersProfil = {
                    navController.navigate(RoutesComptes.PROFIL)
                },
                onDeconnexion = {
                    authViewModel.deconnecter()
                }
            )
        }
    }

    NavigationSelonSession(
        navController = navController,
        etat = etatSession,
        routeAccueil = RoutesComptes.ACCUEIL
    )
}

@Composable
fun NavigationSelonSession(
    navController: NavHostController,
    etat: EtatSession,
    routeAccueil: String
) {
    val entree by navController.currentBackStackEntryAsState()
    val route = entree?.destination?.route

    LaunchedEffect(etat, route) {
        val surEcranAuth =
            route == RoutesComptes.CONNEXION ||
                    route == RoutesComptes.INSCRIPTION

        when (etat) {
            EtatSession.Connecte -> {
                if (surEcranAuth) {
                    navController.navigate(routeAccueil) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            EtatSession.Deconnecte -> {
                if (route != null && !surEcranAuth) {
                    navController.navigate(RoutesComptes.CONNEXION) {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            }

            EtatSession.Chargement -> Unit
        }
    }
}
