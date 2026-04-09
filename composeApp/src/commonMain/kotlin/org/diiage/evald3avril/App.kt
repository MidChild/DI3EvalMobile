package org.diiage.evald3avril

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.diiage.evald3avril.audio.AudioManager
import org.diiage.evald3avril.ui.locationdetail.LocationDetailScreen
import org.diiage.evald3avril.ui.locationlist.LocationListScreen
import org.diiage.evald3avril.ui.navigation.AppScreen
import org.koin.compose.koinInject

@Composable
fun App() {
    MaterialTheme {
        if (isDesktop) {
            DesktopLayout()
        } else {
            MobileLayout()
        }
    }
}

/**
 * Disposition mobile : navigation séquentielle entre la liste et le détail.
 * La navigation repose sur un état [AppScreen] stocké localement — pas de librairie externe.
 */
@Composable
private fun MobileLayout() {
    val audioManager = koinInject<AudioManager>()
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.LocationList) }

    when (val screen = currentScreen) {
        is AppScreen.LocationList -> LocationListScreen(
            onLocationSelected = { id -> currentScreen = AppScreen.LocationDetail(id) },
            modifier = Modifier.safeContentPadding(),
        )

        is AppScreen.LocationDetail -> LocationDetailScreen(
            locationId = screen.locationId,
            audioManager = audioManager,
            onBack = { currentScreen = AppScreen.LocationList },
            modifier = Modifier.safeContentPadding(),
        )
    }
}

/**
 * Disposition Desktop : master-detail sur un seul écran.
 * La liste occupe 40% de la largeur (panneau gauche) et le détail 60% (panneau droit).
 * Quand aucune location n'est sélectionnée, le panneau droit affiche un message d'invite.
 */
@Composable
private fun DesktopLayout() {
    val audioManager = koinInject<AudioManager>()
    var selectedId by remember { mutableStateOf<Int?>(null) }

    Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(0.4f).fillMaxHeight()) {
            LocationListScreen(
                onLocationSelected = { id -> selectedId = id },
            )
        }

        Box(modifier = Modifier.fillMaxHeight().width(1.dp).background(Color.LightGray))

        Box(modifier = Modifier.weight(0.6f).fillMaxHeight()) {
            val id = selectedId
            if (id != null) {
                LocationDetailScreen(
                    locationId = id,
                    audioManager = audioManager,
                    onBack = null,
                )
            } else {
                EmptyDetailPlaceholder()
            }
        }
    }
}

@Composable
private fun EmptyDetailPlaceholder() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Sélectionnez une location",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
