package ru.itis.overdrive.core.domain.usecase.auth

import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.core.domain.model.AuthResult
import ru.itis.overdrive.core.domain.repository.AuthRepository
import javax.inject.Inject

/** Вход по email и паролю. */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AuthResult {
        val normalizedEmail = CredentialsValidator.normalizeEmail(email)
        if (!CredentialsValidator.isEmailValid(normalizedEmail)) {
            return AuthResult.Failure(AuthFailure.INVALID_EMAIL)
        }
        val user = authRepository.login(normalizedEmail, password)
        return if (user != null) AuthResult.Success(user) else AuthResult.Failure(AuthFailure.WRONG_CREDENTIALS)
    }
}
