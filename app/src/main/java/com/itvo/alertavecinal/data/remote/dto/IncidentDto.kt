package com.itvo.alertavecinal.data.remote.dto

/**
 * Representación de un reporte tal como se guarda en Firestore
 * (colección "incidents"). Solo se usa dentro de la capa data.
 */
data class IncidentDto(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    /** Código geohash de la ubicación; permite buscar reportes por cercanía. */
    val geohash: String,
    /** URL pública de la foto en Supabase Storage. */
    val photoUrl: String?,
    val authorId: String,
    val authorName: String,
    val confirmations: Long,
    /** Milisegundos desde 1970 (epoch). */
    val createdAt: Long,
    val updatedAt: Long
)

/** Nombres de colecciones y campos en Firestore (un solo lugar para cambiarlos). */
object IncidentFields {
    const val COLLECTION = "incidents"
    const val CONFIRMATIONS_COLLECTION = "confirmations"

    const val TITLE = "title"
    const val DESCRIPTION = "description"
    const val CATEGORY = "category"
    const val STATUS = "status"
    const val LATITUDE = "latitude"
    const val LONGITUDE = "longitude"
    const val GEOHASH = "geohash"
    const val PHOTO_URL = "photoUrl"
    const val AUTHOR_ID = "authorId"
    const val AUTHOR_NAME = "authorName"
    const val CONFIRMATIONS = "confirmations"
    const val CREATED_AT = "createdAt"
    const val UPDATED_AT = "updatedAt"

    /** Campo del documento de confirmación (voto) dentro de la subcolección. */
    const val VOTER_ID = "userId"
}