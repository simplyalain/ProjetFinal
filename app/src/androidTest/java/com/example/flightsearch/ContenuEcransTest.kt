package com.example.flightsearch

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasProgressBarRangeInfo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.flightsearch.api.Avion
import com.example.flightsearch.data.ErreurAuth
import com.example.flightsearch.ui.avions.AvionDetailScreen
import com.example.flightsearch.ui.avions.AvionsListeEtDetail
import com.example.flightsearch.ui.avions.AvionsScreen
import com.example.flightsearch.ui.avions.AvionsUiState
import com.example.flightsearch.ui.comptes.AuthUiState
import com.example.flightsearch.ui.comptes.ConnexionContenu
import com.example.flightsearch.ui.theme.FlightSearchTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Tests de CONTENU des écrans : on donne un état à l'écran (sans ViewModel, sans Internet)
 * et on vérifie ce qui est affiché, ainsi que les clics.
 * Possible parce que les écrans sont « sans état » : ils reçoivent tout en paramètres.
 */
class ContenuEcransTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // Deux avions connus d'avance
    private val avionEnVol = Avion(
        icao24 = "c07b12", indicatif = "ACA871", pays = "Canada",
        longitude = -73.74, latitude = 45.47, altitude = 1524.0, auSol = false, vitesse = 120.3
    )
    private val avionAuSol = Avion(
        icao24 = "a1b2c3", indicatif = "WJA123", pays = "États-Unis",
        longitude = -73.75, latitude = 45.46, altitude = null, auSol = true, vitesse = 0.0
    )

    // ===================== ÉCRAN LISTE DES AVIONS =====================

    @Test
    fun avions_succes_afficheLesAvions() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionsScreen(
                    uiState = AvionsUiState.Succes(listOf(avionEnVol, avionAuSol)),
                    onReessayer = {},
                    onAvionClic = {}
                )
            }
        }

        composeTestRule.onNodeWithText("ACA871").assertIsDisplayed()
        composeTestRule.onNodeWithText("Canada").assertIsDisplayed()
        composeTestRule.onNodeWithText("Altitude : 1524 m").assertIsDisplayed()
        composeTestRule.onNodeWithText("WJA123").assertIsDisplayed()
        composeTestRule.onNodeWithText("Au sol").assertIsDisplayed()
    }

    @Test
    fun avions_listeVide_afficheAucunAvion() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionsScreen(
                    uiState = AvionsUiState.Succes(emptyList()),
                    onReessayer = {},
                    onAvionClic = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Aucun avion dans la zone pour le moment.").assertIsDisplayed()
    }

    @Test
    fun avions_chargement_afficheIndicateur() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionsScreen(
                    uiState = AvionsUiState.Chargement,
                    onReessayer = {},
                    onAvionClic = {}
                )
            }
        }

        // Le cercle de chargement est un indicateur de progression « indéterminé »
        composeTestRule
            .onNode(hasProgressBarRangeInfo(ProgressBarRangeInfo.Indeterminate))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("ACA871").assertDoesNotExist()
    }

    @Test
    fun avions_erreur_afficheMessageEtBoutonReessayer() {
        var reessayerAppele = false

        composeTestRule.setContent {
            FlightSearchTheme {
                AvionsScreen(
                    uiState = AvionsUiState.Erreur,
                    onReessayer = { reessayerAppele = true },
                    onAvionClic = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Impossible de charger les avions.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Réessayer").performClick()

        assertTrue(reessayerAppele)
    }

    @Test
    fun avions_clicSurUneCarte_transmetLeBonAvion() {
        var avionClique: Avion? = null

        composeTestRule.setContent {
            FlightSearchTheme {
                AvionsScreen(
                    uiState = AvionsUiState.Succes(listOf(avionEnVol, avionAuSol)),
                    onReessayer = {},
                    onAvionClic = { avionClique = it }
                )
            }
        }

        composeTestRule.onNodeWithText("WJA123").performClick()

        assertEquals(avionAuSol, avionClique)
    }

    // ===================== ÉCRAN DÉTAIL D'UN AVION =====================

    @Test
    fun detail_afficheLesInformations() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionDetailScreen(avion = avionEnVol)
            }
        }

        composeTestRule.onNodeWithText("ACA871").assertIsDisplayed()
        composeTestRule.onNodeWithText("c07b12").assertIsDisplayed()
        composeTestRule.onNodeWithText("Canada").assertIsDisplayed()
        composeTestRule.onNodeWithText("En vol").assertIsDisplayed()
        composeTestRule.onNodeWithText("1524 m").assertIsDisplayed()
        // 120,3 m/s × 3,6 = 433 km/h
        composeTestRule.onNodeWithText("433 km/h").assertIsDisplayed()
    }

    @Test
    fun detail_valeursManquantes_afficheInconnue() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionDetailScreen(avion = avionAuSol)
            }
        }

        composeTestRule.onNodeWithText("Au sol").assertIsDisplayed()
        composeTestRule.onNodeWithText("Inconnue").assertIsDisplayed()   // altitude null
    }

    @Test
    fun detail_avionNull_afficheIntrouvable() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionDetailScreen(avion = null)
            }
        }

        composeTestRule.onNodeWithText("Avion introuvable.").assertIsDisplayed()
    }

    // ===================== TABLETTE : LISTE + DÉTAIL =====================

    @Test
    fun tablette_aucunAvionChoisi_afficheInvitation() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionsListeEtDetail(
                    uiState = AvionsUiState.Succes(listOf(avionEnVol, avionAuSol)),
                    onReessayer = {},
                    avionChoisi = null,
                    onAvionClic = {}
                )
            }
        }

        composeTestRule.onNodeWithText("ACA871").assertIsDisplayed()
        composeTestRule.onNodeWithText("Choisissez un avion dans la liste.").assertIsDisplayed()
    }

    @Test
    fun tablette_avionChoisi_afficheListeEtDetailEnMemeTemps() {
        composeTestRule.setContent {
            FlightSearchTheme {
                AvionsListeEtDetail(
                    uiState = AvionsUiState.Succes(listOf(avionEnVol, avionAuSol)),
                    onReessayer = {},
                    avionChoisi = avionEnVol,
                    onAvionClic = {}
                )
            }
        }

        // La liste (à gauche) est toujours là…
        composeTestRule.onNodeWithText("WJA123").assertIsDisplayed()
        // …et le détail (à droite) est affiché en même temps
        composeTestRule.onNodeWithText("Identifiant ICAO24").assertIsDisplayed()
        composeTestRule.onNodeWithText("433 km/h").assertIsDisplayed()
        composeTestRule.onNodeWithText("Choisissez un avion dans la liste.").assertDoesNotExist()
    }

    // ===================== ÉCRAN DE CONNEXION =====================

    @Test
    fun connexion_afficheLeFormulaire() {
        composeTestRule.setContent {
            FlightSearchTheme {
                ConnexionContenu(
                    etat = AuthUiState(),
                    onCourriel = {}, onMotDePasse = {}, onConnexion = {}, onVersInscription = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Courriel").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mot de passe").assertIsDisplayed()
        composeTestRule.onNodeWithText("Se connecter").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pas encore de compte ? S'inscrire").assertIsDisplayed()
    }

    @Test
    fun connexion_apresInscription_afficheMessageConfirmation() {
        val message = "Compte créé ! Vous pouvez maintenant vous connecter."

        composeTestRule.setContent {
            FlightSearchTheme {
                ConnexionContenu(
                    etat = AuthUiState(),
                    onCourriel = {}, onMotDePasse = {}, onConnexion = {}, onVersInscription = {},
                    messageConfirmation = message
                )
            }
        }

        composeTestRule.onNodeWithText(message).assertIsDisplayed()
    }

    @Test
    fun connexion_sansMessage_nAffichePasDeConfirmation() {
        composeTestRule.setContent {
            FlightSearchTheme {
                ConnexionContenu(
                    etat = AuthUiState(),
                    onCourriel = {}, onMotDePasse = {}, onConnexion = {}, onVersInscription = {}
                )
            }
        }

        composeTestRule
            .onNodeWithText("Compte créé ! Vous pouvez maintenant vous connecter.")
            .assertDoesNotExist()
    }

    @Test
    fun connexion_erreur_afficheLeMessageDErreur() {
        composeTestRule.setContent {
            FlightSearchTheme {
                ConnexionContenu(
                    etat = AuthUiState(erreur = ErreurAuth.IDENTIFIANTS_INCORRECTS),
                    onCourriel = {}, onMotDePasse = {}, onConnexion = {}, onVersInscription = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Courriel ou mot de passe incorrect.").assertIsDisplayed()
    }

    @Test
    fun connexion_clicSurSeConnecter_appelleOnConnexion() {
        var connexionAppelee = false

        composeTestRule.setContent {
            FlightSearchTheme {
                ConnexionContenu(
                    etat = AuthUiState(),
                    onCourriel = {}, onMotDePasse = {},
                    onConnexion = { connexionAppelee = true },
                    onVersInscription = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Se connecter").performClick()

        assertTrue(connexionAppelee)
    }
}
