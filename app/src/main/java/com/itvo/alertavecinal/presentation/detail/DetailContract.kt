package com.itvo.alertavecinal.presentation.detail

import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.SyncStatus

data class DetailUiState(
    val isLoading: Boolean = true,
    val incident: IncidentReport? = null,
    val currentUserId: String? = null,
    val hasConfirmed: Boolean = false,
    val isVoting: Boolean = false,
    val isUpdatingStatus: Boolean = false,
    val message: String? = null
) {
    val isAuthor: Boolean
        get() = incident != null && currentUserId != null && incident.isAuthoredBy(currentUserId)

    val isSynced: Boolean
        get() = incident?.syncStatus == SyncStatus.SYNCED

    /** Se puede votar si no es el autor, no ha votado y el reporte ya está en la nube. */
    val canVote: Boolean
        get() = incident != null && !isAuthor && !hasConfirmed && isSynced

    /** Siguiente estado permitido por la regla de negocio (null si ya está resuelto). */
    val nextStatus: IncidentStatus?
        get() = incident?.status?.let { current ->
            IncidentStatus.entries.firstOrNull { current.canTransitionTo(it) }
        }
}

sealed interface DetailUiEvent {
    data object Vote : DetailUiEvent
    data object AdvanceStatus : DetailUiEvent
    data object MessageShown : DetailUiEvent
}
