package com.itvo.alertavecinal.domain.repository

import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.util.DomainResult
import kotlinx.coroutines.flow.Flow

/** Contrato de autenticación, independiente del proveedor (Firebase, Supabase…). */
interface AuthRepository {

    /** Emite el usuario con sesión iniciada, o null si no hay sesión. */
    fun observeCurrentUser(): Flow<User?>

    /** Devuelve el usuario actual de forma inmediata, o null si no hay sesión. */
    fun getCurrentUser(): User?

    suspend fun signIn(email: String, password: String): DomainResult<User>

    suspend fun signUp(displayName: String, email: String, password: String): DomainResult<User>

    suspend fun signOut()
}