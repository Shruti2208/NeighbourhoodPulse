package com.example.neighbourhoodpulse.ui.postcode

import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupError
import com.example.neighbourhoodpulse.domain.postcode.ResolvedPostcode

data class PostcodeUiState(
    val postcodeInput: String = "", // What’s currently in the field.
    val submittedPostcode: String = "", // The last successful submission.
    val isLoading: Boolean = false,
    val lookupFailure: PostcodeLookupFailure? = null,
    val resolvedPostcode: ResolvedPostcode? = null,
    val showResults: Boolean = false,
)

data class PostcodeLookupFailure(val postcode: String, val error: PostcodeLookupError)
