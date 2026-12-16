package ru.itis.overdrive.feature.auth.api

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object LoginKey : NavKey

@Serializable
data object RegisterKey : NavKey

// на этих экранах нижнюю панель не показываем
val AuthKeys: Set<NavKey> = setOf(LoginKey, RegisterKey)
