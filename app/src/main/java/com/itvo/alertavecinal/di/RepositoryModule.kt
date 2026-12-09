package com.itvo.alertavecinal.di

import com.itvo.alertavecinal.data.repository.AuthRepositoryImpl
import com.itvo.alertavecinal.data.repository.IncidentRepositoryImpl
import com.itvo.alertavecinal.data.repository.PreferencesRepositoryImpl
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Vincula cada contrato del dominio con su implementación de la capa data. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindIncidentRepository(impl: IncidentRepositoryImpl): IncidentRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}