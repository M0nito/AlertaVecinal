package com.itvo.alertavecinal.domain.usecase.preferences

import com.itvo.alertavecinal.domain.model.UserPreferences
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow

/** Emite las preferencias del usuario y sus cambios. */
class GetUserPreferencesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> = preferencesRepository.observePreferences()
}