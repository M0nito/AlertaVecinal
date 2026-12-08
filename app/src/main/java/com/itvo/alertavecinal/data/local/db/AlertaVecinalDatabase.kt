package com.itvo.alertavecinal.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.itvo.alertavecinal.data.local.dao.IncidentDao
import com.itvo.alertavecinal.data.local.dao.PendingReportDao
import com.itvo.alertavecinal.data.local.entity.IncidentEntity
import com.itvo.alertavecinal.data.local.entity.PendingReportEntity

/**
 * Base de datos local de AlertaVecinal.
 * La instancia la crea Hilt en di/DatabaseModule (no se instancia manualmente).
 */
@Database(
    entities = [IncidentEntity::class, PendingReportEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AlertaVecinalDatabase : RoomDatabase() {

    abstract fun incidentDao(): IncidentDao

    abstract fun pendingReportDao(): PendingReportDao

    companion object {
        const val DATABASE_NAME = "alerta_vecinal.db"
    }
}