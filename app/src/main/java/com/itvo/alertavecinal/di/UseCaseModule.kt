package com.itvo.alertavecinal.di

import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.repository.IncidentRepository
import com.itvo.alertavecinal.domain.repository.PreferencesRepository
import com.itvo.alertavecinal.domain.usecase.auth.LoginUseCase
import com.itvo.alertavecinal.domain.usecase.auth.LogoutUseCase
import com.itvo.alertavecinal.domain.usecase.auth.ObserveCurrentUserUseCase
import com.itvo.alertavecinal.domain.usecase.auth.RegisterUseCase
import com.itvo.alertavecinal.domain.usecase.incident.CreateReportUseCase
import com.itvo.alertavecinal.domain.usecase.incident.GetIncidentDetailUseCase
import com.itvo.alertavecinal.domain.usecase.incident.GetNearbyIncidentsUseCase
import com.itvo.alertavecinal.domain.usecase.incident.ObserveUserConfirmationUseCase
import com.itvo.alertavecinal.domain.usecase.incident.SyncPendingReportsUseCase
import com.itvo.alertavecinal.domain.usecase.incident.UpdateIncidentStatusUseCase
import com.itvo.alertavecinal.domain.usecase.incident.VoteIncidentUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.GetUserPreferencesUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.UpdateSearchRadiusUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.UpdateThemeModeUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.UpdateVisibleCategoriesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Crea los casos de uso del dominio.
 * Se hace aquí porque domain no usa @Inject (debe ser Kotlin puro).
 * Cada función declara su tipo de retorno explícito (requisito de KSP).
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    // --- Autenticación ---
    @Provides
    fun provideLogin(auth: AuthRepository): LoginUseCase =
        LoginUseCase(auth)

    @Provides
    fun provideRegister(auth: AuthRepository): RegisterUseCase =
        RegisterUseCase(auth)

    @Provides
    fun provideLogout(auth: AuthRepository): LogoutUseCase =
        LogoutUseCase(auth)

    @Provides
    fun provideObserveCurrentUser(auth: AuthRepository): ObserveCurrentUserUseCase =
        ObserveCurrentUserUseCase(auth)

    // --- Preferencias ---
    @Provides
    fun provideGetUserPreferences(prefs: PreferencesRepository): GetUserPreferencesUseCase =
        GetUserPreferencesUseCase(prefs)

    @Provides
    fun provideUpdateSearchRadius(prefs: PreferencesRepository): UpdateSearchRadiusUseCase =
        UpdateSearchRadiusUseCase(prefs)

    @Provides
    fun provideUpdateVisibleCategories(prefs: PreferencesRepository): UpdateVisibleCategoriesUseCase =
        UpdateVisibleCategoriesUseCase(prefs)

    @Provides
    fun provideUpdateThemeMode(prefs: PreferencesRepository): UpdateThemeModeUseCase =
        UpdateThemeModeUseCase(prefs)

    // --- Incidencias ---
    @Provides
    fun provideCreateReport(
        incidents: IncidentRepository,
        auth: AuthRepository
    ): CreateReportUseCase = CreateReportUseCase(incidents, auth)

    @Provides
    fun provideGetNearbyIncidents(
        incidents: IncidentRepository,
        prefs: PreferencesRepository
    ): GetNearbyIncidentsUseCase = GetNearbyIncidentsUseCase(incidents, prefs)

    @Provides
    fun provideGetIncidentDetail(incidents: IncidentRepository): GetIncidentDetailUseCase =
        GetIncidentDetailUseCase(incidents)

    @Provides
    fun provideObserveUserConfirmation(
        incidents: IncidentRepository,
        auth: AuthRepository
    ): ObserveUserConfirmationUseCase = ObserveUserConfirmationUseCase(incidents, auth)

    @Provides
    fun provideVoteIncident(
        incidents: IncidentRepository,
        auth: AuthRepository
    ): VoteIncidentUseCase = VoteIncidentUseCase(incidents, auth)

    @Provides
    fun provideUpdateIncidentStatus(
        incidents: IncidentRepository,
        auth: AuthRepository
    ): UpdateIncidentStatusUseCase = UpdateIncidentStatusUseCase(incidents, auth)

    @Provides
    fun provideSyncPendingReports(incidents: IncidentRepository): SyncPendingReportsUseCase =
        SyncPendingReportsUseCase(incidents)
}