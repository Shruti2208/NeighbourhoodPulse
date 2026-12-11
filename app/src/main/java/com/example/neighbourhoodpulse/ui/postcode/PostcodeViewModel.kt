package com.example.neighbourhoodpulse.ui.postcode

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupError
import com.example.neighbourhoodpulse.domain.postcode.PostcodeLookupResult
import com.example.neighbourhoodpulse.domain.postcode.PostcodeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostcodeViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val repository: PostcodeRepository,
) : ViewModel() {
    // MutableStateFlow holds the current PostcodeUiState and publishes updates.
    private val _uiState = MutableStateFlow(
        PostcodeUiState(
            postcodeInput = savedState.get<String>(POSTCODE_INPUT).orEmpty(),
            submittedPostcode = savedState.get<String>(SUBMITTED_POSTCODE).orEmpty(),
        ),
    )
    val uiState = _uiState.asStateFlow()

    fun onPostcodeChanged(input: String) {
        savedState[POSTCODE_INPUT] = input
        _uiState.update {
            it.copy(
                postcodeInput = input,
                lookupFailure = it.lookupFailure?.takeUnless { failure ->
                    failure.error == PostcodeLookupError.NOT_FOUND
                },
            )
        }
    }

    fun submitPostcode(): Boolean {
        val postcode = uiState.value.postcodeInput.trim()
        if (postcode.isEmpty()) return false
        return startLookup(postcode)
    }

    fun retryLookup(): Boolean {
        // The field may have changed since the request failed. Retry the original postcode.
        val failure = uiState.value.lookupFailure ?: return false
        if (failure.error != PostcodeLookupError.TEMPORARY) return false
        return startLookup(failure.postcode)
    }

    fun backToSearch() {
        _uiState.update { it.copy(showResults = false) }
    }

    private fun startLookup(postcode: String): Boolean {
        if (uiState.value.isLoading) return false

        _uiState.update { it.copy(isLoading = true, lookupFailure = null) }
        // The request can finish across rotation and is cancelled when the ViewModel is cleared.
        viewModelScope.launch {
            when (val result = repository.lookup(postcode)) {
                is PostcodeLookupResult.Success -> {
                    val location = result.location
                    // Saved state keeps the formatted postcode. The full location lives in the ViewModel.
                    savedState[SUBMITTED_POSTCODE] = location.postcode
                    _uiState.update {
                        it.copy(
                            submittedPostcode = location.postcode,
                            resolvedPostcode = location,
                            isLoading = false,
                            showResults = true,
                        )
                    }
                }
                is PostcodeLookupResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            lookupFailure = PostcodeLookupFailure(postcode, result.error),
                        )
                    }
                }
            }
        }
        return true
    }

    private companion object {
        const val POSTCODE_INPUT = "postcodeInput"
        const val SUBMITTED_POSTCODE = "submittedPostcode"
    }
}
