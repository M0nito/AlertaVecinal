package com.itvo.alertavecinal.data.repository

import com.itvo.alertavecinal.data.local.datastore.UserPreferencesDataSource
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.ThemeMode
import com.itvo.alertavecinal.domain.model.UserPreferences
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Implementación del contrato PreferencesRepository del dominio,
 * respaldada por Jetpack DataStore.
 */
class PreferencesRepositoryImpl @Inject constructor(
    private val dataSource: UserPreferencesDataSource
) : PreferencesRepository {

    override fun observePreferences(): Flow<UserPreferences> = dataSource.preferences

    override suspend fun updateSearchRadius(radiusKm: Int) {
        dataSource.setSearchRadius(radiusKm)
    }

    override suspend fun updateVisibleCategories(categories: Set<IncidentCategory>) {
        dataSource.setVisibleCategories(categories)
    }

    override suspend fun updateThemeMode(mode: ThemeMode) {
        dataSource.setThemeMode(mode)
    }
}