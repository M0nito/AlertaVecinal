package com.itvo.alertavecinal.presentation.auth

import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.usecase.auth.LoginUseCase
import com.itvo.alertavecinal.domain.usecase.auth.RegisterUseCase
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.presentation.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAuthRepository()

    private fun createViewModel() = AuthViewModel(
        login = LoginUseCase(repository),
        register = RegisterUseCase(repository)
    )

    @Test
    fun `el estado inicial es modo login sin errores ni carga`() {
        val state = createViewModel().uiState.value

        assertEquals(AuthMode.LOGIN, state.mode)
        assertNull(state.errorMessage)
        assertFalse(state.isLoading)
    }

    @Test
    fun `correo invalido muestra mensaje y no llama al repositorio`() {
        val viewModel = createViewModel()

        viewModel.onEvent(AuthUiEvent.EmailChanged("correo-sin-arroba"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertEquals("Escribe un correo válido.", state.errorMessage)
        assertFalse(state.isLoading)
        assertEquals(0, repository.signInCalls)
    }

    @Test
    fun `inicio de sesion exitoso termina la carga sin error y envia el correo limpio`() {
        val viewModel = createViewModel()

        viewModel.onEvent(AuthUiEvent.EmailChanged("  roman@itvo.mx  "))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
        assertFalse(state.isLoading)
        assertEquals(1, repository.signInCalls)
        assertEquals("roman@itvo.mx", repository.lastEmail)
    }

    @Test
    fun `credenciales incorrectas muestran el mensaje correspondiente`() {
        repository.signInResult = DomainResult.Error(DomainError.InvalidCredentials)
        val viewModel = createViewModel()

        viewModel.onEvent(AuthUiEvent.EmailChanged("roman@itvo.mx"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("incorrecta"))
        viewModel.onEvent(AuthUiEvent.Submit)

        assertEquals("Correo o contraseña incorrectos.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `cambiar de modo pasa a registro y limpia el error`() {
        val viewModel = createViewModel()
        viewModel.onEvent(AuthUiEvent.Submit) // provoca un error (campos vacíos)

        viewModel.onEvent(AuthUiEvent.ToggleMode)

        val state = viewModel.uiState.value
        assertEquals(AuthMode.REGISTER, state.mode)
        assertNull(state.errorMessage)
    }

    @Test
    fun `registro sin nombre muestra error de nombre`() {
        val viewModel = createViewModel()
        viewModel.onEvent(AuthUiEvent.ToggleMode)

        viewModel.onEvent(AuthUiEvent.EmailChanged("roman@itvo.mx"))
        viewModel.onEvent(AuthUiEvent.PasswordChanged("123456"))
        viewModel.onEvent(AuthUiEvent.Submit)

        assertEquals("Escribe tu nombre.", viewModel.uiState.value.errorMessage)
        assertEquals(0, repository.signUpCalls)
    }
}

/** Repositorio falso en memoria: permite controlar la respuesta y contar llamadas. */
private class FakeAuthRepository : AuthRepository {

    var signInResult: DomainResult<User> =
        DomainResult.Success(User(id = "uid-1", email = "roman@itvo.mx", displayName = "Roman"))

    var signInCalls = 0
    var signUpCalls = 0
    var lastEmail: String? = null

    override fun observeCurrentUser(): Flow<User?> = flowOf(null)

    override fun getCurrentUser(): User? = null

    override suspend fun signIn(email: String, password: String): DomainResult<User> {
        signInCalls++
        lastEmail = email
        return signInResult
    }

    override suspend fun signUp(displayName: String, email: String, password: String): DomainResult<User> {
        signUpCalls++
        lastEmail = email
        return signInResult
    }

    override suspend fun signOut() = Unit
}