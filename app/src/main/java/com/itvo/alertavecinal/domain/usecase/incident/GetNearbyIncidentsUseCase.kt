package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.UserPreferences
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Emite las incidencias cercanas a [center] según las preferencias del usuario:
 * - solo dentro del radio de búsqueda,
 * - solo de las categorías visibles,
 * - ordenadas de la más cercana a la más lejana.
 * Si el usuario cambia sus preferencias, la lista se recalcula automáticamente.
 */
class GetNearbyIncidentsUseCase(
    private val incidentRepository: IncidentRepository,
    private val preferencesRepository: PreferencesRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(center: GeoLocation): Flow<List<IncidentReport>> =
        preferencesRepository.observePreferences()
            .flatMapLatest { preferences ->
                incidentRepository
                    .observeNearbyIncidents(center, preferences.searchRadiusKm)
                    .map { incidents -> filterAndSort(incidents, center, preferences) }
            }

    private fun filterAndSort(
        incidents: List<IncidentReport>,
        center: GeoLocation,
        preferences: UserPreferences
    ): List<IncidentReport> =
        incidents
            .filter { it.category in preferences.visibleCategories }
            .filter { it.location.distanceKmTo(center) <= preferences.searchRadiusKm }
            .sortedBy { it.location.distanceKmTo(center) }
}