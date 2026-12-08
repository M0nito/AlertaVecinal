package com.itvo.alertavecinal.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Tabla "pending_reports": cola de reportes creados sin conexión.
 * Cuando vuelve la red, un trabajo en segundo plano los sube a la nube
 * y los elimina de esta tabla.
 */
@Entity(tableName = "pending_reports")
data class PendingReportEntity(
    /** Id generado en el teléfono; se reutiliza como id del documento en la nube. */
    @PrimaryKey val localId: String,
    val title: String,
    val description: String,
    val category: String,
    val latitude: Double,
    val longitude: Double,
    /** Ruta de la foto (ya comprimida) guardada en el almacenamiento interno de la app. */
    val localPhotoPath: String,
    val authorId: String,
    val authorName: String,
    val createdAt: Long,
    /** Número de intentos fallidos de subida. */
    val attempts: Int = 0,
    val lastError: String? = null
)