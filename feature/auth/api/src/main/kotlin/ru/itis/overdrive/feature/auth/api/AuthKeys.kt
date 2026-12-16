package ru.itis.overdrive.feature.auth.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Экран входа. С него начинается приложение, если пользователь не вошёл. */
@Serializable
data object LoginKey : NavKey

/** Экран регистрации. */
@Serializable
data object RegisterKey : NavKey

/** Экраны авторизации: на них не показываем нижнюю панель. */
val AuthKeys: Set<NavKey> = setOf(LoginKey, RegisterKey)
