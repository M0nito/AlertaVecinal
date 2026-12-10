package com.itvo.alertavecinal.presentation.map

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.SyncStatus
import com.itvo.alertavecinal.presentation.components.StatusBadge
import com.itvo.alertavecinal.presentation.util.LOCATION_PERMISSIONS
import com.itvo.alertavecinal.presentation.util.color
import com.itvo.alertavecinal.presentation.util.hasLocationPermission
import com.itvo.alertavecinal.presentation.util.label

@Composable
fun MapScreen(
    onOpenSettings: () -> Unit,
    onNewReport: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: MapViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.onEvent(MapUiEvent.LocationPermissionResult(results.values.any { it }))
    }

    LaunchedEffect(Unit) {
        if (context.hasLocationPermission()) {
            viewModel.onEvent(MapUiEvent.LocationPermissionResult(true))
        } else {
            permissionLauncher.launch(LOCATION_PERMISSIONS)
        }
    }

    MapContent(
        state = state,
        onEvent = viewModel::onEvent,
        onOpenSettings = onOpenSettings,
        onNewReport = onNewReport,
        onOpenDetail = onOpenDetail,
        onRequestPermission = { permissionLauncher.launch(LOCATION_PERMISSIONS) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapContent(
    state: MapUiState,
    onEvent: (MapUiEvent) -> Unit,
    onOpenSettings: () -> Unit,
    onNewReport: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onRequestPermission: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(MapUiEvent.ErrorShown)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AlertaVecinal", fontWeight = FontWeight.Bold)
                        Text(
                            text = buildString {
                                append("${state.incidents.size} reportes · ${state.radiusKm} km")
                                val unsynced = state.incidents.count { it.syncStatus != SyncStatus.SYNCED }
                                if (unsynced > 0) append(" · $unsynced sin sincronizar")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { onEvent(MapUiEvent.CenterOnUser) }) {
                        Icon(Icons.Filled.MyLocation, contentDescription = "Mi ubicación")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Ajustes")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewReport,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Reportar") }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OsmMapView(
                cameraTarget = state.cameraTarget,
                cameraRequest = state.cameraRequest,
                userLocation = state.userLocation,
                incidents = state.incidents,
                onMarkerClick = { onEvent(MapUiEvent.IncidentSelected(it)) },
                modifier = Modifier.fillMaxSize()
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                if (state.isLocating) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                CategoryFilterRow(
                    visibleCategories = state.visibleCategories,
                    onToggle = { onEvent(MapUiEvent.CategoryToggled(it)) }
                )
                if (!state.hasLocationPermission) {
                    PermissionBanner(onRequestPermission = onRequestPermission)
                }
            }

            state.selectedIncident?.let { incident ->
                IncidentPreviewCard(
                    incident = incident,
                    onOpenDetail = { onOpenDetail(incident.id) },
                    onDismiss = { onEvent(MapUiEvent.DismissSelection) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 88.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    visibleCategories: Set<IncidentCategory>,
    onToggle: (IncidentCategory) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(IncidentCategory.entries) { category ->
            FilterChip(
                selected = category in visibleCategories,
                onClick = { onToggle(category) },
                label = { Text(category.label) },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(category.color)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    }
}

@Composable
private fun PermissionBanner(onRequestPermission: () -> Unit) {
    Card(modifier = Modifier.padding(horizontal = 12.dp)) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Activa la ubicación para ver reportes cerca de ti.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRequestPermission) { Text("Permitir") }
        }
    }
}

@Composable
private fun IncidentPreviewCard(
    incident: IncidentReport,
    onOpenDetail: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(incident.category.color)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = incident.category.label,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(incident.status)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = incident.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${incident.confirmations} confirmaciones",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (incident.syncStatus != SyncStatus.SYNCED) {
                Text(
                    text = "Sin sincronizar: se subirá al tener internet",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) { Text("Cerrar") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onOpenDetail) { Text("Ver detalle") }
            }
        }
    }
}
