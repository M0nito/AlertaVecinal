package com.itvo.alertavecinal.data.remote.firebase

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Acceso a Firebase Authentication (correo y contraseña).
 * Lanza las excepciones de Firebase; el repositorio las traduce a DomainError.
 */
class FirebaseAuthDataSource @Inject constructor(
    private val auth: FirebaseAuth
) {

    /** Usuario con sesión iniciada en este momento, o null. */
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    /** Emite el usuario actual cada vez que inicia o cierra sesión. */
    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun signIn(email: String, password: String): FirebaseUser {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        return result.user ?: error("Firebase no devolvió el usuario tras iniciar sesión")
    }

    /** Crea la cuenta y guarda el nombre visible en el perfil de Firebase. */
    suspend fun signUp(displayName: String, email: String, password: String): FirebaseUser {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user ?: error("Firebase no devolvió el usuario tras registrarse")

        val profile = UserProfileChangeRequest.Builder()
            .setDisplayName(displayName)
            .build()
        user.updateProfile(profile).await()
        user.reload().await()

        return auth.currentUser ?: user
    }

    fun signOut() {
        auth.signOut()
    }

    /**
     * Token de identidad (JWT) del usuario actual.
     * Supabase lo usa para saber quién sube cada foto.
     */
    suspend fun getIdToken(): String? =
        auth.currentUser?.getIdToken(false)?.await()?.token
}