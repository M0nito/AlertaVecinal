package com.itvo.alertavecinal.domain.usecase.auth

import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

/** Emite el usuario con sesión iniciada (o null) cada vez que cambia. */
class ObserveCurrentUserUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<User?> = authRepository.observeCurrentUser()
}