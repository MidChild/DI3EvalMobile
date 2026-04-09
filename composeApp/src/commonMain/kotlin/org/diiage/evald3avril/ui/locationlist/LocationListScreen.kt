package org.diiage.evald3avril.ui.locationlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.diiage.evald3avril.domain.location.models.RMLocation

@Composable
fun LocationListScreen(
    onLocationSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LocationListViewModel = viewModel { LocationListViewModel() },
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is LocationListUiState.Loading -> LoadingState(modifier)
        is LocationListUiState.Error -> ErrorState(state.message, modifier)
        is LocationListUiState.Success -> LocationList(
            locations = state.locations,
            onLocationClick = { id ->
                viewModel.onAction(LocationListAction.SelectLocation(id))
                onLocationSelected(id)
            },
            onLoadMore = { viewModel.onAction(LocationListAction.LoadMore) },
            modifier = modifier,
        )
    }
}

@Composable
private fun LocationList(
    locations: List<RMLocation>,
    onLocationClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    // Flips to true once the last visible item is within 4 of the end.
    // derivedStateOf ensures recomposition only on the true↔false transition, not on every scroll.
    val nearEnd by remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                ?: return@derivedStateOf false
            lastVisible >= listState.layoutInfo.totalItemsCount - 4
        }
    }

    LaunchedEffect(nearEnd) {
        if (nearEnd) onLoadMore()
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        items(locations, key = { it.id }) { location ->
            LocationItem(location = location, onClick = { onLocationClick(location.id) })
            HorizontalDivider()
        }
    }
}

@Composable
private fun LocationItem(
    location: RMLocation,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = location.name,
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = location.type,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = location.dimension,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.outline,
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
        Card(modifier = Modifier.padding(16.dp)) {
            Text(
                text = message,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
