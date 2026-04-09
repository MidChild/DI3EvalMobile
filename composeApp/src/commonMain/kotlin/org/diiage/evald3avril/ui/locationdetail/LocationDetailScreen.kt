package org.diiage.evald3avril.ui.locationdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.diiage.evald3avril.audio.AudioManager
import org.diiage.evald3avril.domain.location.models.RMLocation

@Composable
fun LocationDetailScreen(
    locationId: Int,
    audioManager: AudioManager,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    viewModel: LocationDetailViewModel = viewModel(key = locationId.toString()) {
        LocationDetailViewModel(
            locationId
        )
    },
) {
    // Lecture du son à chaque ouverture d'un nouveau détail — usage réel de l'AudioManager.
    LaunchedEffect(locationId) {
        audioManager.playDetailSound()
    }

    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is LocationDetailUiState.Loading -> LoadingState(modifier)
        is LocationDetailUiState.Error -> ErrorState(state.message, modifier)
        is LocationDetailUiState.Success -> LocationDetail(
            location = state.location,
            onBack = onBack,
            modifier = modifier,
        )
    }
}

@Composable
private fun LocationDetail(
    location: RMLocation,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                TextButton(onClick = onBack) {
                    Text("← Retour")
                }
            }
            Text(
                text = location.name,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(start = if (onBack != null) 0.dp else 4.dp),
            )
        }

        DetailCard {
            DetailRow(label = "Type", value = location.type)
            DetailRow(label = "Dimension", value = location.dimension)
            DetailRow(
                label = "Résidents",
                value = "${location.residents} résident${if (location.residents > 1) "s" else ""} connu${if (location.residents > 1) "s" else ""}"
            )
        }

        DetailCard {
            DetailRow(label = "Créé le", value = location.created.substringBefore("T"))
            DetailRow(label = "URL", value = location.url)
        }
    }
}

@Composable
private fun DetailCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorState(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
