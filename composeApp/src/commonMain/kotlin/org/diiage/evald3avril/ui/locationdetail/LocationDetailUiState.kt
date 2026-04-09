package org.diiage.evald3avril.ui.locationdetail

import org.diiage.evald3avril.domain.location.models.RMLocation

/**
 * État de l'écran de détail d'une location.
 * Suit le modèle UDF : le ViewModel émet un seul état à la fois.
 */
sealed class LocationDetailUiState {
    data object Loading : LocationDetailUiState()
    data class Success(val location: RMLocation) : LocationDetailUiState()
    data class Error(val message: String) : LocationDetailUiState()
}
