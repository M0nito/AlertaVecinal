package com.itvo.alertavecinal.domain.model

/**
 * Datos capturados en el formulario "Nuevo reporte".
 * El id, autor, fechas y estado los asigna el sistema al guardarlo.
 */
data class NewIncidentReport(
    val title: String,
    val description: String,
    val category: IncidentCategory,
    val location: GeoLocation,
    /** Ruta del archivo de la foto en el dispositivo (String, no Uri, para no depender de Android). */
    val localPhotoPath: String
)