package ru.itis.overdrive.core.domain.model

/** Пользователь приложения (хранится только локально, в Room). */
data class User(
    val id: Long,
    val name: String,
    val email: String,
)
