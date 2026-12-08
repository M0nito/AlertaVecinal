package com.itvo.alertavecinal.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.itvo.alertavecinal.data.local.entity.PendingReportEntity
import kotlinx.coroutines.flow.Flow

/** Operaciones sobre la cola de reportes pendientes de subir. */
@Dao
interface PendingReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: PendingReportEntity)

    /** Todos los pendientes, del más antiguo al más reciente (orden de llegada). */
    @Query("SELECT * FROM pending_reports ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingReportEntity>

    /** Cantidad de pendientes; útil para mostrar un aviso en la UI. */
    @Query("SELECT COUNT(*) FROM pending_reports")
    fun observeCount(): Flow<Int>

    @Query("DELETE FROM pending_reports WHERE localId = :localId")
    suspend fun deleteById(localId: String)

    @Query(
        """
        UPDATE pending_reports
        SET attempts = attempts + 1, lastError = :error
        WHERE localId = :localId
        """
    )
    suspend fun registerFailure(localId: String, error: String?)
}