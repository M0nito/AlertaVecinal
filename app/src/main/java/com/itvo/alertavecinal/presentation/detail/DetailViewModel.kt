package com.itvo.alertavecinal.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.itvo.alertavecinal.domain.usecase.auth.ObserveCurrentUserUseCase
import com.itvo.alertavecinal.domain.usecase.incident.GetIncidentDetailUseCase
import com.itvo.alertavecinal.domain.usecase.incident.ObserveUserConfirmationUseCase
import com.itvo.alertavecinal.domain.usecase.incident.UpdateIncidentStatusUseCase
import com.itvo.alertavecinal.domain.usecase.incident.VoteIncidentUseCase
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.presentation.navigation.DetailRoute
import com.itvo.alertavecinal.presentation.util.label
import com.itvo.alertavecinal.presentation.util.toMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getIncidentDetail: GetIncidentDetailUseCase,
    observeUserConfirmation: ObserveUserConfirmationUseCase,
    observeCurrentUser: ObserveCurrentUserUseCase,
    private val voteIncident: VoteIncidentUseCase,
    private val updateIncidentStatus: UpdateIncidentStatusUseCase
) : ViewModel() {

    private val incidentId: String = savedStateHandle.toRoute<DetailRoute>().incidentId

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getIncidentDetail(incidentId).collect { incident ->
                _uiState.update { it.copy(isLoading = false, incident = incident) }
            }
        }
        viewModelScope.launch {
            observeUserConfirmation(incidentId).collect { confirmed ->
                _uiState.update { it.copy(hasConfirmed = confirmed) }
            }
        }
        viewModelScope.launch {
            observeCurrentUser().collect { user ->
                _uiState.update { it.copy(currentUserId = user?.id) }
            }
        }
    }

    fun onEvent(event: DetailUiEvent) {
        when (event) {
            DetailUiEvent.Vote -> vote()
            DetailUiEvent.AdvanceStatus -> advanceStatus()
            DetailUiEvent.MessageShown -> _uiState.update { it.copy(message = null) }
        }
    }

    private fun vote() {
        if (_uiState.value.isVoting) return
        _uiState.update { it.copy(isVoting = true) }

        viewModelScope.launch {
            val message = when (val result = voteIncident(incidentId)) {
                is DomainResult.Success -> "¡Gracias por confirmar esta incidencia!"
                is DomainResult.Error ->
                    if (result.error == DomainError.PermissionDenied) "No puedes confirmar tu propio reporte."
                    else result.error.toMessage()
            }
            _uiState.update { it.copy(isVoting = false, message = message) }
        }
    }

    private fun advanceStatus() {
        val next = _uiState.value.nextStatus ?: return
        if (_uiState.value.isUpdatingStatus) return
        _uiState.update { it.copy(isUpdatingStatus = true) }

        viewModelScope.launch {
            val message = when (val result = updateIncidentStatus(incidentId, next)) {
                is DomainResult.Success -> "Estado actualizado a \"${next.label}\"."
                is DomainResult.Error -> result.error.toMessage()
            }
            _uiState.update { it.copy(isUpdatingStatus = false, message = message) }
        }
    }
}