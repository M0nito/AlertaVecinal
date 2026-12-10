package com.itvo.alertavecinal.presentation.newreport

import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentCategory

data class NewReportUiState(
    val title: String = "",
    val description: String = "",
    val category: IncidentCategory? = null,
    /** Uri (content://) de la foto tomada o elegida. */
    val photoUri: String? = null,
    val location: GeoLocation? = null,
    val hasLocationPermission: Boolean = true,
    val isLocating: Boolean = false,
    val isSubmitting: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

sealed interface NewReportUiEvent {
    data class TitleChanged(val value: String) : NewReportUiEvent
    data class DescriptionChanged(val value: String) : NewReportUiEvent
    data class CategorySelected(val category: IncidentCategory) : NewReportUiEvent
    data class PhotoSelected(val uri: String) : NewReportUiEvent
    data object RemovePhoto : NewReportUiEvent
    data class LocationPermissionResult(val granted: Boolean) : NewReportUiEvent
    data object RefreshLocation : NewReportUiEvent
    data object CameraPermissionDenied : NewReportUiEvent
    data object Submit : NewReportUiEvent
    data object ErrorShown : NewReportUiEvent
}