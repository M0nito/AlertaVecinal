package com.itvo.alertavecinal.data.mapper

import com.google.firebase.auth.FirebaseUser
import com.itvo.alertavecinal.domain.model.User

/**
 * Usuario de Firebase Auth → modelo del dominio.
 * Si no tiene nombre visible, usa la parte del correo antes de la @.
 */
fun FirebaseUser.toDomain(): User = User(
    id = uid,
    email = email.orEmpty(),
    displayName = displayName?.takeIf { it.isNotBlank() }
        ?: email?.substringBefore("@").orEmpty()
)