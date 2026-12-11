package com.example.neighbourhoodpulse.ui.postcode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.neighbourhoodpulse.domain.postcode.SavedPlacesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavedPlacesUiState(
    val postcodes: Set<String> = emptySet(),
    val isBusy: Boolean = false,
    val hasError: Boolean = false,
)

@HiltViewModel
class SavedPlacesViewModel @Inject constructor(
    private val repository: SavedPlacesRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SavedPlacesUiState())
    val uiState = _uiState.asStateFlow()

    init {
        updateSavedPlaces { repository.savedPostcodes() }
    }

    fun setSaved(postcode: String, isSaved: Boolean) {
        if (uiState.value.isBusy) return
        updateSavedPlaces { repository.setSaved(postcode, isSaved) }
    }

    private fun updateSavedPlaces(load: suspend () -> Set<String>) {
        _uiState.update { it.copy(isBusy = true, hasError = false) }
        viewModelScope.launch {
            _uiState.value = try {
                SavedPlacesUiState(postcodes = load())
            } catch (_: IOException) {
                _uiState.value.copy(isBusy = false, hasError = true)
            }
        }
    }
}
