package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.util.DomainResult

/** Sube a la nube los reportes creados sin conexión. Devuelve cuántos se sincronizaron. */
class SyncPendingReportsUseCase(
    private val incidentRepository: IncidentRepository
) {
    suspend operator fun invoke(): DomainResult<Int> =
        incidentRepository.syncPendingIncidents()
}