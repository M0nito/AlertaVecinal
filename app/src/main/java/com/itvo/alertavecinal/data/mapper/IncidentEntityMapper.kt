package com.itvo.alertavecinal.data.mapper

import com.itvo.alertavecinal.data.local.entity.IncidentEntity
import com.itvo.alertavecinal.data.local.entity.PendingReportEntity
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.NewIncidentReport
import com.itvo.alertavecinal.domain.model.SyncStatus
import com.itvo.alertavecinal.domain.model.User

/** Fila de Room → modelo del dominio (lo único que verá la UI). */
fun IncidentEntity.toDomain(): IncidentReport = IncidentReport(
    id = id,
    title = title,
    description = description,
    category = enumOrDefault(category, IncidentCategory.OTRO),
    status = enumOrDefault(status, IncidentStatus.PENDIENTE),
    location = GeoLocation(latitude, longitude),
    photoUrl = photoUrl,
    authorId = authorId,
    authorName = authorName,
    confirmations = confirmations,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncStatus = enumOrDefault(syncStatus, SyncStatus.SYNCED)
)

/** Modelo del dominio → fila de Room. */
fun IncidentReport.toEntity(cachedAt: Long = System.currentTimeMillis()): IncidentEntity =
    IncidentEntity(
        id = id,
        title = title,
        description = description,
        category = category.name,
        status = status.name,
        latitude = location.latitude,
        longitude = location.longitude,
        photoUrl = photoUrl,
        authorId = authorId,
        authorName = authorName,
        confirmations = confirmations,
        createdAt = createdAt,
        updatedAt = updatedAt,
        syncStatus = syncStatus.name,
        cachedAt = cachedAt
    )

/** Formulario del dominio → fila de la cola de sincronización. */
fun NewIncidentReport.toPendingEntity(
    localId: String,
    author: User,
    createdAt: Long
): PendingReportEntity = PendingReportEntity(
    localId = localId,
    title = title,
    description = description,
    category = category.name,
    latitude = location.latitude,
    longitude = location.longitude,
    localPhotoPath = localPhotoPath,
    authorId = author.id,
    authorName = author.displayName,
    createdAt = createdAt
)

/**
 * Reporte pendiente → fila de caché, para que aparezca en el mapa
 * aunque todavía no se haya subido a la nube.
 */
fun PendingReportEntity.toIncidentEntity(): IncidentEntity = IncidentEntity(
    id = localId,
    title = title,
    description = description,
    category = category,
    status = IncidentStatus.PENDIENTE.name,
    latitude = latitude,
    longitude = longitude,
    photoUrl = localPhotoPath,
    authorId = authorId,
    authorName = authorName,
    confirmations = 0,
    createdAt = createdAt,
    updatedAt = createdAt,
    syncStatus = SyncStatus.PENDING.name,
    cachedAt = System.currentTimeMillis()
)

/**
 * Convierte un texto en un valor de enum de forma segura.
 * Si el texto no coincide (dato viejo o corrupto), usa [default] en lugar de fallar.
 */
internal inline fun <reified T : Enum<T>> enumOrDefault(value: String, default: T): T =
    enumValues<T>().firstOrNull { it.name == value } ?: default