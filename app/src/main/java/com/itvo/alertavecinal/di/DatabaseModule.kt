package com.itvo.alertavecinal.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.itvo.alertavecinal.data.local.dao.IncidentDao
import com.itvo.alertavecinal.data.local.dao.PendingReportDao
import com.itvo.alertavecinal.data.local.datastore.UserPreferencesDataSource
import com.itvo.alertavecinal.data.local.db.AlertaVecinalDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Persistencia local: Room y DataStore (una sola instancia de cada uno). */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AlertaVecinalDatabase =
        Room.databaseBuilder(
            context,
            AlertaVecinalDatabase::class.java,
            AlertaVecinalDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    fun provideIncidentDao(database: AlertaVecinalDatabase): IncidentDao = database.incidentDao()

    @Provides
    fun providePendingReportDao(database: AlertaVecinalDatabase): PendingReportDao =
        database.pendingReportDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(UserPreferencesDataSource.FILE_NAME) }
        )
}