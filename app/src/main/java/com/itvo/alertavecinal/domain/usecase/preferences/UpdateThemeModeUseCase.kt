package com.itvo.alertavecinal.domain.usecase.preferences

import com.itvo.alertavecinal.domain.model.ThemeMode
import com.itvo.alertavecinal.domain.repository.PreferencesRepository

/** Cambia el tema visual (sistema, claro u oscuro). */
class UpdateThemeModeUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(mode: ThemeMode) {
        preferencesRepository.updateThemeMode(mode)
    }
}