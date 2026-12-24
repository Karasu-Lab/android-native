package com.karasu256.accounts.pages.sessions

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karasu256.accounts.data.ActiveSession
import com.karasu256.accounts.data.SessionApplication
import com.karasu256.accounts.data.SessionPlatform
import com.karasu256.accounts.pages.settings.AccountScaffold
import com.karasu256.accounts.ui.components.button.RoundIconButton
import com.karasu256.accounts.ui.components.dialog.ConfirmDialog
import com.karasu256.accounts.ui.components.settings.IconTile
import com.karasu256.accounts.ui.components.settings.SettingsGroup
import com.karasu256.accounts.ui.components.settings.SettingsItem
import com.karasu256.accounts.ui.components.settings.Tone
import com.karasu256.accounts.ui.components.state.EmptyText
import com.karasu256.accounts.ui.components.state.ErrorRetry
import com.karasu256.karasulab.R
import com.karasu256.utils.DateTimeUtils
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Destination<RootGraph>
@Composable
fun ActiveSessionsScreen(
    navigator: DestinationsNavigator,
    viewModel: ActiveSessionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val message = state.message?.resolve()

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    AccountScaffold(
        title = stringResource(R.string.active_sessions_title),
        navigator = navigator,
        loading = state.loading,
        snackbarHostState = snackbarHostState,
    ) {
        when {
            state.loadFailed ->
                ErrorRetry(message = stringResource(R.string.load_error), onRetry = viewModel::load)
            !state.loading && state.sessions.isEmpty() ->
                EmptyText(stringResource(R.string.active_sessions_empty))
            else ->
                SettingsGroup {
                    state.sessions.forEach { session ->
                        item {
                            SessionItem(
                                session = session,
                                revoking = session.id in state.revokingIds,
                                onRevoke = { viewModel.askRevoke(session) },
                            )
                        }
                    }
                }
        }

        if (state.pendingRevoke != null) {
            ConfirmDialog(
                title = stringResource(R.string.active_sessions_revoke_title),
                description = stringResource(R.string.active_sessions_revoke_description),
                confirmLabel = stringResource(R.string.active_sessions_revoke),
                onConfirm = viewModel::revoke,
                onDismiss = viewModel::cancelRevoke,
            )
        }
    }
}

@Composable
private fun SessionItem(session: ActiveSession, revoking: Boolean, onRevoke: () -> Unit) {
    val platform = session.client.platform
    val title =
        listOfNotNull(
                platform?.let { stringResource(it.labelRes()) },
                session.client.application?.let { stringResource(it.labelRes()) },
            )
            .joinToString(" • ")
            .ifEmpty { stringResource(R.string.active_sessions_unknown_device) }
    val details =
        listOfNotNull(
                "${stringResource(R.string.active_sessions_created_at)}: ${DateTimeUtils.formatDateTime(session.createdAt)}",
                session.ipAddress?.takeIf { it.isNotBlank() },
                stringResource(R.string.active_sessions_current).takeIf { session.current },
            )
            .joinToString(" • ")
    SettingsItem(
        title = title,
        description = details,
        leading = {
            val icon =
                when (platform) {
                    SessionPlatform.Android -> Icons.Filled.PhoneAndroid
                    SessionPlatform.Ios -> Icons.Filled.PhoneIphone
                    else -> Icons.Filled.Computer
                }
            IconTile(icon, if (session.current) Tone.Primary else Tone.Neutral)
        },
        trailing = {
            RoundIconButton(onClick = onRevoke, enabled = !session.current && !revoking) {
                if (revoking) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        Icons.Filled.LinkOff,
                        contentDescription = stringResource(R.string.active_sessions_revoke),
                    )
                }
            }
        },
    )
}

private fun SessionPlatform.labelRes(): Int =
    when (this) {
        SessionPlatform.Android -> R.string.session_platform_android
        SessionPlatform.Ios -> R.string.session_platform_ios
        SessionPlatform.Windows -> R.string.session_platform_windows
        SessionPlatform.Macos -> R.string.session_platform_macos
        SessionPlatform.Linux -> R.string.session_platform_linux
    }

private fun SessionApplication.labelRes(): Int =
    when (this) {
        SessionApplication.KarasuLab -> R.string.session_application_karasulab
        SessionApplication.Edge -> R.string.session_application_edge
        SessionApplication.Firefox -> R.string.session_application_firefox
        SessionApplication.Chrome -> R.string.session_application_chrome
        SessionApplication.Safari -> R.string.session_application_safari
    }
