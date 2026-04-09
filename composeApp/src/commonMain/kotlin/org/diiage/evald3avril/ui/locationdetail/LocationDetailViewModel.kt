package org.diiage.evald3avril.ui.locationdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.diiage.evald3avril.common.tryOrNull
import org.diiage.evald3avril.domain.location.LocationRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class LocationDetailViewModel(private val locationId: Int) : ViewModel(), KoinComponent {

    private val repository: LocationRepository by inject()

    private val _uiState = MutableStateFlow<LocationDetailUiState>(LocationDetailUiState.Loading)
    val uiState: StateFlow<LocationDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            val location = tryOrNull { repository.getLocation(locationId) }
            _uiState.value = when {
                location != null -> LocationDetailUiState.Success(location)
                else -> LocationDetailUiState.Error("Location introuvable.")
            }
        }
    }
}
