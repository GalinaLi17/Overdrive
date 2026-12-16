package ru.itis.overdrive.feature.auth.impl.common

import androidx.annotation.StringRes
import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.feature.auth.impl.R

/** Текст ошибки для пользователя. */
@StringRes
internal fun AuthFailure.messageRes(): Int = when (this) {
    AuthFailure.EMPTY_NAME -> R.string.auth_error_empty_name
    AuthFailure.INVALID_EMAIL -> R.string.auth_error_invalid_email
    AuthFailure.SHORT_PASSWORD -> R.string.auth_error_short_password
    AuthFailure.PASSWORDS_DO_NOT_MATCH -> R.string.auth_error_passwords_mismatch
    AuthFailure.EMAIL_TAKEN -> R.string.auth_error_email_taken
    AuthFailure.WRONG_CREDENTIALS -> R.string.auth_error_wrong_credentials
}

/** Поле формы, к которому относится ошибка (его подсветим красным). */
internal enum class AuthField { NAME, EMAIL, PASSWORD, REPEAT_PASSWORD }

internal fun AuthFailure.field(): AuthField = when (this) {
    AuthFailure.EMPTY_NAME -> AuthField.NAME
    AuthFailure.INVALID_EMAIL, AuthFailure.EMAIL_TAKEN -> AuthField.EMAIL
    AuthFailure.SHORT_PASSWORD, AuthFailure.WRONG_CREDENTIALS -> AuthField.PASSWORD
    AuthFailure.PASSWORDS_DO_NOT_MATCH -> AuthField.REPEAT_PASSWORD
}
