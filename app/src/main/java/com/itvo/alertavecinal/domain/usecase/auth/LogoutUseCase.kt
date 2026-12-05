package com.itvo.alertavecinal.domain.usecase.auth

import com.itvo.alertavecinal.domain.repository.AuthRepository

/** Cierra la sesión del usuario actual. */
class LogoutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke() {
        authRepository.signOut()
    }
}