package com.example.neighbourhoodpulse.ui.crime

import com.example.neighbourhoodpulse.domain.crime.CrimeCategoryCount
import com.example.neighbourhoodpulse.domain.crime.StreetCrimeReport
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode

data class CrimeUiState(
    val location: ResolvedPostcode? = null,
    val status: CrimeLookupStatus = CrimeLookupStatus.Idle,
    val availableMonths: List<String> = emptyList(),
    val selectedMonth: String? = null,
    val selectedCategory: CrimeCategoryCount? = null,
)

sealed interface CrimeLookupStatus {
    data object Idle : CrimeLookupStatus
    data object Loading : CrimeLookupStatus
    data object UnsupportedLocation : CrimeLookupStatus
    data object NoReportingMonth : CrimeLookupStatus
    data class Loaded(val report: StreetCrimeReport) : CrimeLookupStatus
    data class Failed(val isTemporary: Boolean) : CrimeLookupStatus
}
