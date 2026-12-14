
package com.example.flightsearch.ui.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.flightsearch.ui.comptes.AuthViewModel
import com.example.flightsearch.ui.comptes.ConnexionScreen
import com.example.flightsearch.ui.comptes.EtatSession
import com.example.flightsearch.ui.comptes.InscriptionScreen
import com.example.flightsearch.ui.comptes.ProfilScreen
import com.example.flightsearch.ui.comptes.RoutesComptes
import com.example.flightsearch.ui.FlightSearchApp
import com.example.flightsearch.ui.avions.AvionDetailScreen
import com.example.flightsearch.ui.avions.AvionsListeEtDetail
import com.example.flightsearch.ui.avions.AvionsScreen
import com.example.flightsearch.ui.avions.AvionsViewModel
import com.example.flightsearch.ui.avions.EcranAvecRetour
import com.example.flightsearch.ui.avions.RoutesAvions

/** Clé utilisée pour dire à l'écran de connexion qu'un compte vient d'être créé. */
private const val CLE_COMPTE_CREE = "compte_cree"

@Composable

fun AppNavigation(
    etatSession: EtatSession,
    navController: NavHostController = rememberNavController(),
    largeurEcran: WindowWidthSizeClass = WindowWidthSizeClass.Compact
) {

    val authViewModel: AuthViewModel =
        viewModel(factory = AuthViewModel.Factory)

    // Un seul ViewModel pour la liste ET le détail des avions :
    // créé ici, au-dessus du NavHost, il est partagé par les deux écrans
    val avionsViewModel: AvionsViewModel =
        viewModel(factory = AvionsViewModel.Factory)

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
                onVersAvions = {
                    navController.navigate(RoutesAvions.LISTE)
                },
                onVersProfil = {
                    navController.navigate(RoutesComptes.PROFIL)
                },
                onDeconnexion = {
                    authViewModel.deconnecter()
                }
            )
        }

        // ===== Avions en direct (API OpenSky) =====

        composable(RoutesAvions.LISTE) {
            EcranAvecRetour(
                titre = "Avions en direct",
                onRetour = { navController.popBackStack() }
            ) { modifier ->
                if (largeurEcran == WindowWidthSizeClass.Compact) {
                    // Téléphone : un clic ouvre l'écran détail
                    AvionsScreen(
                        uiState = avionsViewModel.avionsUiState,
                        onReessayer = avionsViewModel::getAvions,
                        onAvionClic = { avion ->
                            navController.navigate(RoutesAvions.detail(avion.icao24))
                        },
                        modifier = modifier
                    )
                } else {
                    // Tablette : liste à gauche, détail à droite, sur le même écran.
                    // rememberSaveable garde l'avion choisi quand on tourne l'appareil.
                    var icao24Choisi by rememberSaveable { mutableStateOf<String?>(null) }

                    AvionsListeEtDetail(
                        uiState = avionsViewModel.avionsUiState,
                        onReessayer = avionsViewModel::getAvions,
                        avionChoisi = icao24Choisi?.let { avionsViewModel.getAvion(it) },
                        onAvionClic = { avion -> icao24Choisi = avion.icao24 },
                        modifier = modifier
                    )
                }
            }
        }

        composable(
            route = RoutesAvions.DETAIL,
            arguments = listOf(
                navArgument(RoutesAvions.ARG_ICAO24) { type = NavType.StringType }
            )
        ) { entree ->
            // On lit l'identifiant de l'avion dans la route (avion/c07b12 -> "c07b12")
            val icao24 = entree.arguments?.getString(RoutesAvions.ARG_ICAO24).orEmpty()

            EcranAvecRetour(
                titre = "Détail de l'avion",
                onRetour = { navController.popBackStack() }
            ) { modifier ->
                AvionDetailScreen(
                    avion = avionsViewModel.getAvion(icao24),
                    modifier = modifier
                )
            }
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
