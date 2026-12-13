package ru.itis.overdrive.core.domain.usecase.auth

import ru.itis.overdrive.core.domain.repository.AuthRepository
import javax.inject.Inject

/** Выход из аккаунта (сессия очищается). */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() {
        authRepository.logout()
    }
}
