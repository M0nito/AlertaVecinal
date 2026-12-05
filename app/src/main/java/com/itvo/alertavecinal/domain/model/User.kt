package com.itvo.alertavecinal.domain.model

/** Usuario autenticado de la aplicación. */
data class User(
    val id: String,
    val email: String,
    val displayName: String
)