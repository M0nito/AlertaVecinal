package com.itvo.alertavecinal.domain.model

/** Preferencias personales del usuario (se persisten localmente). */
data class UserPreferences(
    /** Radio de búsqueda de incidencias cercanas, en kilómetros. */
    val searchRadiusKm: Int = DEFAULT_RADIUS_KM,
    /** Categorías que se muestran en el mapa. */
    val visibleCategories: Set<IncidentCategory> = IncidentCategory.entries.toSet(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    companion object {
        const val MIN_RADIUS_KM = 1
        const val MAX_RADIUS_KM = 20
        const val DEFAULT_RADIUS_KM = 5
    }
}