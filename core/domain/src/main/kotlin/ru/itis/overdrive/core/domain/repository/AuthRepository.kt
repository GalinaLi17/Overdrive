package ru.itis.overdrive.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.domain.model.User

/** Локальная (эмулированная) авторизация: пользователи хранятся в Room, сессия — в DataStore. */
interface AuthRepository {
    /** Текущий вошедший пользователь или null. */
    fun observeCurrentUser(): Flow<User?>

    suspend fun isEmailTaken(email: String): Boolean

    /** Создаёт пользователя (пароль хэшируется) и сразу входит под ним. */
    suspend fun register(name: String, email: String, password: String): User

    /** Возвращает пользователя при верных email и пароле, иначе null. */
    suspend fun login(email: String, password: String): User?

    suspend fun logout()
}
