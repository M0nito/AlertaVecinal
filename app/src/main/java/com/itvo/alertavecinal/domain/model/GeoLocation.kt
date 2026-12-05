package com.itvo.alertavecinal.domain.model

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Coordenada geográfica propia del dominio.
 * Sustituye a android.location.Location y a GeoPoint de Firebase,
 * para que la capa domain no dependa de ningún SDK.
 */
data class GeoLocation(
    val latitude: Double,
    val longitude: Double
) {
    init {
        require(latitude in -90.0..90.0) { "Latitud fuera de rango: $latitude" }
        require(longitude in -180.0..180.0) { "Longitud fuera de rango: $longitude" }
    }

    /** Distancia en kilómetros hasta [other], usando la fórmula de Haversine. */
    fun distanceKmTo(other: GeoLocation): Double {
        val lat1 = latitude.toRadians()
        val lat2 = other.latitude.toRadians()
        val dLat = (other.latitude - latitude).toRadians()
        val dLon = (other.longitude - longitude).toRadians()

        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    private fun Double.toRadians(): Double = this * PI / 180.0

    companion object {
        const val EARTH_RADIUS_KM = 6371.0
    }
}