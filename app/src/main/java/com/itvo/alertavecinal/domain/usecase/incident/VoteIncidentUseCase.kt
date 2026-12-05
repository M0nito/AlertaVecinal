package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import kotlinx.coroutines.flow.first

/**
 * Registra la confirmación ciudadana de una incidencia.
 * Reglas:
 * - Se requiere sesión iniciada.
 * - El autor no puede confirmar su propio reporte.
 * - Un solo voto por usuario (lo garantiza el repositorio; si se repite devuelve AlreadyVoted).
 */
class VoteIncidentUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(incidentId: String): DomainResult<Unit> {
        val user = authRepository.getCurrentUser()
            ?: return DomainResult.Error(DomainError.Unauthenticated)

        val incident = incidentRepository.observeIncident(incidentId).first()
            ?: return DomainResult.Error(DomainError.NotFound)

        if (incident.isAuthoredBy(user.id)) {
            return DomainResult.Error(DomainError.PermissionDenied)
        }

        return incidentRepository.confirmIncident(incidentId, user.id)
    }
}