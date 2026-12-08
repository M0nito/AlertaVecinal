package com.itvo.alertavecinal.domain.usecase.incident

import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.NewIncidentReport
import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.ValidationReason
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class CreateReportUseCaseTest {

    // --- Dobles de prueba (mocks) ---
    private val incidentRepository: IncidentRepository = mockk()
    private val authRepository: AuthRepository = mockk()

    // --- Sujeto bajo prueba ---
    private val createReport = CreateReportUseCase(incidentRepository, authRepository)

    // --- Datos de ejemplo ---
    private val user = User(id = "uid-123", email = "roman@itvo.mx", displayName = "Roman")

    private val validReport = NewIncidentReport(
        title = "Bache en Av. Universidad",
        description = "Bache profundo frente a la entrada principal del ITVO",
        category = IncidentCategory.BACHE,
        location = GeoLocation(17.0732, -96.7266),
        localPhotoPath = "/data/fotos/bache.jpg"
    )

    @Test
    fun `titulo vacio devuelve TITLE_EMPTY y no llama al repositorio`() = runTest {
        val result = createReport(validReport.copy(title = "   "))

        assertValidationError(ValidationReason.TITLE_EMPTY, result)
        coVerify(exactly = 0) { incidentRepository.createIncident(any(), any()) }
    }

    @Test
    fun `titulo menor a 5 caracteres devuelve TITLE_TOO_SHORT`() = runTest {
        val result = createReport(validReport.copy(title = "Bach"))

        assertValidationError(ValidationReason.TITLE_TOO_SHORT, result)
    }

    @Test
    fun `titulo mayor a 80 caracteres devuelve TITLE_TOO_LONG`() = runTest {
        val result = createReport(validReport.copy(title = "a".repeat(81)))

        assertValidationError(ValidationReason.TITLE_TOO_LONG, result)
    }

    @Test
    fun `descripcion menor a 10 caracteres devuelve DESCRIPTION_TOO_SHORT`() = runTest {
        val result = createReport(validReport.copy(description = "Muy corto"))

        assertValidationError(ValidationReason.DESCRIPTION_TOO_SHORT, result)
    }

    @Test
    fun `reporte sin fotografia devuelve PHOTO_REQUIRED`() = runTest {
        val result = createReport(validReport.copy(localPhotoPath = ""))

        assertValidationError(ValidationReason.PHOTO_REQUIRED, result)
        coVerify(exactly = 0) { incidentRepository.createIncident(any(), any()) }
    }

    @Test
    fun `sin sesion iniciada devuelve Unauthenticated`() = runTest {
        every { authRepository.getCurrentUser() } returns null

        val result = createReport(validReport)

        assertEquals(DomainResult.Error(DomainError.Unauthenticated), result)
        coVerify(exactly = 0) { incidentRepository.createIncident(any(), any()) }
    }

    @Test
    fun `reporte valido se guarda con textos limpios y el usuario como autor`() = runTest {
        val savedReport = sampleSavedReport()
        every { authRepository.getCurrentUser() } returns user
        coEvery { incidentRepository.createIncident(any(), any()) } returns DomainResult.Success(savedReport)

        // El usuario escribió espacios de más al inicio y al final
        val result = createReport(
            validReport.copy(
                title = "   Bache en Av. Universidad   ",
                description = "  Bache profundo frente a la entrada principal del ITVO  "
            )
        )

        assertEquals(DomainResult.Success(savedReport), result)
        // Se llamó exactamente una vez, con los textos ya sin espacios y con el autor correcto
        coVerify(exactly = 1) { incidentRepository.createIncident(validReport, user) }
    }

    // --- Funciones auxiliares ---

    private fun assertValidationError(expected: ValidationReason, result: DomainResult<*>) {
        assertEquals(DomainResult.Error(DomainError.Validation(expected)), result)
    }

    private fun sampleSavedReport() = IncidentReport(
        id = "reporte-1",
        title = validReport.title,
        description = validReport.description,
        category = validReport.category,
        status = IncidentStatus.PENDIENTE,
        location = validReport.location,
        photoUrl = validReport.localPhotoPath,
        authorId = user.id,
        authorName = user.displayName,
        confirmations = 0,
        createdAt = 0L,
        updatedAt = 0L
    )
}