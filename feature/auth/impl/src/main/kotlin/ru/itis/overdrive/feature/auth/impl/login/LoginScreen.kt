package ru.itis.overdrive.feature.auth.impl.login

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
internal fun LoginScreen(
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginContent(state = state, onIntent = viewModel::onIntent, onRegisterClick = onRegisterClick)
}

@Composable
internal fun LoginContent(
    state: LoginState,
    onIntent: (LoginIntent) -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val errorField = state.error?.field()
    AuthFormLayout(
        title = stringResource(R.string.auth_app_title),
        subtitle = stringResource(R.string.auth_login_subtitle),
        modifier = modifier,
    ) {
        AuthTextField(
            value = state.email,
            onValueChange = { onIntent(LoginIntent.EmailChanged(it)) },
            label = stringResource(R.string.auth_email),
            isError = errorField == AuthField.EMAIL,
            keyboardType = KeyboardType.Email,
        )
        AuthTextField(
            value = state.password,
            onValueChange = { onIntent(LoginIntent.PasswordChanged(it)) },
            label = stringResource(R.string.auth_password),
            isError = errorField == AuthField.PASSWORD,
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
            onClick = { onIntent(LoginIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.auth_login_button))
            }
        }
        TextButton(onClick = onRegisterClick, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.auth_go_to_register))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginContentPreview() {
    OverdriveTheme {
        LoginContent(
            state = LoginState(email = "galina@mail.ru", error = AuthFailure.WRONG_CREDENTIALS),
            onIntent = {},
            onRegisterClick = {},
        )
    }
}
