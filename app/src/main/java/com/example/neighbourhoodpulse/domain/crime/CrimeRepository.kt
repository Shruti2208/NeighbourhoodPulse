package com.example.neighbourhoodpulse.domain.crime

import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode

interface CrimeRepository {
    /** Returns the published reporting months as YYYY-MM, newest first. */
    suspend fun availableMonths(): List<String>

    /** Returns the latest published month as YYYY-MM, or null when no usable month is listed. */
    suspend fun latestAvailableMonth(): String? = availableMonths().firstOrNull()

    /** Returns the latest report for this location, or null when no reporting month is available. */
    suspend fun latestStreetCrimes(location: ResolvedPostcode): StreetCrimeReport? {
        val month = latestAvailableMonth() ?: return null
        return streetCrimes(location, month)
    }

    suspend fun streetCrimes(location: ResolvedPostcode, month: String): StreetCrimeReport
}
