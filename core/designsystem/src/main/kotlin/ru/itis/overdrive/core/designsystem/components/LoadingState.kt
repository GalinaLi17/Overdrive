package ru.itis.overdrive.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import ru.itis.overdrive.core.designsystem.R
import ru.itis.overdrive.core.designsystem.theme.OverdriveTheme

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.designsystem_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingStatePreview() {
    OverdriveTheme { LoadingState() }
}
