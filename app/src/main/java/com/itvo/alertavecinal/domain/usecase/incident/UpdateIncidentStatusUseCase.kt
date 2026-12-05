package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import kotlinx.coroutines.flow.first

/**
 * Avanza el estado de una incidencia.
 * Reglas:
 * - Solo el autor puede cambiar el estado.
 * - El estado solo avanza un paso (Pendiente → En revisión → Resuelto).
 */
class UpdateIncidentStatusUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(incidentId: String, newStatus: IncidentStatus): DomainResult<Unit> {
        val user = authRepository.getCurrentUser()
            ?: return DomainResult.Error(DomainError.Unauthenticated)

        val incident = incidentRepository.observeIncident(incidentId).first()
            ?: return DomainResult.Error(DomainError.NotFound)

        if (!incident.isAuthoredBy(user.id)) {
            return DomainResult.Error(DomainError.PermissionDenied)
        }

        if (!incident.status.canTransitionTo(newStatus)) {
            return DomainResult.Error(DomainError.InvalidStatusTransition)
        }

        return incidentRepository.updateIncidentStatus(incidentId, newStatus)
    }
}