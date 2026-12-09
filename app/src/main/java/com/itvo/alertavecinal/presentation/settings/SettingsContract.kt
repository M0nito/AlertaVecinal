package com.itvo.alertavecinal.presentation.settings

import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.ThemeMode
import com.itvo.alertavecinal.domain.model.UserPreferences

data class SettingsUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val userEmail: String = "",
    val radiusKm: Int = UserPreferences.DEFAULT_RADIUS_KM,
    val visibleCategories: Set<IncidentCategory> = IncidentCategory.entries.toSet(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val errorMessage: String? = null
)

sealed interface SettingsUiEvent {
    /** Mientras se arrastra el control deslizante (aún no se guarda). */
    data class RadiusChanged(val radiusKm: Int) : SettingsUiEvent
    /** Al soltar el control deslizante: se guarda en DataStore. */
    data object RadiusChangeFinished : SettingsUiEvent
    data class CategoryToggled(val category: IncidentCategory) : SettingsUiEvent
    data class ThemeSelected(val mode: ThemeMode) : SettingsUiEvent
    data object Logout : SettingsUiEvent
    data object ErrorShown : SettingsUiEvent
}