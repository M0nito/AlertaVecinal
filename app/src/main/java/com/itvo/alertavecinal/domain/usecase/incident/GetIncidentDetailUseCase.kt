package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import kotlinx.coroutines.flow.Flow

/** Emite el detalle de una incidencia en tiempo real (null si no existe). */
class GetIncidentDetailUseCase(
    private val incidentRepository: IncidentRepository
) {
    operator fun invoke(incidentId: String): Flow<IncidentReport?> =
        incidentRepository.observeIncident(incidentId)
}