package com.itvo.alertavecinal.presentation.auth

/** Modo del formulario: iniciar sesión o crear cuenta. */
enum class AuthMode { LOGIN, REGISTER }

/** Estado de la pantalla de autenticación. */
data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/** Acciones del usuario en la pantalla (flujo unidireccional: UI → ViewModel). */
sealed interface AuthUiEvent {
    data class DisplayNameChanged(val value: String) : AuthUiEvent
    data class EmailChanged(val value: String) : AuthUiEvent
    data class PasswordChanged(val value: String) : AuthUiEvent
    data object ToggleMode : AuthUiEvent
    data object Submit : AuthUiEvent
}
