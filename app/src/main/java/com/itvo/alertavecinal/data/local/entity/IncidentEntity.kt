package com.itvo.alertavecinal.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabla "incidents": caché local de reportes.
 * El mapa siempre lee de aquí, por eso funciona sin conexión.
 * Los enums se guardan como texto (su nombre) para facilitar la depuración.
 */
@Entity(
    tableName = "incidents",
    indices = [Index(value = ["latitude", "longitude"])]
)
data class IncidentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    /** URL de la foto en la nube, o ruta local si aún no se sincroniza. */
    val photoUrl: String?,
    val authorId: String,
    val authorName: String,
    val confirmations: Int,
    val createdAt: Long,
    val updatedAt: Long,
    /** SYNCED, PENDING o FAILED. */
    val syncStatus: String,
    /** Momento en que se guardó en la caché. */
    val cachedAt: Long
)