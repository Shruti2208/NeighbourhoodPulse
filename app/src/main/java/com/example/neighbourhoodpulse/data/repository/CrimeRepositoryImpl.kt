package com.example.neighbourhoodpulse.data.repository

import com.example.neighbourhoodpulse.data.remote.PoliceApi
import com.example.neighbourhoodpulse.domain.crime.CrimeRepository
import com.example.neighbourhoodpulse.domain.crime.StreetCrime
import com.example.neighbourhoodpulse.domain.crime.StreetCrimeReport
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import javax.inject.Inject
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

class CrimeRepositoryImpl @Inject constructor(
    private val api: PoliceApi,
) : CrimeRepository {
    override suspend fun availableMonths(): List<String> =
        api.getAvailableCrimeMonths()
            .asSequence()
            .mapNotNull { it.date }
            .filter { REPORTING_MONTH_FORMAT.matches(it) }
            .distinct()
            .sortedDescending()
            .toList()

    override suspend fun streetCrimes(location: ResolvedPostcode, month: String): StreetCrimeReport {
        val response = api.getStreetCrimes(
            latitude = location.latitude,
            longitude = location.longitude,
            month = month,
        )
        if (!response.isSuccessful) {
            response.errorBody()?.close()
            throw HttpException(response)
        }

        val records = response.body() ?: throw SerializationException("Missing street crime response body")
        return StreetCrimeReport(
            postcode = location.postcode,
            month = month,
            // Keep records with missing categories so they are still counted.
            incidents = records.map { StreetCrime(category = it.category) },
        )
    }

    private companion object {
        // Fixed-width YYYY-MM strings sort in chronological order.
        val REPORTING_MONTH_FORMAT = Regex("[0-9]{4}-(0[1-9]|1[0-2])")
    }
}
