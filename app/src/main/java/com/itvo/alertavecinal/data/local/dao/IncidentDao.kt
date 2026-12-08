package com.itvo.alertavecinal.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.itvo.alertavecinal.data.local.entity.IncidentEntity
import com.itvo.alertavecinal.data.util.GeoBounds
import kotlinx.coroutines.flow.Flow

/** Consultas sobre la caché local de incidencias. */
@Dao
abstract class IncidentDao {

    /**
     * Emite las incidencias dentro del rectángulo indicado.
     * Room vuelve a emitir automáticamente cada vez que la tabla cambia.
     */
    @Query(
        """
        SELECT * FROM incidents
        WHERE latitude BETWEEN :minLat AND :maxLat
          AND longitude BETWEEN :minLng AND :maxLng
        ORDER BY createdAt DESC
        """
    )
    abstract fun observeInBounds(
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double
    ): Flow<List<IncidentEntity>>

    @Query("SELECT * FROM incidents WHERE id = :id")
    abstract fun observeById(id: String): Flow<IncidentEntity?>

    @Query("SELECT * FROM incidents WHERE id = :id")
    abstract suspend fun getById(id: String): IncidentEntity?

    /** Inserta o actualiza (si ya existe el id). */
    @Upsert
    abstract suspend fun upsert(incident: IncidentEntity)

    @Upsert
    abstract suspend fun upsertAll(incidents: List<IncidentEntity>)

    @Query("UPDATE incidents SET syncStatus = :syncStatus WHERE id = :id")
    abstract suspend fun updateSyncStatus(id: String, syncStatus: String)

    /** Borra solo los ya sincronizados dentro del rectángulo (nunca los pendientes). */
    @Query(
        """
        DELETE FROM incidents
        WHERE syncStatus = 'SYNCED'
          AND latitude BETWEEN :minLat AND :maxLat
          AND longitude BETWEEN :minLng AND :maxLng
        """
    )
    abstract suspend fun deleteSyncedInBounds(
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double
    )

    /**
     * Reemplaza la caché de una zona con los datos frescos de la nube,
     * en una sola transacción (todo o nada). Los reportes pendientes se conservan.
     */
    @Transaction
    open suspend fun replaceSyncedInBounds(bounds: GeoBounds, incidents: List<IncidentEntity>) {
        deleteSyncedInBounds(
            minLat = bounds.minLatitude,
            maxLat = bounds.maxLatitude,
            minLng = bounds.minLongitude,
            maxLng = bounds.maxLongitude
        )
        upsertAll(incidents)
    }
}