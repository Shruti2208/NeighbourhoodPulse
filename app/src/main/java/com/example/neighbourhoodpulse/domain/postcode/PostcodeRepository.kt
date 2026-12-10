package com.example.neighbourhoodpulse.domain.postcode

interface PostcodeRepository {
    suspend fun lookup(postcode: String): PostcodeLookupResult
}

sealed interface PostcodeLookupResult {
    data class Success(val location: ResolvedPostcode) : PostcodeLookupResult
    data class Failure(val error: PostcodeLookupError) : PostcodeLookupResult
}

enum class PostcodeLookupError {
    NOT_FOUND,
    COORDINATES_UNAVAILABLE,
    TEMPORARY,
    INVALID_RESPONSE,
}
