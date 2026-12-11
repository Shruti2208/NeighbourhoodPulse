package com.example.neighbourhoodpulse.data.remote

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PoliceApi {
    // The API also returns stop-and-search metadata, so we read only the reporting date.
    @GET("crimes-street-dates")
    suspend fun getAvailableCrimeMonths(): List<CrimeMonthDto>

    @GET("crimes-street/all-crime")
    suspend fun getStreetCrimes(
        @Query("lat") latitude: Double,
        @Query("lng") longitude: Double,
        @Query("date") month: String,
    ): Response<List<StreetCrimeDto>>
}

@Serializable
data class CrimeMonthDto(val date: String? = null)

@Serializable
data class StreetCrimeDto(val category: String? = null)
