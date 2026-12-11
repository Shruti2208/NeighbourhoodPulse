package com.example.neighbourhoodpulse.domain.postcode

interface SavedPlacesRepository {
    suspend fun savedPostcodes(): Set<String>
    suspend fun setSaved(postcode: String, isSaved: Boolean): Set<String>
}
