package com.itvo.alertavecinal.domain.usecase.auth

/**
 * Reglas de validación de credenciales.
 * Usa Regex de Kotlin puro en lugar de android.util.Patterns
 * para no depender del framework de Android.
 */
internal object AuthValidation {

    const val MIN_PASSWORD_LENGTH = 6

    private val EMAIL_REGEX =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean = EMAIL_REGEX.matches(email)

    fun isValidPassword(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH
}