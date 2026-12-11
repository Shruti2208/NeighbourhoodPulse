package com.example.neighbourhoodpulse

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.neighbourhoodpulse.ui.crime.CrimeErrorScreen
import com.example.neighbourhoodpulse.ui.crime.CrimeLookupStatus
import com.example.neighbourhoodpulse.ui.crime.CrimeResultsScreen
import com.example.neighbourhoodpulse.ui.crime.CrimeUiState
import com.example.neighbourhoodpulse.ui.crime.CrimeViewModel
import com.example.neighbourhoodpulse.ui.crimeDetails.CrimeDetailsScreen
import com.example.neighbourhoodpulse.ui.postcode.PostcodeScreen
import com.example.neighbourhoodpulse.ui.postcode.PostcodeViewModel
import com.example.neighbourhoodpulse.ui.postcode.SavedPlacesViewModel
import com.example.neighbourhoodpulse.ui.theme.ForestGreen
import com.example.neighbourhoodpulse.ui.theme.NeighbourhoodPulseTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val postcodeViewModel: PostcodeViewModel by viewModels()
    private val crimeViewModel: CrimeViewModel by viewModels()
    private val savedPlacesViewModel: SavedPlacesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        lifecycleScope.launch {
            postcodeViewModel.uiState
                .map { state -> state.resolvedPostcode.takeIf { state.showResults } }
                .distinctUntilChanged()
                .filterNotNull()
                .collect { crimeViewModel.onPostcodeResolved(it) }
        }
        setContent {
            NeighbourhoodPulseTheme {
                val uiState by postcodeViewModel.uiState.collectAsStateWithLifecycle()
                val crimeState by crimeViewModel.uiState.collectAsStateWithLifecycle()
                val savedPlacesState by savedPlacesViewModel.uiState.collectAsStateWithLifecycle()
                val resultsLocation = uiState.resolvedPostcode.takeIf { uiState.showResults }
                val resultsState = crimeState.takeIf { it.location == resultsLocation }
                val failure = resultsState?.status as? CrimeLookupStatus.Failed
                val selectedCategory = resultsState?.selectedCategory
                val selectedReport = (resultsState?.status as? CrimeLookupStatus.Loaded)?.report
                BackHandler(enabled = resultsLocation != null) {
                    if (selectedCategory == null) {
                        backToSearch()
                    } else {
                        crimeViewModel.backToResults()
                    }
                }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .windowInsetsTopHeight(WindowInsets.statusBars)
                                .background(ForestGreen),
                        )
                    },
                ) { innerPadding ->
                    val screenModifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()
                    if (resultsLocation == null) {
                        PostcodeScreen(
                            uiState = uiState,
                            savedPostcodes = savedPlacesState.postcodes,
                            onPostcodeChanged = postcodeViewModel::onPostcodeChanged,
                            onSubmit = postcodeViewModel::submitPostcode,
                            onRetry = postcodeViewModel::retryLookup,
                            onSavedPlaceSelected = ::openSavedPlace,
                            modifier = screenModifier,
                        )
                    } else {
                        val resultsScrollState = rememberScrollState()
                        when {
                            failure != null -> CrimeErrorScreen(
                                isTemporary = failure.isTemporary,
                                onTryAgain = crimeViewModel::retryLookup,
                                onBackToSearch = ::backToSearch,
                                modifier = screenModifier,
                            )
                            selectedCategory != null && selectedReport != null -> CrimeDetailsScreen(
                                category = selectedCategory,
                                report = selectedReport,
                                onBack = crimeViewModel::backToResults,
                                modifier = screenModifier,
                            )
                            else -> CrimeResultsScreen(
                                location = resultsLocation,
                                state = resultsState ?: CrimeUiState(
                                    location = resultsLocation,
                                    status = CrimeLookupStatus.Loading,
                                ),
                                savedPlacesState = savedPlacesState,
                                onSavedPlaceChanged = { isSaved ->
                                    savedPlacesViewModel.setSaved(resultsLocation.postcode, isSaved)
                                },
                                onBack = ::backToSearch,
                                onMonthSelected = crimeViewModel::selectMonth,
                                onLoadTrend = crimeViewModel::loadTrend,
                                onCategorySelected = crimeViewModel::openCategoryDetails,
                                scrollState = resultsScrollState,
                                modifier = screenModifier,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun openSavedPlace(postcode: String) {
        if (postcodeViewModel.uiState.value.isLoading) return
        // A saved place always starts at the latest month, even if an older one was open before.
        crimeViewModel.resetLookup()
        postcodeViewModel.onPostcodeChanged(postcode)
        postcodeViewModel.submitPostcode()
    }

    private fun backToSearch() {
        postcodeViewModel.backToSearch()
        crimeViewModel.dismissFailure()
    }
}
