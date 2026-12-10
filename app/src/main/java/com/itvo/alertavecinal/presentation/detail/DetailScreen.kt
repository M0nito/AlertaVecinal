package com.itvo.alertavecinal.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.presentation.components.StatusBadge
import com.itvo.alertavecinal.presentation.util.color
import com.itvo.alertavecinal.presentation.util.label
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    DetailContent(state = state, onEvent = viewModel::onEvent, onBack = onBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailContent(
    state: DetailUiState,
    onEvent: (DetailUiEvent) -> Unit,
    onBack: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            onEvent(DetailUiEvent.MessageShown)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del reporte") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val incident = state.incident
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            incident == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) { Text("Este reporte ya no existe.") }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                incident.photoUrl?.let { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = "Foto de evidencia",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                HeaderSection(incident)
                StatusTimeline(incident.status)
                InfoSection(incident)
                HorizontalDivider()
                ActionsSection(state = state, onEvent = onEvent)
            }
        }
    }
}

@Composable
private fun HeaderSection(incident: IncidentReport) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
        Text(
            text = incident.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(text = incident.description, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Ciclo de vida visual: Pendiente → En revisión → Resuelto. */
@Composable
private fun StatusTimeline(current: IncidentStatus) {
    Row(modifier = Modifier.fillMaxWidth()) {
        IncidentStatus.entries.forEach { status ->
            val reached = status.ordinal <= current.ordinal
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            if (reached) status.color
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = status.label,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    color = if (reached) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InfoSection(incident: IncidentReport) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InfoRow(Icons.Filled.Person, "Reportado por ${incident.authorName.ifBlank { "Anónimo" }}")
            InfoRow(Icons.Filled.Schedule, formatDate(incident.createdAt))
            InfoRow(
                Icons.Filled.LocationOn,
                String.format(Locale.US, "%.5f, %.5f", incident.location.latitude, incident.location.longitude)
            )
            InfoRow(Icons.Filled.ThumbUp, "${incident.confirmations} confirmaciones ciudadanas")
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ActionsSection(state: DetailUiState, onEvent: (DetailUiEvent) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!state.isSynced) {
            InfoRow(Icons.Filled.CloudOff, "Sin sincronizar: podrás votar o cambiar su estado cuando se suba.")
        }

        if (state.isAuthor) {
            // --- Autor: avanza el ciclo de vida ---
            Text(
                text = "Eres el autor de este reporte",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            val next = state.nextStatus
            if (next != null) {
                Button(
                    onClick = { onEvent(DetailUiEvent.AdvanceStatus) },
                    enabled = state.isSynced && !state.isUpdatingStatus,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isUpdatingStatus) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Cambiar estado a \"${next.label}\"")
                    }
                }
            } else {
                InfoRow(Icons.Filled.CheckCircle, "Esta incidencia ya está resuelta.")
            }
        } else {
            // --- Otros ciudadanos: confirman la incidencia ---
            if (state.hasConfirmed) {
                InfoRow(Icons.Filled.CheckCircle, "Ya confirmaste esta incidencia.")
            } else {
                Button(
                    onClick = { onEvent(DetailUiEvent.Vote) },
                    enabled = state.canVote && !state.isVoting,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (state.isVoting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.ThumbUp, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Confirmar incidencia")
                    }
                }
            }
        }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("d 'de' MMMM 'de' yyyy, HH:mm", Locale.forLanguageTag("es-MX"))
        .format(Date(millis))