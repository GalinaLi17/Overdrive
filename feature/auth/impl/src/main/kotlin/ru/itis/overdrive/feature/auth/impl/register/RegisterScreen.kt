package ru.itis.overdrive.feature.auth.impl.register

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.itis.overdrive.core.designsystem.theme.OverdriveTheme
import ru.itis.overdrive.core.domain.model.AuthFailure
import ru.itis.overdrive.feature.auth.impl.R
import ru.itis.overdrive.feature.auth.impl.common.AuthField
import ru.itis.overdrive.feature.auth.impl.common.AuthFormLayout
import ru.itis.overdrive.feature.auth.impl.common.AuthTextField
import ru.itis.overdrive.feature.auth.impl.common.field
import ru.itis.overdrive.feature.auth.impl.common.messageRes

@Composable
internal fun RegisterScreen(
    onBackToLogin: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RegisterContent(state = state, onIntent = viewModel::onIntent, onBackToLogin = onBackToLogin)
}

@Composable
internal fun RegisterContent(
    state: RegisterState,
    onIntent: (RegisterIntent) -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorField = state.error?.field()
    AuthFormLayout(
        title = stringResource(R.string.auth_register_title),
        subtitle = stringResource(R.string.auth_register_subtitle),
        modifier = modifier,
    ) {
        AuthTextField(
            value = state.name,
            onValueChange = { onIntent(RegisterIntent.NameChanged(it)) },
            label = stringResource(R.string.auth_name),
            isError = errorField == AuthField.NAME,
        )
        AuthTextField(
            value = state.email,
            onValueChange = { onIntent(RegisterIntent.EmailChanged(it)) },
            label = stringResource(R.string.auth_email),
            isError = errorField == AuthField.EMAIL,
            keyboardType = KeyboardType.Email,
        )
        AuthTextField(
            value = state.password,
            onValueChange = { onIntent(RegisterIntent.PasswordChanged(it)) },
            label = stringResource(R.string.auth_password_hint),
            isError = errorField == AuthField.PASSWORD,
            keyboardType = KeyboardType.Password,
            isPassword = true,
        )
        AuthTextField(
            value = state.repeatPassword,
            onValueChange = { onIntent(RegisterIntent.RepeatPasswordChanged(it)) },
            label = stringResource(R.string.auth_repeat_password),
            isError = errorField == AuthField.REPEAT_PASSWORD,
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            isPassword = true,
        )
        if (state.error != null) {
            Text(
                text = stringResource(state.error.messageRes()),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Button(
            onClick = { onIntent(RegisterIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.auth_register_button))
            }
        }
        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_go_to_login))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterContentPreview() {
    OverdriveTheme {
        RegisterContent(
            state = RegisterState(name = "Галина", error = AuthFailure.PASSWORDS_DO_NOT_MATCH),
            onIntent = {},
            onBackToLogin = {},
        )
    }
}
