package com.example.neighbourhoodpulse.ui.crime

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neighbourhoodpulse.domain.crime.CrimeRepository
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

@HiltViewModel
class CrimeViewModel @Inject constructor(
    private val repository: CrimeRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CrimeUiState())
    val uiState = _uiState.asStateFlow()
    private var lookupJob: Job? = null
    private var trendJob: Job? = null

    fun onPostcodeResolved(location: ResolvedPostcode) {
        // The Activity can reconnect after rotation and deliver the same location again.
        if (uiState.value.location == location) return
        trendJob?.cancel()

        if ("Scotland".equals(location.country, ignoreCase = true)) {
            lookupJob?.cancel()
            _uiState.value = CrimeUiState(location, CrimeLookupStatus.UnsupportedLocation)
            return
        }
        startLookup(CrimeUiState(location))
    }

    fun resetLookup() {
        lookupJob?.cancel()
        trendJob?.cancel()
        _uiState.value = CrimeUiState()
    }

    fun selectMonth(month: String) {
        val state = uiState.value
        if (month == state.selectedMonth || month !in state.availableMonths) return
        startLookup(state.copy(selectedMonth = month))
    }

    fun retryLookup() {
        val state = uiState.value
        if (state.status is CrimeLookupStatus.Failed) startLookup(state)
    }

    fun dismissFailure() {
        // Allow a fresh search for the same postcode after leaving the error screen.
        if (uiState.value.status is CrimeLookupStatus.Failed) resetLookup()
    }

    fun loadTrend() {
        val state = uiState.value
        val location = state.location ?: return
        val report = (state.status as? CrimeLookupStatus.Loaded)?.report ?: return
        if (state.trend is CrimeTrendState.Loading) return
        val previous = (state.trend as? CrimeTrendState.Loaded)?.months.orEmpty()
        if (previous.isNotEmpty() && previous.all { it.incidentCount != null }) return

        val knownCounts = previous.associate { it.month to it.incidentCount } +
            (report.month to report.incidents.size)
        val months = state.availableMonths.take(6).asReversed()
        _uiState.update { it.copy(trend = CrimeTrendState.Loading) }
        trendJob = viewModelScope.launch {
            // Keep requests sequential and reuse totals already available for this postcode.
            val totals = months.map { month ->
                ensureActive()
                CrimeTrendMonth(month, knownCounts[month] ?: loadIncidentCount(location, month))
            }
            ensureActive()
            _uiState.update { it.copy(trend = CrimeTrendState.Loaded(totals)) }
        }
    }

    private suspend fun loadIncidentCount(location: ResolvedPostcode, month: String): Int? = try {
        repository.streetCrimes(location, month).incidents.size
    } catch (_: IOException) {
        null
    } catch (_: HttpException) {
        null
    } catch (_: SerializationException) {
        null
    }

    fun openCategoryDetails(category: String?) {
        _uiState.update { state ->
            val report = (state.status as? CrimeLookupStatus.Loaded)?.report ?: return@update state
            val selection = report.categoryBreakdown().firstOrNull { it.category == category }
                ?: return@update state
            state.copy(selectedCategory = selection)
        }
    }

    fun backToResults() {
        _uiState.update { it.copy(selectedCategory = null) }
    }

    private fun startLookup(request: CrimeUiState) {
        val location = request.location ?: return
        lookupJob?.cancel()
        val loadingState = request.copy(status = CrimeLookupStatus.Loading, selectedCategory = null)
        _uiState.value = loadingState
        lookupJob = viewModelScope.launch {
            var state = loadingState
            val status = try {
                // Switching months and retrying use the choices already loaded for this search.
                if (state.availableMonths.isEmpty()) {
                    val months = repository.availableMonths()
                    ensureActive()
                    state = state.copy(availableMonths = months, selectedMonth = months.firstOrNull())
                    _uiState.value = state
                }
                val reportingMonth = state.selectedMonth
                if (reportingMonth == null) {
                    CrimeLookupStatus.NoReportingMonth
                } else {
                    CrimeLookupStatus.Loaded(repository.streetCrimes(location, reportingMonth))
                }
            } catch (_: IOException) {
                CrimeLookupStatus.Failed(isTemporary = true)
            } catch (error: HttpException) {
                CrimeLookupStatus.Failed(isTemporary = error.code() == 429 || error.code() in 500..599)
            } catch (_: SerializationException) {
                CrimeLookupStatus.Failed(isTemporary = false)
            }
            ensureActive()
            // The trend can finish while a different month is loading.
            _uiState.update { it.copy(status = status) }
        }
    }
}
