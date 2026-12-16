package ru.itis.overdrive.core.data.repository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import ru.itis.overdrive.core.data.security.PasswordHasher
import ru.itis.overdrive.core.database.dao.UserDao
import ru.itis.overdrive.core.database.entity.UserEntity
import ru.itis.overdrive.core.datastore.OverdrivePreferencesDataSource
import ru.itis.overdrive.core.domain.model.User
import ru.itis.overdrive.core.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Эмуляция авторизации (у Jolpica её нет): пользователи — в Room,
 * id вошедшего пользователя (сессия) — в DataStore, поэтому вход «запоминается».
 */
internal class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val preferences: OverdrivePreferencesDataSource,
    private val passwordHasher: PasswordHasher,
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeCurrentUser(): Flow<User?> =
        preferences.sessionUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(null) else userDao.observeById(userId).map { it?.toDomain() }
        }

    override suspend fun isEmailTaken(email: String): Boolean = userDao.findByEmail(email) != null

    override suspend fun register(name: String, email: String, password: String): User {
        val id = userDao.insert(
            UserEntity(name = name, email = email, passwordHash = passwordHasher.hash(password)),
        )
        preferences.setSessionUserId(id)
        return User(id = id, name = name, email = email)
    }

    override suspend fun login(email: String, password: String): User? {
        val user = userDao.findByEmail(email)?.takeIf { passwordHasher.verify(password, it.passwordHash) }
        if (user != null) preferences.setSessionUserId(user.id)
        return user?.toDomain()
    }

    override suspend fun logout() {
        preferences.setSessionUserId(null)
    }

    private fun UserEntity.toDomain() = User(id = id, name = name, email = email)
}
