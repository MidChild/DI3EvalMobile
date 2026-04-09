package org.diiage.evald3avril.ui.navigation

/**
 * Représente les écrans navigables de l'application mobile.
 *
 * La navigation repose sur un état Compose (`remember`) plutôt que sur une
 * librairie externe, ce qui la rend lisible, testable et indépendante de toute
 * dépendance plateforme. Chaque valeur de cette sealed class décrit un écran
 * et ses paramètres éventuels.
 */
sealed class AppScreen {
    data object LocationList : AppScreen()
    data class LocationDetail(val locationId: Int) : AppScreen()
}
