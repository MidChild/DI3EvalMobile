package org.diiage.evald3avril.ui.locationlist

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

class LocationListViewModel : ViewModel(), KoinComponent {

    private val repository: LocationRepository by inject()

    private val _uiState = MutableStateFlow<LocationListUiState>(LocationListUiState.Loading)
    val uiState: StateFlow<LocationListUiState> = _uiState.asStateFlow()

    init {
        loadLocations()
    }

    fun onAction(action: LocationListAction) {
        when (action) {
            is LocationListAction.LoadMore -> loadMore()
            is LocationListAction.SelectLocation -> Unit
        }
    }

    private fun loadLocations() {
        viewModelScope.launch {
            val flow = tryOrNull { repository.getLocations() }

            if (flow == null) {
                _uiState.value = LocationListUiState.Error("Impossible de charger les locations.")
                return@launch
            }

            flow.collect { locations ->
                _uiState.value = if (locations.isEmpty()) {
                    LocationListUiState.Loading
                } else {
                    LocationListUiState.Success(locations)
                }
            }
        }
    }

    private var isLoadingMore = false

    private fun loadMore() {
        if (isLoadingMore) return
        isLoadingMore = true
        viewModelScope.launch {
            tryOrNull { repository.loadMore() }
            isLoadingMore = false
        }
    }
}
