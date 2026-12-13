package ru.itis.overdrive.core.domain.usecase.auth

import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.domain.model.AuthResult
import ru.itis.overdrive.core.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Регистрация. Проверки по порядку: имя не пустое, email корректный,
 * пароль не короче 6 символов, пароли совпадают, email ещё не занят.
 */
class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        repeatPassword: String,
    ): AuthResult {
        val normalizedEmail = CredentialsValidator.normalizeEmail(email)
        val failure = when {
            name.isBlank() -> AuthFailure.EMPTY_NAME
            !CredentialsValidator.isEmailValid(normalizedEmail) -> AuthFailure.INVALID_EMAIL
            !CredentialsValidator.isPasswordLongEnough(password) -> AuthFailure.SHORT_PASSWORD
            password != repeatPassword -> AuthFailure.PASSWORDS_DO_NOT_MATCH
            authRepository.isEmailTaken(normalizedEmail) -> AuthFailure.EMAIL_TAKEN
            else -> null
        }
        if (failure != null) return AuthResult.Failure(failure)

        val user = authRepository.register(name.trim(), normalizedEmail, password)
        return AuthResult.Success(user)
    }
}
