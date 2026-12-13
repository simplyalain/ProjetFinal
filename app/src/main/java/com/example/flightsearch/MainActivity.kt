package com.example.flightsearch
import com.example.flightsearch.ui.comptes.ConnexionScreen
import android.os.Bundle
import com.example.flightsearch.ui.comptes.EtatSession
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.flightsearch.ui.navigation.AppNavigation
import androidx.activity.enableEdgeToEdge
import com.example.flightsearch.ui.FlightSearchApp
import com.example.flightsearch.ui.theme.FlightSearchTheme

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
            FlightSearchTheme {
                AppNavigation(
                    etatSession = EtatSession.Deconnecte
                )
            }
        }
    }
}
