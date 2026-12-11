package com.example.neighbourhoodpulse.ui.postcode

import com.example.neighbourhoodpulse.domain.postcode.SavedPlacesRepository
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedPlacesViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun aNewViewModelLoadsSavedPlacesAndRemovalUpdatesTheList() = runTest {
        val repository = TestSavedPlacesRepository()
        val viewModel = SavedPlacesViewModel(repository)
        advanceUntilIdle()
        viewModel.setSaved(POSTCODE, true)
        advanceUntilIdle()
        assertEquals(setOf(POSTCODE), viewModel.uiState.value.postcodes)

        val reopenedViewModel = SavedPlacesViewModel(repository)
        advanceUntilIdle()
        assertEquals(setOf(POSTCODE), reopenedViewModel.uiState.value.postcodes)
        reopenedViewModel.setSaved(POSTCODE, false)
        advanceUntilIdle()
        assertEquals(SavedPlacesUiState(), reopenedViewModel.uiState.value)
    }

    @Test
    fun failedWriteKeepsThePreviousListAndAllowsRetry() = runTest {
        val repository = TestSavedPlacesRepository()
        val viewModel = SavedPlacesViewModel(repository)
        advanceUntilIdle()
        repository.failWrites = true

        viewModel.setSaved(POSTCODE, true)
        advanceUntilIdle()
        assertEquals(SavedPlacesUiState(hasError = true), viewModel.uiState.value)

        repository.failWrites = false
        viewModel.setSaved(POSTCODE, true)
        advanceUntilIdle()
        assertEquals(SavedPlacesUiState(postcodes = setOf(POSTCODE)), viewModel.uiState.value)
    }

    private class TestSavedPlacesRepository : SavedPlacesRepository {
        var failWrites = false
        private val postcodes = mutableSetOf<String>()

        override suspend fun savedPostcodes(): Set<String> = postcodes.toSet()

        override suspend fun setSaved(postcode: String, isSaved: Boolean): Set<String> {
            if (failWrites) throw IOException("Simulated storage failure")
            if (isSaved) postcodes.add(postcode) else postcodes.remove(postcode)
            return postcodes.toSet()
        }
    }

    private companion object {
        const val POSTCODE = "SW1A 1AA"
    }
}
