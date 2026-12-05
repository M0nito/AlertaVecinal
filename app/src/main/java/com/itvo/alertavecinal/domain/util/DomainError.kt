package com.itvo.alertavecinal.domain.util

/** Errores de negocio, independientes de Firebase, Room o Android. */
sealed interface DomainError {
    data class Validation(val reason: ValidationReason) : DomainError
    data object Network : DomainError
    data object Unauthenticated : DomainError
    data object InvalidCredentials : DomainError
    data object EmailAlreadyInUse : DomainError
    data object PermissionDenied : DomainError
    data object NotFound : DomainError
    data object AlreadyVoted : DomainError
    data object InvalidStatusTransition : DomainError
    data object LocationUnavailable : DomainError
    data class Unknown(val message: String? = null) : DomainError
}

/** Motivos concretos por los que una validación puede fallar. */
enum class ValidationReason {
    TITLE_EMPTY,
    TITLE_TOO_SHORT,
    TITLE_TOO_LONG,
    DESCRIPTION_TOO_SHORT,
    DESCRIPTION_TOO_LONG,
    PHOTO_REQUIRED,
    NAME_EMPTY,
    INVALID_EMAIL,
    PASSWORD_TOO_SHORT,
    RADIUS_OUT_OF_RANGE,
    NO_CATEGORIES_SELECTED
}