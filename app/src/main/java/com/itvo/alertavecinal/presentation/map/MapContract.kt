package com.itvo.alertavecinal.presentation.map

import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.UserPreferences

/** Centro por defecto si no hay permiso de ubicación: Oaxaca de Juárez. */
val DEFAULT_MAP_CENTER = GeoLocation(17.0654, -96.7236)

data class MapUiState(
    /** Punto al que se mueve la cámara. */
    val cameraTarget: GeoLocation = DEFAULT_MAP_CENTER,
    /** Aumenta cada vez que se pide mover la cámara (aunque sea al mismo punto). */
    val cameraRequest: Int = 0,
    val userLocation: GeoLocation? = null,
    val incidents: List<IncidentReport> = emptyList(),
    val visibleCategories: Set<IncidentCategory> = IncidentCategory.entries.toSet(),
    val radiusKm: Int = UserPreferences.DEFAULT_RADIUS_KM,
    val selectedIncidentId: String? = null,
    val hasLocationPermission: Boolean = true,
    val isLocating: Boolean = false,
    val errorMessage: String? = null
) {
    val selectedIncident: IncidentReport?
        get() = incidents.firstOrNull { it.id == selectedIncidentId }
}

sealed interface MapUiEvent {
    data class LocationPermissionResult(val granted: Boolean) : MapUiEvent
    data object CenterOnUser : MapUiEvent
    data class CategoryToggled(val category: IncidentCategory) : MapUiEvent
    data class IncidentSelected(val incidentId: String) : MapUiEvent
    data object DismissSelection : MapUiEvent
    data object ErrorShown : MapUiEvent
}