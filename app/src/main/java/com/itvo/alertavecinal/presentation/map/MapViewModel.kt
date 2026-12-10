package com.itvo.alertavecinal.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itvo.alertavecinal.domain.location.LocationTracker
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.usecase.incident.GetNearbyIncidentsUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.GetUserPreferencesUseCase
import com.itvo.alertavecinal.domain.usecase.preferences.UpdateVisibleCategoriesUseCase
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.onError
import com.itvo.alertavecinal.presentation.util.toMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MapViewModel @Inject constructor(
    private val getNearbyIncidents: GetNearbyIncidentsUseCase,
    private val locationTracker: LocationTracker,
    getUserPreferences: GetUserPreferencesUseCase,
    private val updateVisibleCategories: UpdateVisibleCategoriesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    /** Centro de búsqueda de reportes (ubicación del usuario o el centro por defecto). */
    private val searchCenter = MutableStateFlow<GeoLocation?>(null)

    init {
        viewModelScope.launch {
            getUserPreferences().collect { preferences ->
                _uiState.update {
                    it.copy(
                        visibleCategories = preferences.visibleCategories,
                        radiusKm = preferences.searchRadiusKm
                    )
                }
            }
        }

        viewModelScope.launch {
            searchCenter
                .filterNotNull()
                .flatMapLatest { center -> getNearbyIncidents(center) }
                .collect { incidents -> _uiState.update { it.copy(incidents = incidents) } }
        }
    }

    fun onEvent(event: MapUiEvent) {
        when (event) {
            is MapUiEvent.LocationPermissionResult -> {
                _uiState.update { it.copy(hasLocationPermission = event.granted) }
                when {
                    event.granted && _uiState.value.userLocation == null -> locateUser()
                    !event.granted -> useDefaultCenter()
                }
            }

            MapUiEvent.CenterOnUser -> locateUser()

            is MapUiEvent.CategoryToggled -> {
                val current = _uiState.value.visibleCategories
                val updated = if (event.category in current) current - event.category else current + event.category
                viewModelScope.launch {
                    updateVisibleCategories(updated).onError { error ->
                        _uiState.update { it.copy(errorMessage = error.toMessage()) }
                    }
                }
            }

            is MapUiEvent.IncidentSelected -> _uiState.update { it.copy(selectedIncidentId = event.incidentId) }

            MapUiEvent.DismissSelection -> _uiState.update { it.copy(selectedIncidentId = null) }

            MapUiEvent.ErrorShown -> _uiState.update { it.copy(errorMessage = null) }
        }
    }

    private fun locateUser() {
        _uiState.update { it.copy(isLocating = true) }
        viewModelScope.launch {
            when (val result = locationTracker.getCurrentLocation()) {
                is DomainResult.Success -> {
                    searchCenter.value = result.data
                    _uiState.update {
                        it.copy(
                            isLocating = false,
                            userLocation = result.data,
                            cameraTarget = result.data,
                            cameraRequest = it.cameraRequest + 1
                        )
                    }
                }
                is DomainResult.Error -> {
                    _uiState.update { it.copy(isLocating = false, errorMessage = result.error.toMessage()) }
                    useDefaultCenter()
                }
            }
        }
    }

    private fun useDefaultCenter() {
        if (searchCenter.value != null) return
        searchCenter.value = DEFAULT_MAP_CENTER
        _uiState.update {
            it.copy(cameraTarget = DEFAULT_MAP_CENTER, cameraRequest = it.cameraRequest + 1)
        }
    }
}