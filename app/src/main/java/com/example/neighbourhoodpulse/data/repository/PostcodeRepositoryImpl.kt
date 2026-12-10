package com.example.neighbourhoodpulse.data.repository

import com.example.neighbourhoodpulse.data.remote.PostcodesApi
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupError
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupResult
import com.example.neighbourhoodpulse.domain.postcode.PostcodeRepository
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import kotlinx.serialization.SerializationException

class PostcodeRepositoryImpl @Inject constructor(
    private val api: PostcodesApi,
) : PostcodeRepository {
    override suspend fun lookup(postcode: String): PostcodeLookupResult {
        // Use a compact URL path and keep the API's formatted postcode for display.
        val normalizedPostcode = postcode.filterNot { it.isWhitespace() }.uppercase(Locale.ROOT)
        if (normalizedPostcode.isEmpty()) {
            return PostcodeLookupResult.Failure(PostcodeLookupError.NOT_FOUND)
        }

        val response = try {
            api.lookup(normalizedPostcode)
        } catch (_: SerializationException) {
            return PostcodeLookupResult.Failure(PostcodeLookupError.INVALID_RESPONSE)
        } catch (_: IOException) {
            return PostcodeLookupResult.Failure(PostcodeLookupError.TEMPORARY)
        }

        if (!response.isSuccessful) {
            // The HTTP status is enough to choose the app error, so release the unused body.
            response.errorBody()?.close()
            val error = when (response.code()) {
                400, 404 -> PostcodeLookupError.NOT_FOUND
                429, in 500..599 -> PostcodeLookupError.TEMPORARY
                else -> PostcodeLookupError.INVALID_RESPONSE
            }
            return PostcodeLookupResult.Failure(error)
        }

        val result = response.body()?.result
        if (result == null || result.postcode.isBlank()) {
            return PostcodeLookupResult.Failure(PostcodeLookupError.INVALID_RESPONSE)
        }

        val latitude = result.latitude
        val longitude = result.longitude
        // A successful response still needs usable coordinates for the later crime lookup.
        if (latitude == null || longitude == null ||
            latitude !in -90.0..90.0 || longitude !in -180.0..180.0
        ) {
            return PostcodeLookupResult.Failure(PostcodeLookupError.COORDINATES_UNAVAILABLE)
        }

        return PostcodeLookupResult.Success(
            ResolvedPostcode(
                postcode = result.postcode,
                latitude = latitude,
                longitude = longitude,
                country = result.country,
                region = result.region,
                adminDistrict = result.adminDistrict,
            ),
        )
    }
}
