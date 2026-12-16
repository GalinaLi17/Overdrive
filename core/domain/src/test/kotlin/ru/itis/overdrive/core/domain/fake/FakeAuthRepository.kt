package ru.itis.overdrive.core.domain.fake

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ru.itis.overdrive.core.domain.model.User
import ru.itis.overdrive.core.domain.repository.AuthRepository

/** Подделка авторизации: пользователи и пароли хранятся в памяти. */
class FakeAuthRepository : AuthRepository {

    private val users = mutableListOf<Pair<User, String>>()
    val currentUser = MutableStateFlow<User?>(null)

    override fun observeCurrentUser(): Flow<User?> = currentUser

    override suspend fun isEmailTaken(email: String): Boolean = users.any { it.first.email == email }

    override suspend fun register(name: String, email: String, password: String): User {
        val user = User(id = users.size + 1L, name = name, email = email)
        users += user to password
        currentUser.value = user
        return user
    }

    override suspend fun login(email: String, password: String): User? {
        val user = users.firstOrNull { it.first.email == email && it.second == password }?.first
        if (user != null) currentUser.value = user
        return user
    }

    override suspend fun logout() {
        currentUser.value = null
    }
}
