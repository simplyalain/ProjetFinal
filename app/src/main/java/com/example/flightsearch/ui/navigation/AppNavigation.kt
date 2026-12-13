
package com.example.flightsearch.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavHostController

import com.example.flightsearch.ui.comptes.RoutesComptes
import com.example.flightsearch.ui.comptes.EtatSession
import com.example.flightsearch.ui.comptes.ConnexionScreen
import com.example.flightsearch.ui.comptes.InscriptionScreen
import com.example.flightsearch.ui.comptes.ProfilScreen
import com.example.flightsearch.ui.FlightSearchScreen

@Composable
fun AppNavigation(
    etatSession: EtatSession
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = RoutesComptes.CONNEXION
    ) {
        composable(RoutesComptes.CONNEXION) {
            ConnexionScreen(
                onVersInscription = {
                    navController.navigate(RoutesComptes.INSCRIPTION)
                }
            )
        }

        composable(RoutesComptes.INSCRIPTION) {
            InscriptionScreen(
                onVersConnexion = {
                    navController.popBackStack()
                }
            )
        }

        composable(RoutesComptes.PROFIL) {
            ProfilScreen()
        }

        composable(RoutesComptes.ACCUEIL) {
            FlightSearchScreen()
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
