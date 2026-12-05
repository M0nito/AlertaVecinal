package com.itvo.alertavecinal.domain.usecase.preferences

import com.itvo.alertavecinal.domain.model.UserPreferences
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.ValidationReason

/** Cambia el radio de búsqueda validando que esté dentro del rango permitido. */
class UpdateSearchRadiusUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(radiusKm: Int): DomainResult<Unit> {
        val allowedRange = UserPreferences.MIN_RADIUS_KM..UserPreferences.MAX_RADIUS_KM

        if (radiusKm !in allowedRange) {
            return DomainResult.Error(DomainError.Validation(ValidationReason.RADIUS_OUT_OF_RANGE))
        }

        preferencesRepository.updateSearchRadius(radiusKm)
        return DomainResult.Success(Unit)
    }
}