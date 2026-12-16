package ru.itis.overdrive.core.domain.usecase.auth

/** Правила проверки данных для входа и регистрации. */
internal object CredentialsValidator {

    const val MIN_PASSWORD_LENGTH = 6

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isEmailValid(email: String): Boolean = EMAIL_REGEX.matches(email)

    fun isPasswordLongEnough(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH

    /** Email без пробелов по краям и в нижнем регистре — чтобы "A@B.ru" и "a@b.ru" были одним адресом. */
    fun normalizeEmail(email: String): String = email.trim().lowercase()
}
