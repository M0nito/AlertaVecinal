package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Emite true si el usuario actual ya confirmó la incidencia. */
class ObserveUserConfirmationUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(incidentId: String): Flow<Boolean> {
        val user = authRepository.getCurrentUser() ?: return flowOf(false)
        return incidentRepository.observeHasUserConfirmed(incidentId, user.id)
    }
}