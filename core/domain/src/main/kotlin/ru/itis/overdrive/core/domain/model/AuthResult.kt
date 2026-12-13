package ru.itis.overdrive.core.domain.model

/** Причины, по которым вход или регистрация не удались. */
enum class AuthFailure {
    EMPTY_NAME,
    INVALID_EMAIL,
    SHORT_PASSWORD,
    PASSWORDS_DO_NOT_MATCH,
    EMAIL_TAKEN,
    WRONG_CREDENTIALS,
}

/** Результат входа/регистрации. */
sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data class Failure(val reason: AuthFailure) : AuthResult
}
