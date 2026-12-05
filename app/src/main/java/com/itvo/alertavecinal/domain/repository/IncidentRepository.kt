package com.itvo.alertavecinal.domain.repository

import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.NewIncidentReport
import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.util.DomainResult
import kotlinx.coroutines.flow.Flow

/**
 * Contrato para gestionar incidencias.
 * La implementación (capa data) combina la nube y la caché local.
 */
interface IncidentRepository {

    /**
     * Emite las incidencias dentro de [radiusKm] alrededor de [center].
     * Debe emitir primero lo guardado localmente (funciona sin conexión)
     * y después actualizarse en tiempo real con los cambios de la nube.
     */
    fun observeNearbyIncidents(center: GeoLocation, radiusKm: Int): Flow<List<IncidentReport>>

    /** Emite una incidencia y sus cambios en tiempo real; null si no existe. */
    fun observeIncident(incidentId: String): Flow<IncidentReport?>

    /**
     * Crea una incidencia a nombre de [author].
     * Si no hay conexión, la guarda en la cola local con estado PENDING
     * para sincronizarla después.
     */
    suspend fun createIncident(report: NewIncidentReport, author: User): DomainResult<IncidentReport>

    /** Registra la confirmación de [userId]. Solo se permite un voto por usuario. */
    suspend fun confirmIncident(incidentId: String, userId: String): DomainResult<Unit>

    /** Emite true si [userId] ya confirmó la incidencia. */
    fun observeHasUserConfirmed(incidentId: String, userId: String): Flow<Boolean>

    /** Cambia el estado del ciclo de vida de la incidencia. */
    suspend fun updateIncidentStatus(incidentId: String, newStatus: IncidentStatus): DomainResult<Unit>

    /** Sube a la nube los reportes pendientes de la cola local. Devuelve cuántos se sincronizaron. */
    suspend fun syncPendingIncidents(): DomainResult<Int>
}