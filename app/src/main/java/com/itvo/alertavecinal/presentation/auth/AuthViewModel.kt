package com.itvo.alertavecinal.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itvo.alertavecinal.domain.usecase.auth.LoginUseCase
import com.itvo.alertavecinal.domain.usecase.auth.RegisterUseCase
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
class AuthViewModel @Inject constructor(
    private val login: LoginUseCase,
    private val register: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.DisplayNameChanged ->
                _uiState.update { it.copy(displayName = event.value, errorMessage = null) }
            is AuthUiEvent.EmailChanged ->
                _uiState.update { it.copy(email = event.value, errorMessage = null) }
            is AuthUiEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value, errorMessage = null) }
            AuthUiEvent.ToggleMode ->
                _uiState.update {
                    it.copy(
                        mode = if (it.mode == AuthMode.LOGIN) AuthMode.REGISTER else AuthMode.LOGIN,
                        errorMessage = null
                    )
                }
            AuthUiEvent.Submit -> submit()
        }
    }

    /** Si tiene éxito, la sesión cambia y la navegación lleva al mapa automáticamente. */
    private fun submit() {
        val current = _uiState.value
        if (current.isLoading) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = when (current.mode) {
                AuthMode.LOGIN -> login(current.email, current.password)
                AuthMode.REGISTER -> register(current.displayName, current.email, current.password)
            }

            _uiState.update {
                when (result) {
                    is DomainResult.Success -> it.copy(isLoading = false)
                    is DomainResult.Error -> it.copy(isLoading = false, errorMessage = result.error.toMessage())
                }
            }
        }
    }
}
