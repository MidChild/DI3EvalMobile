package org.diiage.evald3avril.ui.locationlist

import org.diiage.evald3avril.domain.location.models.RMLocation

/**
 * État de l'écran de liste des locations.
 * Suit le modèle UDF : le ViewModel émet un seul état à la fois.
 */
sealed class LocationListUiState {
    data object Loading : LocationListUiState()
    data class Success(val locations: List<RMLocation>) : LocationListUiState()
    data class Error(val message: String) : LocationListUiState()
}

/**
 * Actions que l'utilisateur peut déclencher depuis l'écran de liste.
 * Transmises au ViewModel via [LocationListViewModel.onAction].
 */
sealed class LocationListAction {
    data object LoadMore : LocationListAction()
    data class SelectLocation(val id: Int) : LocationListAction()
}
