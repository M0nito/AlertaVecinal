package com.itvo.alertavecinal.domain.util

/** Resultado de una operación del dominio: éxito con datos o error de negocio. */
sealed interface DomainResult<out T> {
    data class Success<out T>(val data: T) : DomainResult<T>
    data class Error(val error: DomainError) : DomainResult<Nothing>
}

/** Transforma el dato si es éxito; si es error, lo deja pasar igual. */
inline fun <T, R> DomainResult<T>.map(transform: (T) -> R): DomainResult<R> =
    when (this) {
        is DomainResult.Success -> DomainResult.Success(transform(data))
        is DomainResult.Error -> this
    }

/** Ejecuta [action] solo si el resultado es éxito. */
inline fun <T> DomainResult<T>.onSuccess(action: (T) -> Unit): DomainResult<T> {
    if (this is DomainResult.Success) action(data)
    return this
}

/** Ejecuta [action] solo si el resultado es error. */
inline fun <T> DomainResult<T>.onError(action: (DomainError) -> Unit): DomainResult<T> {
    if (this is DomainResult.Error) action(error)
    return this
}