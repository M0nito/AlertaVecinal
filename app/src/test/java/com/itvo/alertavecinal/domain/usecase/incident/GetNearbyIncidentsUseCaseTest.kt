package com.itvo.alertavecinal.domain.usecase.incident

import app.cash.turbine.test
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.NewIncidentReport
import com.itvo.alertavecinal.domain.model.ThemeMode
import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.model.UserPreferences
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import com.itvo.alertavecinal.domain.util.DomainResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetNearbyIncidentsUseCaseTest {

    // Punto central: centro de Oaxaca de Juárez
    private val center = GeoLocation(17.0600, -96.7250)

    // 1 grado de latitud ≈ 111 km, así que 0.009° ≈ 1 km hacia el norte
    private val bacheMedioKm = incident("bache-0.5km", 17.0645, IncidentCategory.BACHE)
    private val basura1Km = incident("basura-1km", 17.0690, IncidentCategory.BASURA)
    private val alumbrado2Km = incident("alumbrado-2km", 17.0780, IncidentCategory.ALUMBRADO)
    private val basura10Km = incident("basura-10km", 17.1500, IncidentCategory.BASURA)

    // El repositorio devuelve los 4 (incluido el de 10 km), en desorden a propósito
    private val incidentRepository = FakeIncidentRepository(
        listOf(basura10Km, alumbrado2Km, bacheMedioKm, basura1Km)
    )

    @Test
    fun `descarta reportes fuera del radio y ordena del mas cercano al mas lejano`() = runTest {
        val preferences = FakePreferencesRepository(UserPreferences(searchRadiusKm = 5))
        val getNearby = GetNearbyIncidentsUseCase(incidentRepository, preferences)

        val result = getNearby(center).first()

        assertEquals(
            listOf("bache-0.5km", "basura-1km", "alumbrado-2km"),
            result.map { it.id }
        )
    }

    @Test
    fun `solo muestra las categorias visibles`() = runTest {
        val preferences = FakePreferencesRepository(
            UserPreferences(
                searchRadiusKm = 5,
                visibleCategories = setOf(IncidentCategory.BASURA)
            )
        )
        val getNearby = GetNearbyIncidentsUseCase(incidentRepository, preferences)

        val result = getNearby(center).first()

        assertEquals(listOf("basura-1km"), result.map { it.id })
    }

    @Test
    fun `al ampliar el radio en ajustes la lista se recalcula automaticamente`() = runTest {
        val preferences = FakePreferencesRepository(UserPreferences(searchRadiusKm = 5))
        val getNearby = GetNearbyIncidentsUseCase(incidentRepository, preferences)

        getNearby(center).test {
            // Con 5 km: tres reportes
            assertEquals(3, awaitItem().size)
            assertEquals(5, incidentRepository.lastRequestedRadiusKm)

            // El usuario cambia el radio a 15 km en Ajustes
            preferences.updateSearchRadius(15)

            // Ahora aparece también el de 10 km, al final por ser el más lejano
            val updated = awaitItem()
            assertEquals(4, updated.size)
            assertEquals("basura-10km", updated.last().id)
            assertEquals(15, incidentRepository.lastRequestedRadiusKm)

            cancelAndIgnoreRemainingEvents()
        }
    }

    // --- Funciones auxiliares ---

    private fun incident(id: String, latitude: Double, category: IncidentCategory) = IncidentReport(
        id = id,
        title = "Reporte $id",
        description = "Descripción de prueba",
        category = category,
        status = IncidentStatus.PENDIENTE,
        location = GeoLocation(latitude, center.longitude),
        photoUrl = null,
        authorId = "autor",
        authorName = "Autor",
        confirmations = 0,
        createdAt = 0L,
        updatedAt = 0L
    )
}

// --- Fakes: implementaciones en memoria de los contratos del dominio ---

private class FakePreferencesRepository(initial: UserPreferences) : PreferencesRepository {
    private val state = MutableStateFlow(initial)

    override fun observePreferences(): Flow<UserPreferences> = state

    override suspend fun updateSearchRadius(radiusKm: Int) {
        state.update { it.copy(searchRadiusKm = radiusKm) }
    }

    override suspend fun updateVisibleCategories(categories: Set<IncidentCategory>) {
        state.update { it.copy(visibleCategories = categories) }
    }

    override suspend fun updateThemeMode(mode: ThemeMode) {
        state.update { it.copy(themeMode = mode) }
    }
}

private class FakeIncidentRepository(
    private val incidents: List<IncidentReport>
) : IncidentRepository {

    /** Guarda el último radio solicitado para poder verificarlo en las pruebas. */
    var lastRequestedRadiusKm: Int? = null

    override fun observeNearbyIncidents(center: GeoLocation, radiusKm: Int): Flow<List<IncidentReport>> {
        lastRequestedRadiusKm = radiusKm
        return flowOf(incidents)
    }

    // Las siguientes funciones no se usan en estas pruebas
    override fun observeIncident(incidentId: String): Flow<IncidentReport?> = flowOf(null)
    override suspend fun createIncident(report: NewIncidentReport, author: User): DomainResult<IncidentReport> =
        error("No se usa en esta prueba")
    override suspend fun confirmIncident(incidentId: String, userId: String): DomainResult<Unit> =
        error("No se usa en esta prueba")
    override fun observeHasUserConfirmed(incidentId: String, userId: String): Flow<Boolean> = flowOf(false)
    override suspend fun updateIncidentStatus(incidentId: String, newStatus: IncidentStatus): DomainResult<Unit> =
        error("No se usa en esta prueba")
    override suspend fun syncPendingIncidents(): DomainResult<Int> = error("No se usa en esta prueba")
}