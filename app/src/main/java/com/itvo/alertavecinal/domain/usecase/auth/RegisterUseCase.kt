package com.itvo.alertavecinal.domain.usecase.auth

import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.ValidationReason

/** Registra un usuario nuevo validando nombre, correo y contraseña. */
class RegisterUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        displayName: String,
        email: String,
        password: String
    ): DomainResult<User> {
        val cleanName = displayName.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty()) {
            return DomainResult.Error(DomainError.Validation(ValidationReason.NAME_EMPTY))
        }
        if (!AuthValidation.isValidEmail(cleanEmail)) {
            return DomainResult.Error(DomainError.Validation(ValidationReason.INVALID_EMAIL))
        }
        if (!AuthValidation.isValidPassword(password)) {
            return DomainResult.Error(DomainError.Validation(ValidationReason.PASSWORD_TOO_SHORT))
        }

        return authRepository.signUp(cleanName, cleanEmail, password)
    }
}