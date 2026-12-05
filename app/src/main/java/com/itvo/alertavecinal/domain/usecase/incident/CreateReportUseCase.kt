package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.NewIncidentReport
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.ValidationReason

/**
 * Crea un reporte ciudadano.
 * 1) Limpia y valida los datos del formulario.
 * 2) Comprueba que haya un usuario con sesión iniciada.
 * 3) Delega el guardado al repositorio (nube o cola local si no hay conexión).
 */
class CreateReportUseCase(
    private val incidentRepository: IncidentRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(report: NewIncidentReport): DomainResult<IncidentReport> {
        val cleanReport = report.copy(
            title = report.title.trim(),
            description = report.description.trim()
        )

        validate(cleanReport)?.let { reason ->
            return DomainResult.Error(DomainError.Validation(reason))
        }

        val author = authRepository.getCurrentUser()
            ?: return DomainResult.Error(DomainError.Unauthenticated)

        return incidentRepository.createIncident(cleanReport, author)
    }

    /** Devuelve el primer motivo de error encontrado, o null si todo es válido. */
    private fun validate(report: NewIncidentReport): ValidationReason? = when {
        report.title.isEmpty() -> ValidationReason.TITLE_EMPTY
        report.title.length < MIN_TITLE_LENGTH -> ValidationReason.TITLE_TOO_SHORT
        report.title.length > MAX_TITLE_LENGTH -> ValidationReason.TITLE_TOO_LONG
        report.description.length < MIN_DESCRIPTION_LENGTH -> ValidationReason.DESCRIPTION_TOO_SHORT
        report.description.length > MAX_DESCRIPTION_LENGTH -> ValidationReason.DESCRIPTION_TOO_LONG
        report.localPhotoPath.isBlank() -> ValidationReason.PHOTO_REQUIRED
        else -> null
    }

    companion object {
        const val MIN_TITLE_LENGTH = 5
        const val MAX_TITLE_LENGTH = 80
        const val MIN_DESCRIPTION_LENGTH = 10
        const val MAX_DESCRIPTION_LENGTH = 500
    }
}