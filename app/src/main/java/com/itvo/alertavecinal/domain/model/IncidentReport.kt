package com.itvo.alertavecinal.domain.model

/**
 * Entidad central del dominio: una incidencia reportada por un ciudadano.
 * La UI solo conoce este modelo; nunca DTOs de Firebase ni entidades de Room.
 */
data class IncidentReport(
    val id: String,
    val title: String,
    val description: String,
    val category: IncidentCategory,
    val status: IncidentStatus,
    val location: GeoLocation,
    /** URL de la foto en la nube, o ruta local si aún no se sincroniza. */
    val photoUrl: String?,
    val authorId: String,
    val authorName: String,
    /** Número de ciudadanos que confirmaron la incidencia. */
    val confirmations: Int,
    /** Fecha de creación en milisegundos (epoch). */
    val createdAt: Long,
    /** Fecha de la última actualización en milisegundos (epoch). */
    val updatedAt: Long,
    val syncStatus: SyncStatus = SyncStatus.SYNCED
) {
    /** Regla de negocio: indica si el usuario es el autor del reporte. */
    fun isAuthoredBy(userId: String): Boolean = authorId == userId
}