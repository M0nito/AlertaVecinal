package com.itvo.alertavecinal.data.util

import com.itvo.alertavecinal.domain.model.GeoLocation
import kotlin.math.PI
import kotlin.math.cos

/**
 * Rectángulo de coordenadas que contiene un círculo de radio dado.
 * Se usa para consultar Room con BETWEEN (SQLite no calcula distancias).
 */
data class GeoBounds(
    val minLatitude: Double,
    val maxLatitude: Double,
    val minLongitude: Double,
    val maxLongitude: Double
) {
    companion object {
        /** Kilómetros que mide un grado de latitud (aproximadamente constante). */
        private const val KM_PER_DEGREE_LATITUDE = 111.32

        fun around(center: GeoLocation, radiusKm: Int): GeoBounds {
            val latitudeDelta = radiusKm / KM_PER_DEGREE_LATITUDE

            // Un grado de longitud mide menos km conforme nos alejamos del ecuador
            val cosLatitude = cos(center.latitude * PI / 180.0).coerceAtLeast(0.01)
            val longitudeDelta = radiusKm / (KM_PER_DEGREE_LATITUDE * cosLatitude)

            return GeoBounds(
                minLatitude = center.latitude - latitudeDelta,
                maxLatitude = center.latitude + latitudeDelta,
                minLongitude = center.longitude - longitudeDelta,
                maxLongitude = center.longitude + longitudeDelta
            )
        }
    }
}