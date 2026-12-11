package com.example.neighbourhoodpulse.ui.postcode

import androidx.lifecycle.SavedStateHandle
import com.example.neighbourhoodpulse.data.repository.FakePostcodeRepository
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupError
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupResult
import com.example.neighbourhoodpulse.domain.postcode.PostcodeRepository
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PostcodeViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun restoresTheDraftAndLastSubmittedPostcodeSeparately() = runTest {
        val savedState = SavedStateHandle()
        val viewModel = PostcodeViewModel(savedState, FakePostcodeRepository())

        viewModel.onPostcodeChanged("  SW1A 1AA  ")
        assertTrue(viewModel.submitPostcode())
        advanceUntilIdle()
        viewModel.onPostcodeChanged("EH1 1YZ")

        val restoredViewModel = PostcodeViewModel(savedState, FakePostcodeRepository())
        assertEquals(PostcodeUiState("EH1 1YZ", "SW1A 1AA"), restoredViewModel.uiState.value)
    }

    @Test
    fun blankSubmissionKeepsTheLastSubmittedPostcode() = runTest {
        val viewModel = PostcodeViewModel(SavedStateHandle(), FakePostcodeRepository())
        viewModel.onPostcodeChanged("SW1A 1AA")
        assertTrue(viewModel.submitPostcode())
        advanceUntilIdle()

        viewModel.onPostcodeChanged("  ")

        assertFalse(viewModel.submitPostcode())
        assertEquals("SW1A 1AA", viewModel.uiState.value.submittedPostcode)
    }

    @Test
    fun pendingLookupKeepsItsPostcodeAndRejectsAnotherSubmission() = runTest {
        val viewModel = PostcodeViewModel(SavedStateHandle(), FakePostcodeRepository())
        viewModel.onPostcodeChanged("SW1A 1AA")
        assertTrue(viewModel.submitPostcode())

        assertTrue(viewModel.uiState.value.isLoading)
        assertEquals("", viewModel.uiState.value.submittedPostcode)
        viewModel.onPostcodeChanged("EH1 1YZ")
        assertFalse(viewModel.submitPostcode())
        advanceUntilIdle()

        assertEquals(
            PostcodeUiState(
                postcodeInput = "EH1 1YZ",
                submittedPostcode = "SW1A 1AA",
                resolvedPostcode = ResolvedPostcode("SW1A 1AA", 0.0, 0.0),
                showResults = true,
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun retryRepeatsTheFailedPostcodeEvenAfterTheDraftChanges() = runTest {
        val viewModel = PostcodeViewModel(SavedStateHandle(), FakePostcodeRepository())
        assertFalse(viewModel.retryLookup())

        viewModel.onPostcodeChanged("EH1 1YZ")
        assertTrue(viewModel.submitPostcode())
        advanceUntilIdle()

        assertEquals(
            PostcodeUiState(
                postcodeInput = "EH1 1YZ",
                lookupFailure = PostcodeLookupFailure("EH1 1YZ", PostcodeLookupError.TEMPORARY),
            ),
            viewModel.uiState.value,
        )

        viewModel.onPostcodeChanged("SW1A 1AA")
        assertTrue(viewModel.retryLookup())
        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.lookupFailure)
        assertFalse(viewModel.retryLookup())
        advanceUntilIdle()

        assertEquals(
            PostcodeUiState(
                postcodeInput = "SW1A 1AA",
                submittedPostcode = "EH1 1YZ",
                resolvedPostcode = ResolvedPostcode("EH1 1YZ", 0.0, 0.0),
                showResults = true,
            ),
            viewModel.uiState.value,
        )
        assertFalse(viewModel.retryLookup())
    }

    @Test
    fun unknownPostcodeClearsLoadingAndAllowsTheUserToEdit() = runTest {
        val repository = object : PostcodeRepository {
            override suspend fun lookup(postcode: String): PostcodeLookupResult =
                PostcodeLookupResult.Failure(PostcodeLookupError.NOT_FOUND)
        }
        val viewModel = PostcodeViewModel(SavedStateHandle(), repository)
        viewModel.onPostcodeChanged("ZZ99ZZ")
        assertTrue(viewModel.submitPostcode())
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(PostcodeLookupError.NOT_FOUND, viewModel.uiState.value.lookupFailure?.error)
        assertFalse(viewModel.retryLookup())
        assertFalse(viewModel.uiState.value.showResults)

        viewModel.onPostcodeChanged("SW1A 1AA")
        assertNull(viewModel.uiState.value.lookupFailure)
    }

    @Test
    fun backToSearchKeepsTheDraftAndTheNextSuccessfulSearchOpensResults() = runTest {
        val viewModel = PostcodeViewModel(SavedStateHandle(), FakePostcodeRepository())
        viewModel.onPostcodeChanged("SW1A 1AA")
        assertTrue(viewModel.submitPostcode())
        assertFalse(viewModel.uiState.value.showResults)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showResults)

        viewModel.backToSearch()
        assertFalse(viewModel.uiState.value.showResults)
        assertEquals("SW1A 1AA", viewModel.uiState.value.postcodeInput)

        assertTrue(viewModel.submitPostcode())
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.showResults)
    }
}
