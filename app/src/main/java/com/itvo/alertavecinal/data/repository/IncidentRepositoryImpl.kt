package com.itvo.alertavecinal.data.repository

import com.itvo.alertavecinal.data.local.dao.IncidentDao
import com.itvo.alertavecinal.data.local.dao.PendingReportDao
import com.itvo.alertavecinal.data.local.entity.PendingReportEntity
import com.itvo.alertavecinal.data.mapper.toDomain
import com.itvo.alertavecinal.data.mapper.toEntity
import com.itvo.alertavecinal.data.mapper.toIncidentDto
import com.itvo.alertavecinal.data.mapper.toIncidentEntity
import com.itvo.alertavecinal.data.mapper.toPendingEntity
import com.itvo.alertavecinal.data.remote.firebase.FirestoreIncidentDataSource
import com.itvo.alertavecinal.data.remote.supabase.SupabaseImageDataSource
import com.itvo.alertavecinal.data.sync.SyncScheduler
import com.itvo.alertavecinal.data.util.GeoBounds
import com.itvo.alertavecinal.data.util.ImageCompressor
import com.itvo.alertavecinal.data.util.safeCall
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.NewIncidentReport
import com.itvo.alertavecinal.domain.model.SyncStatus
import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.util.DomainResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import javax.inject.Inject

/**
 * Implementación de IncidentRepository.
 * Room es la fuente única de verdad: la UI siempre lee de Room;
 * Firestore actualiza Room en tiempo real cuando hay conexión.
 * Todo reporte nuevo pasa por la cola offline y lo sube WorkManager.
 */
class IncidentRepositoryImpl @Inject constructor(
    private val incidentDao: IncidentDao,
    private val pendingReportDao: PendingReportDao,
    private val remote: FirestoreIncidentDataSource,
    private val imageDataSource: SupabaseImageDataSource,
    private val imageCompressor: ImageCompressor,
    private val syncScheduler: SyncScheduler
) : IncidentRepository {

    override fun observeNearbyIncidents(center: GeoLocation, radiusKm: Int): Flow<List<IncidentReport>> =
        channelFlow {
            val bounds = GeoBounds.around(center, radiusKm)

            // Nube → Room (en paralelo; si falla, seguimos con la caché)
            launch {
                remote.observeNearby(center, radiusKm)
                    .catch { /* Sin conexión o sin permiso: el mapa usa la caché */ }
                    .collect { dtos ->
                        incidentDao.replaceSyncedInBounds(bounds, dtos.map { it.toEntity() })
                    }
            }

            // Room → UI
            incidentDao.observeInBounds(
                minLat = bounds.minLatitude,
                maxLat = bounds.maxLatitude,
                minLng = bounds.minLongitude,
                maxLng = bounds.maxLongitude
            )
                .map { entities -> entities.map { it.toDomain() } }
                .collect { send(it) }
        }

    override fun observeIncident(incidentId: String): Flow<IncidentReport?> = channelFlow {
        launch {
            remote.observeIncident(incidentId)
                .catch { /* Sin conexión: se muestra lo guardado en Room */ }
                .collect { dto -> if (dto != null) incidentDao.upsert(dto.toEntity()) }
        }

        incidentDao.observeById(incidentId)
            .map { it?.toDomain() }
            .collect { send(it) }
    }

    override suspend fun createIncident(report: NewIncidentReport, author: User): DomainResult<IncidentReport> =
        safeCall {
            val localId = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()

            val compressedPath = imageCompressor.compress(report.localPhotoPath, localId)
            val pending = report.copy(localPhotoPath = compressedPath)
                .toPendingEntity(localId, author, now)

            pendingReportDao.insert(pending)
            val cached = pending.toIncidentEntity()
            incidentDao.upsert(cached)

            syncScheduler.scheduleSync()
            cached.toDomain()
        }

    override suspend fun confirmIncident(incidentId: String, userId: String): DomainResult<Unit> =
        safeCall { remote.confirmIncident(incidentId, userId) }

    override fun observeHasUserConfirmed(incidentId: String, userId: String): Flow<Boolean> =
        remote.observeHasUserConfirmed(incidentId, userId)
            .catch { emit(false) }

    override suspend fun updateIncidentStatus(incidentId: String, newStatus: IncidentStatus): DomainResult<Unit> =
        safeCall {
            remote.updateStatus(incidentId, newStatus)
            incidentDao.getById(incidentId)?.let { cached ->
                incidentDao.upsert(cached.copy(status = newStatus.name, updatedAt = System.currentTimeMillis()))
            }
            Unit
        }

    override suspend fun syncPendingIncidents(): DomainResult<Int> = safeCall {
        var syncedCount = 0
        var firstError: Exception? = null

        for (pending in pendingReportDao.getAll()) {
            try {
                uploadPending(pending)
                syncedCount++
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pendingReportDao.registerFailure(pending.localId, e.message)
                incidentDao.updateSyncStatus(pending.localId, SyncStatus.FAILED.name)
                if (firstError == null) firstError = e
            }
        }

        firstError?.let { throw it }
        syncedCount
    }

    /** Sube foto → guarda en Firestore → actualiza caché → saca de la cola. */
    private suspend fun uploadPending(pending: PendingReportEntity) {
        val photoUrl = imageDataSource.uploadIncidentPhoto(
            userId = pending.authorId,
            incidentId = pending.localId,
            localPath = pending.localPhotoPath
        )
        val geohash = remote.geohashFor(GeoLocation(pending.latitude, pending.longitude))
        val dto = pending.toIncidentDto(photoUrl, geohash, System.currentTimeMillis())

        remote.saveIncident(dto)
        incidentDao.upsert(dto.toEntity())
        pendingReportDao.deleteById(pending.localId)
        File(pending.localPhotoPath).delete()
    }
}