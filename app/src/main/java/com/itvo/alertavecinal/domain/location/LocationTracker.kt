package com.itvo.alertavecinal.domain.location

import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.util.DomainResult

/**
 * Contrato para obtener la ubicación del dispositivo.
 * La implementación real (GPS / Fused Location) vive en la capa data.
 */
interface LocationTracker {

    /**
     * Devuelve la ubicación actual.
     * Errores posibles: DomainError.PermissionDenied (sin permiso de ubicación)
     * o DomainError.LocationUnavailable (GPS apagado o sin señal).
     */
    suspend fun getCurrentLocation(): DomainResult<GeoLocation>
}