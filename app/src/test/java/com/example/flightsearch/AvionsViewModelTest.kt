package com.example.flightsearch

import com.example.flightsearch.fake.FakeAvionRepository
import com.example.flightsearch.fake.FakeDataSource
import com.example.flightsearch.rules.TestDispatcherRule
import com.example.flightsearch.ui.avions.AvionsUiState
import com.example.flightsearch.ui.avions.AvionsViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AvionsViewModelTest {

    @get:Rule
    val testDispatcher = TestDispatcherRule()

    @Test
    fun avionsViewModel_getAvions_etatSucces(): Unit = runTest {
        val viewModel = AvionsViewModel(FakeAvionRepository())
        assertEquals(AvionsUiState.Succes(FakeDataSource.avions), viewModel.avionsUiState)
    }

    @Test
    fun avionsViewModel_getAvions_etatErreur(): Unit = runTest {
        val viewModel = AvionsViewModel(FakeAvionRepository(leverErreur = true))
        assertEquals(AvionsUiState.Erreur, viewModel.avionsUiState)
    }

    @Test
    fun avionsViewModel_getAvion_trouveLeBonAvion() = runTest {
        val viewModel = AvionsViewModel(FakeAvionRepository())
        assertEquals(FakeDataSource.avion1, viewModel.getAvion("c07b12"))
    }

    @Test
    fun avionsViewModel_getAvion_identifiantInconnu_retourneNull(): Unit = runTest {
        val viewModel = AvionsViewModel(FakeAvionRepository())
        assertNull(viewModel.getAvion("inconnu"))
    }

    @Test
    fun avionsViewModel_getAvion_apresErreur_retourneNull() = runTest {
        val viewModel = AvionsViewModel(FakeAvionRepository(leverErreur = true))
        assertNull(viewModel.getAvion("c07b12"))
    }
}
