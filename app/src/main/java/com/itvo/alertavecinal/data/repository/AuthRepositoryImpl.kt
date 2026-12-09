package com.itvo.alertavecinal.data.repository

import com.itvo.alertavecinal.data.mapper.toDomain
import com.itvo.alertavecinal.data.remote.firebase.FirebaseAuthDataSource
import com.itvo.alertavecinal.data.util.safeCall
import com.itvo.alertavecinal.domain.model.User
import com.itvo.alertavecinal.domain.repository.AuthRepository
import com.itvo.alertavecinal.domain.util.DomainResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Implementación de AuthRepository con Firebase Authentication. */
class AuthRepositoryImpl @Inject constructor(
    private val dataSource: FirebaseAuthDataSource
) : AuthRepository {

    override fun observeCurrentUser(): Flow<User?> =
        dataSource.observeAuthState().map { it?.toDomain() }

    override fun getCurrentUser(): User? = dataSource.currentUser?.toDomain()

    override suspend fun signIn(email: String, password: String): DomainResult<User> = safeCall {
        dataSource.signIn(email, password).toDomain()
    }

    override suspend fun signUp(displayName: String, email: String, password: String): DomainResult<User> =
        safeCall {
            dataSource.signUp(displayName, email, password).toDomain()
        }

    override suspend fun signOut() {
        dataSource.signOut()
    }
}