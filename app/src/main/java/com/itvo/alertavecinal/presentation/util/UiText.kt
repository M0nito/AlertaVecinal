package com.itvo.alertavecinal.presentation.util

import com.itvo.alertavecinal.domain.model.IncidentCategory
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.ValidationReason

/** Textos que ve el usuario a partir de los modelos del dominio. */

fun DomainError.toMessage(): String = when (this) {
    is DomainError.Validation -> reason.toMessage()
    DomainError.Network -> "Sin conexión a internet. Intenta de nuevo."
    DomainError.Unauthenticated -> "Tu sesión expiró. Inicia sesión de nuevo."
    DomainError.InvalidCredentials -> "Correo o contraseña incorrectos."
    DomainError.EmailAlreadyInUse -> "Ya existe una cuenta con ese correo."
    DomainError.PermissionDenied -> "No tienes permiso para realizar esta acción."
    DomainError.NotFound -> "El reporte ya no existe."
    DomainError.AlreadyVoted -> "Ya confirmaste este reporte."
    DomainError.InvalidStatusTransition -> "Ese cambio de estado no está permitido."
    DomainError.LocationUnavailable -> "No se pudo obtener tu ubicación. Activa el GPS."
    is DomainError.Unknown -> "Ocurrió un error inesperado. Intenta de nuevo."
}

fun ValidationReason.toMessage(): String = when (this) {
    ValidationReason.TITLE_EMPTY -> "Escribe un título."
    ValidationReason.TITLE_TOO_SHORT -> "El título debe tener al menos 5 caracteres."
    ValidationReason.TITLE_TOO_LONG -> "El título no puede pasar de 80 caracteres."
    ValidationReason.DESCRIPTION_TOO_SHORT -> "La descripción debe tener al menos 10 caracteres."
    ValidationReason.DESCRIPTION_TOO_LONG -> "La descripción no puede pasar de 500 caracteres."
    ValidationReason.PHOTO_REQUIRED -> "Agrega una fotografía como evidencia."
    ValidationReason.NAME_EMPTY -> "Escribe tu nombre."
    ValidationReason.INVALID_EMAIL -> "Escribe un correo válido."
    ValidationReason.PASSWORD_TOO_SHORT -> "La contraseña debe tener al menos 6 caracteres."
    ValidationReason.RADIUS_OUT_OF_RANGE -> "El radio debe estar entre 1 y 20 km."
    ValidationReason.NO_CATEGORIES_SELECTED -> "Selecciona al menos una categoría."
}

val IncidentCategory.label: String
    get() = when (this) {
        IncidentCategory.BACHE -> "Bache"
        IncidentCategory.ALUMBRADO -> "Alumbrado"
        IncidentCategory.BASURA -> "Basura"
        IncidentCategory.FUGA_DE_AGUA -> "Fuga de agua"
        IncidentCategory.SEGURIDAD -> "Seguridad"
        IncidentCategory.OTRO -> "Otro"
    }

val IncidentStatus.label: String
    get() = when (this) {
        IncidentStatus.PENDIENTE -> "Pendiente"
        IncidentStatus.EN_REVISION -> "En revisión"
        IncidentStatus.RESUELTO -> "Resuelto"
    }