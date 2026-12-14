package com.example.flightsearch

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.platform.app.InstrumentationRegistry
import com.example.flightsearch.ui.comptes.EtatSession
import com.example.flightsearch.ui.comptes.RoutesComptes
import com.example.flightsearch.ui.navigation.AppNavigation
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppNavigationTest {

    // Configure l'environnement de test Compose
    @get:Rule
    val composeTestRule = createComposeRule()

    // Contrôleur utilisé pour tester la navigation
    private lateinit var navController: TestNavHostController

    @Test
    fun demarrage_afficheConnexion() {

        // Initialise le contrôleur de navigation de test
        composeTestRule.setContent {

            navController = TestNavHostController(
                InstrumentationRegistry.getInstrumentation().targetContext
            )

            navController.navigatorProvider.addNavigator(
                ComposeNavigator()
            )

            // Démarre l'application avec un utilisateur déconnecté
            AppNavigation(
                etatSession = EtatSession.Deconnecte,
                navController = navController
            )
        }

        // Vérifie que la destination actuelle est la connexion
        composeTestRule.runOnIdle {
            assertEquals(
                RoutesComptes.CONNEXION,
                navController.currentDestination?.route
            )
        }
    }

    @Test
    fun connexion_versInscription() {

        // Initialise le contrôleur de navigation de test
        composeTestRule.setContent {

            navController = TestNavHostController(
                InstrumentationRegistry.getInstrumentation().targetContext
            )

            navController.navigatorProvider.addNavigator(
                ComposeNavigator()
            )

            // Démarre avec un utilisateur déconnecté
            AppNavigation(
                etatSession = EtatSession.Deconnecte,
                navController = navController
            )
        }

        // Simule un clic sur le bouton d'inscription
        composeTestRule
            .onNodeWithText("Pas encore de compte ? S'inscrire")
            .performClick()

        // Vérifie que la destination actuelle est l'inscription
        composeTestRule.runOnIdle {
            assertEquals(
                RoutesComptes.INSCRIPTION,
                navController.currentDestination?.route
            )
        }
    }

    @Test
    fun inscription_versConnexion() {

        // Initialise le contrôleur de navigation de test
        composeTestRule.setContent {

            navController = TestNavHostController(
                InstrumentationRegistry.getInstrumentation().targetContext
            )

            navController.navigatorProvider.addNavigator(
                ComposeNavigator()
            )

            // Démarre avec un utilisateur déconnecté
            AppNavigation(
                etatSession = EtatSession.Deconnecte,
                navController = navController
            )
        }

        // Navigue vers la page d'inscription
        composeTestRule
            .onNodeWithText("Pas encore de compte ? S'inscrire")
            .performClick()

        // Simule un clic pour revenir à la connexion
        composeTestRule
            .onNodeWithText("J'ai déjà un compte")
            .performClick()

        // Vérifie que la destination actuelle est la connexion
        composeTestRule.runOnIdle {
            assertEquals(
                RoutesComptes.CONNEXION,
                navController.currentDestination?.route
            )
        }
    }


    @Test
    fun accueil_versProfil() {

        // Initialise le contrôleur de navigation de test
        composeTestRule.setContent {

            navController = TestNavHostController(
                InstrumentationRegistry.getInstrumentation().targetContext
            )

            navController.navigatorProvider.addNavigator(
                ComposeNavigator()
            )

            // Simule un utilisateur connecté
            AppNavigation(
                etatSession = EtatSession.Connecte,
                navController = navController
            )
        }

        // Simule un clic sur le bouton Mon profil
        composeTestRule
            .onNodeWithText("Mon profil")
            .performClick()

        // Vérifie que la destination actuelle est le profil
        composeTestRule.runOnIdle {
            assertEquals(
                RoutesComptes.PROFIL,
                navController.currentDestination?.route
            )
        }
    }

    @Test
    fun profil_versAccueil() {

        // Initialise le contrôleur de navigation de test
        composeTestRule.setContent {

            navController = TestNavHostController(
                InstrumentationRegistry.getInstrumentation().targetContext
            )

            navController.navigatorProvider.addNavigator(
                ComposeNavigator()
            )

            // Simule un utilisateur connecté
            AppNavigation(
                etatSession = EtatSession.Connecte,
                navController = navController
            )
        }

        // Navigue vers la page de profil
        composeTestRule
            .onNodeWithText("Mon profil")
            .performClick()

        // Simule un clic sur le bouton Accueil
        composeTestRule
            .onNodeWithText("Accueil")
            .performClick()

        // Vérifie que la destination actuelle est l'accueil
        composeTestRule.runOnIdle {
            assertEquals(
                RoutesComptes.ACCUEIL,
                navController.currentDestination?.route
            )
        }
    }

    @Test
    fun deconnexion_versConnexion() {

        // Simule une session connectée
        val session = mutableStateOf<EtatSession>(EtatSession.Connecte)

        composeTestRule.setContent {

            // Initialise le contrôleur de navigation de test
            navController = remember {
                TestNavHostController(
                    InstrumentationRegistry.getInstrumentation().targetContext
                ).apply {
                    navigatorProvider.addNavigator(ComposeNavigator())
                }
            }

            AppNavigation(
                etatSession = session.value,
                navController = navController
            )
        }

        // Vérifie que l'utilisateur est sur la page d'accueil
        composeTestRule.runOnIdle {
            assertEquals(
                RoutesComptes.ACCUEIL,
                navController.currentDestination?.route
            )
        }

        // Simule la déconnexion de l'utilisateur
        composeTestRule.runOnIdle {
            session.value = EtatSession.Deconnecte
        }

        // Vérifie que l'utilisateur revient à la connexion
        composeTestRule.runOnIdle {
            assertEquals(
                RoutesComptes.CONNEXION,
                navController.currentDestination?.route
            )
        }
    }



}