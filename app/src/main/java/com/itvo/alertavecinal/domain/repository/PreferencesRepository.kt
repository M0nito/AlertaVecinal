package com.itvo.alertavecinal.domain.repository

import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.ThemeMode
import com.itvo.alertavecinal.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

/** Contrato para las preferencias personales del usuario (persistidas localmente). */
interface PreferencesRepository {

    /** Emite las preferencias actuales y cada cambio posterior. */
    fun observePreferences(): Flow<UserPreferences>

    suspend fun updateSearchRadius(radiusKm: Int)

    suspend fun updateVisibleCategories(categories: Set<IncidentCategory>)

    suspend fun updateThemeMode(mode: ThemeMode)
}