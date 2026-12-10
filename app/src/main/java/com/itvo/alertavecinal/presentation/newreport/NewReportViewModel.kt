package com.itvo.alertavecinal.presentation.newreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itvo.alertavecinal.domain.location.LocationTracker
import com.itvo.alertavecinal.domain.model.NewIncidentReport
import com.itvo.alertavecinal.domain.usecase.incident.CreateReportUseCase
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.presentation.util.toMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewReportViewModel @Inject constructor(
    private val createReport: CreateReportUseCase,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewReportUiState())
    val uiState: StateFlow<NewReportUiState> = _uiState.asStateFlow()

    fun onEvent(event: NewReportUiEvent) {
        when (event) {
            is NewReportUiEvent.TitleChanged -> _uiState.update { it.copy(title = event.value) }
            is NewReportUiEvent.DescriptionChanged -> _uiState.update { it.copy(description = event.value) }
            is NewReportUiEvent.CategorySelected -> _uiState.update { it.copy(category = event.category) }
            is NewReportUiEvent.PhotoSelected -> _uiState.update { it.copy(photoUri = event.uri) }
            NewReportUiEvent.RemovePhoto -> _uiState.update { it.copy(photoUri = null) }

            is NewReportUiEvent.LocationPermissionResult -> {
                _uiState.update { it.copy(hasLocationPermission = event.granted) }
                if (event.granted && _uiState.value.location == null) locate()
            }

            NewReportUiEvent.RefreshLocation -> locate()

            NewReportUiEvent.CameraPermissionDenied ->
                showError("Se necesita permiso de cámara para tomar la foto.")

            NewReportUiEvent.Submit -> submit()
            NewReportUiEvent.ErrorShown -> _uiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun locate() {
        _uiState.update { it.copy(isLocating = true) }
        viewModelScope.launch {
            when (val result = locationTracker.getCurrentLocation()) {
                is DomainResult.Success ->
                    _uiState.update { it.copy(isLocating = false, location = result.data) }
                is DomainResult.Error ->
                    _uiState.update { it.copy(isLocating = false, errorMessage = result.error.toMessage()) }
            }
        }
    }

    private fun submit() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val category = current.category ?: return showError("Selecciona una categoría.")
        val location = current.location ?: return showError("Aún no tenemos tu ubicación. Toca \"Actualizar\".")

        _uiState.update { it.copy(isSubmitting = true) }

        viewModelScope.launch {
            val report = NewIncidentReport(
                title = current.title,
                description = current.description,
                category = category,
                location = location,
                localPhotoPath = current.photoUri.orEmpty()
            )
            when (val result = createReport(report)) {
                is DomainResult.Success ->
                    _uiState.update { it.copy(isSubmitting = false, isSaved = true) }
                is DomainResult.Error ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.error.toMessage()) }
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }
}