package com.itvo.alertavecinal.domain.usecase.preferences

import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.ValidationReason

/** Cambia las categorías visibles en el mapa; exige al menos una. */
class UpdateVisibleCategoriesUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(categories: Set<IncidentCategory>): DomainResult<Unit> {
        if (categories.isEmpty()) {
            return DomainResult.Error(DomainError.Validation(ValidationReason.NO_CATEGORIES_SELECTED))
        }

        preferencesRepository.updateVisibleCategories(categories)
        return DomainResult.Success(Unit)
    }
}