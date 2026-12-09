package com.itvo.alertavecinal.data.util

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import com.itvo.alertavecinal.domain.util.ValidationReason
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.exceptions.UnauthorizedRestException
import kotlinx.coroutines.CancellationException
import java.io.IOException

/**
 * Ejecuta una operación remota y convierte cualquier excepción en DomainError.
 * Las cancelaciones de corrutinas se vuelven a lanzar (no son errores reales).
 */
suspend fun <T> safeCall(block: suspend () -> T): DomainResult<T> =
    try {
        DomainResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        DomainResult.Error(e.toDomainError())
    }

/** Traduce excepciones de Firebase, Supabase y red a errores del dominio. */
fun Throwable.toDomainError(): DomainError = when (this) {
    // --- Firebase Auth (el orden importa: WeakPassword es un tipo de InvalidCredentials) ---
    is FirebaseAuthWeakPasswordException ->
        DomainError.Validation(ValidationReason.PASSWORD_TOO_SHORT)
    is FirebaseAuthUserCollisionException -> DomainError.EmailAlreadyInUse
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException -> DomainError.InvalidCredentials

    // --- Firestore ---
    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> DomainError.PermissionDenied
        FirebaseFirestoreException.Code.UNAUTHENTICATED -> DomainError.Unauthenticated
        FirebaseFirestoreException.Code.NOT_FOUND -> DomainError.NotFound
        FirebaseFirestoreException.Code.ALREADY_EXISTS -> DomainError.AlreadyVoted
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> DomainError.Network
        else -> DomainError.Unknown(message)
    }

    // --- Supabase Storage ---
    is UnauthorizedRestException -> DomainError.PermissionDenied
    is RestException -> DomainError.Unknown(message)
    is HttpRequestException -> DomainError.Network

    // --- Red en general ---
    is FirebaseNetworkException,
    is IOException -> DomainError.Network

    else -> DomainError.Unknown(message)
}