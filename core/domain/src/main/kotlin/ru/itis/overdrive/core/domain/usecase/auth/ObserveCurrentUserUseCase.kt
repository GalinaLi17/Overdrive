package ru.itis.overdrive.core.domain.usecase.auth

import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.domain.model.User
import ru.itis.overdrive.core.domain.repository.AuthRepository
import javax.inject.Inject

/** Текущий пользователь (null — никто не вошёл). */
class ObserveCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<User?> = authRepository.observeCurrentUser()
}
