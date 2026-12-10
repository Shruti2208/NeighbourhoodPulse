package com.example.neighbourhoodpulse.data.repository

import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupError
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupResult
import com.example.neighbourhoodpulse.domain.postcode.PostcodeRepository
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode
import kotlinx.coroutines.delay

class FakePostcodeRepository : PostcodeRepository {
    private var hasSimulatedFailure = false

    override suspend fun lookup(postcode: String): PostcodeLookupResult {
        delay(LOOKUP_DELAY_MS)

        if (!hasSimulatedFailure && postcode.equals(SIMULATED_FAILURE_POSTCODE, ignoreCase = true)) {
            hasSimulatedFailure = true
            return PostcodeLookupResult.Failure(PostcodeLookupError.TEMPORARY)
        }

        return PostcodeLookupResult.Success(
            ResolvedPostcode(postcode = postcode, latitude = 0.0, longitude = 0.0),
        )
    }

    private companion object {
        const val LOOKUP_DELAY_MS = 800L
        const val SIMULATED_FAILURE_POSTCODE = "EH1 1YZ"
    }
}
