package com.itvo.alertavecinal.data.mapper

import com.google.firebase.firestore.DocumentSnapshot
import com.itvo.alertavecinal.data.local.entity.IncidentEntity
import com.itvo.alertavecinal.data.local.entity.PendingReportEntity
import com.itvo.alertavecinal.data.remote.dto.IncidentDto
import com.itvo.alertavecinal.data.remote.dto.IncidentFields
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.SyncStatus

/**
 * Documento de Firestore → DTO.
 * Lee cada campo a mano; si faltan datos esenciales o las coordenadas
 * son inválidas, devuelve null y el documento se ignora (no cierra la app).
 */
fun DocumentSnapshot.toIncidentDto(): IncidentDto? {
    val latitude = getDouble(IncidentFields.LATITUDE) ?: return null
    val longitude = getDouble(IncidentFields.LONGITUDE) ?: return null
    if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null

    val createdAt = getLong(IncidentFields.CREATED_AT) ?: 0L

    return IncidentDto(
        id = id,
        title = getString(IncidentFields.TITLE).orEmpty(),
        description = getString(IncidentFields.DESCRIPTION).orEmpty(),
        category = getString(IncidentFields.CATEGORY).orEmpty(),
        status = getString(IncidentFields.STATUS).orEmpty(),
        latitude = latitude,
        longitude = longitude,
        geohash = getString(IncidentFields.GEOHASH).orEmpty(),
        photoUrl = getString(IncidentFields.PHOTO_URL),
        authorId = getString(IncidentFields.AUTHOR_ID).orEmpty(),
        authorName = getString(IncidentFields.AUTHOR_NAME).orEmpty(),
        confirmations = getLong(IncidentFields.CONFIRMATIONS) ?: 0L,
        createdAt = createdAt,
        updatedAt = getLong(IncidentFields.UPDATED_AT) ?: createdAt
    )
}

/** DTO → mapa de campos para escribir en Firestore (el id va en la ruta, no como campo). */
fun IncidentDto.toFirestoreMap(): Map<String, Any?> = mapOf(
    IncidentFields.TITLE to title,
    IncidentFields.DESCRIPTION to description,
    IncidentFields.CATEGORY to category,
    IncidentFields.STATUS to status,
    IncidentFields.LATITUDE to latitude,
    IncidentFields.LONGITUDE to longitude,
    IncidentFields.GEOHASH to geohash,
    IncidentFields.PHOTO_URL to photoUrl,
    IncidentFields.AUTHOR_ID to authorId,
    IncidentFields.AUTHOR_NAME to authorName,
    IncidentFields.CONFIRMATIONS to confirmations,
    IncidentFields.CREATED_AT to createdAt,
    IncidentFields.UPDATED_AT to updatedAt
)

/** DTO → modelo del dominio. */
fun IncidentDto.toDomain(): IncidentReport = IncidentReport(
    id = id,
    title = title,
    description = description,
    category = enumOrDefault(category, IncidentCategory.OTRO),
    status = enumOrDefault(status, IncidentStatus.PENDIENTE),
    location = GeoLocation(latitude, longitude),
    photoUrl = photoUrl,
    authorId = authorId,
    authorName = authorName,
    confirmations = confirmations.toInt(),
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = SyncStatus.SYNCED
)

/** DTO → fila de caché de Room (pasando por el dominio para reutilizar el mapper). */
fun IncidentDto.toEntity(cachedAt: Long = System.currentTimeMillis()): IncidentEntity =
    toDomain().toEntity(cachedAt)

/** Reporte de la cola offline → DTO listo para subir a Firestore. */
fun PendingReportEntity.toIncidentDto(
    photoUrl: String,
    geohash: String,
    uploadedAt: Long
): IncidentDto = IncidentDto(
    id = localId,
    title = title,
    description = description,
    category = category,
    status = IncidentStatus.PENDIENTE.name,
    latitude = latitude,
    longitude = longitude,
    geohash = geohash,
    photoUrl = photoUrl,
    authorId = authorId,
    authorName = authorName,
    confirmations = 0L,
    createdAt = createdAt,
    updatedAt = uploadedAt
)