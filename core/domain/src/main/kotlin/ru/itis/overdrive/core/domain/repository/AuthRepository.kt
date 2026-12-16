package ru.itis.overdrive.core.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.itis.overdrive.core.domain.model.User

interface AuthRepository {
    fun observeCurrentUser(): Flow<User?>

    suspend fun isEmailTaken(email: String): Boolean

    suspend fun register(name: String, email: String, password: String): User

    suspend fun login(email: String, password: String): User?

    suspend fun logout()
}
