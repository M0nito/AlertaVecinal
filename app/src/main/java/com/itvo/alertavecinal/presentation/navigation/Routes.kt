package com.itvo.alertavecinal.presentation.navigation

import kotlinx.serialization.Serializable

/** Destinos de navegación (rutas tipadas). */

@Serializable
data object AuthRoute

@Serializable
data object MapRoute

@Serializable
data object NewReportRoute

@Serializable
data class DetailRoute(val incidentId: String)

@Serializable
data object SettingsRoute