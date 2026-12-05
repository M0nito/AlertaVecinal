package com.itvo.alertavecinal.domain.usecase.auth

import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.ValidationReason

/** Inicia sesión validando primero el formato del correo y la contraseña. */
class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): DomainResult<User> {
        val cleanEmail = email.trim()

        if (!AuthValidation.isValidEmail(cleanEmail)) {
            return DomainResult.Error(DomainError.Validation(ValidationReason.INVALID_EMAIL))
        }
        if (!AuthValidation.isValidPassword(password)) {
            return DomainResult.Error(DomainError.Validation(ValidationReason.PASSWORD_TOO_SHORT))
        }

        return authRepository.signIn(cleanEmail, password)
    }
}