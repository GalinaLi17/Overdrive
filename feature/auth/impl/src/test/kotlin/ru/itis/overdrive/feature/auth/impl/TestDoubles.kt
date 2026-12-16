package ru.itis.overdrive.feature.auth.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import ru.itis.overdrive.core.analytics.AnalyticsTracker
import ru.itis.overdrive.core.domain.model.User
import ru.itis.overdrive.core.domain.repository.AuthRepository

/** Авторизация в памяти для тестов ViewModel. */
internal class InMemoryAuthRepository : AuthRepository {
    private val users = mutableMapOf<String, Pair<User, String>>()
    val currentUser = MutableStateFlow<User?>(null)

    override fun observeCurrentUser(): Flow<User?> = currentUser
    override suspend fun isEmailTaken(email: String) = users.containsKey(email)
    override suspend fun register(name: String, email: String, password: String): User {
        val user = User(users.size + 1L, name, email)
        users[email] = user to password
        currentUser.value = user
        return user
    }
    override suspend fun login(email: String, password: String): User? =
        users[email]?.takeIf { it.second == password }?.first?.also { currentUser.value = it }
    override suspend fun logout() {
        currentUser.value = null
    }
}

internal class RecordingAnalytics : AnalyticsTracker {
    val screens = mutableListOf<String>()
    override fun logScreenView(screenName: String) {
        screens += screenName
    }
    override fun logEvent(name: String, params: Map<String, String>) = Unit
}
