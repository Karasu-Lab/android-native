package com.karasu256.accounts.pages.settings

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karasu256.accounts.ui.components.layout.SettingsScaffold
import com.karasu256.karasulab.R
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Composable
fun AccountScaffold(
    title: String,
    navigator: DestinationsNavigator,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    verification: EmailVerificationViewModel = hiltViewModel(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val active by verification.activeAccount.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(verification, snackbarHostState, context) {
        verification.messages.collect { message ->
            snackbarHostState.showSnackbar(
                context.getString(message.id, *message.args.toTypedArray()),
            )
        }
    }

    SettingsScaffold(
        title = title,
        onBack = { navigator.popBackStack() },
        modifier = modifier,
        loading = loading,
        snackbarHostState = snackbarHostState,
    ) {
        if (active?.emailVerified == false) {
            EmailVerificationBanner(onSend = verification::resendVerification)
        }
        content()
    }
}

@Composable
private fun EmailVerificationBanner(onSend: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.email_unverified_banner),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            TextButton(onClick = onSend) { Text(stringResource(R.string.email_unverified_send)) }
        }
    }
}
