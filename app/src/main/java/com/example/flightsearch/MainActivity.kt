package com.example.flightsearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.ui.comptes.AuthViewModel
import com.example.flightsearch.ui.navigation.AppNavigation
import com.example.flightsearch.ui.theme.FlightSearchTheme
import com.example.flightsearch.ui.theme.ThemeViewModel

/*class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlightSearchTheme {
                FlightSearchApp()
            }
        }
    }
}*/

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Le rôle de l'utilisateur connecté choisit la palette du thème
            val themeViewModel: ThemeViewModel =
                viewModel(factory = ThemeViewModel.Factory)
            val role by themeViewModel.role.collectAsState()

            FlightSearchTheme(role = role) {

                val authViewModel: AuthViewModel =
                    viewModel(factory = AuthViewModel.Factory)

                val etatSession by authViewModel.etatSession.collectAsState()

                AppNavigation(
                    etatSession = etatSession
                )
            }
        }
    }
}

