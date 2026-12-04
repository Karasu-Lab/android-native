package com.karasu256.karasulab.components.pages.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.karasu256.karasulab.theme.iconTint
import com.karasu256.karasulab.theme.sheetScrimColor
import com.karasu256.karasulab.components.ui.settings.OverlayBlurEffect
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karasu256.karasulab.R
import com.karasu256.karasulab.components.ui.avatar.MinecraftAvatar
import com.karasu256.karasulab.components.ui.avatar.UserAvatar
import com.karasu256.karasulab.components.ui.dialog.TextInputDialog
import com.karasu256.karasulab.components.ui.layout.SettingsScaffold
import com.karasu256.karasulab.components.ui.settings.SettingsGroup
import com.karasu256.karasulab.components.ui.settings.SettingsItem
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>
@Composable
fun ProfileScreen(
    navigator: DestinationsNavigator,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val account by viewModel.account.collectAsStateWithLifecycle()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val message = state.message?.resolve()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(viewModel::uploadIcon)
    }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.messageShown()
        }
    }

    SettingsScaffold(
        title = stringResource(R.string.profile_title),
        navigator = navigator,
        loading = state.iconBusy,
        snackbarHostState = snackbarHostState,
    ) {
        account?.let { current ->
            SettingsGroup {
                item {
                    SettingsItem(
                        title = stringResource(R.string.profile_icon),
                        description = stringResource(R.string.profile_change_icon),
                        leading = { UserAvatar(id = current.id, label = current.displayName, imageUrl = current.image, size = 48.dp) },
                        onClick = viewModel::openIconSheet,
                        enabled = !state.iconBusy,
                    )
                }
                item {
                    SettingsItem(
                        title = stringResource(R.string.profile_display_name),
                        description = current.name.orEmpty(),
                        onClick = viewModel::openNameDialog,
                    )
                }
            }
            if (state.nameDialogOpen) {
                TextInputDialog(
                    title = stringResource(R.string.profile_edit_display_name),
                    label = stringResource(R.string.profile_display_name),
                    initialValue = current.name.orEmpty(),
                    confirmLabel = stringResource(R.string.action_save),
                    onConfirm = viewModel::saveName,
                    onDismiss = viewModel::closeNameDialog,
                    busy = state.savingName,
                    error = state.nameError?.resolve(),
                )
            }
            if (state.iconSheetOpen) {
                ModalBottomSheet(onDismissRequest = viewModel::closeIconSheet, scrimColor = sheetScrimColor()) {
                    OverlayBlurEffect()
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        SettingsItem(
                            title = stringResource(R.string.profile_upload_icon),
                            modifier = Modifier.clickable {
                                viewModel.closeIconSheet()
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            leading = { Icon(Icons.Filled.PhotoLibrary, contentDescription = null) },

                        )
                        state.providerIcons.forEach { option ->
                            SettingsItem(
                                title = option.accountName ?: option.provider.label,
                                description = option.provider.label,
                                modifier = Modifier.clickable { viewModel.useProviderIcon(option) },
                                leading = {
                                    if (option.provider.id == "minecraft") {
                                        MinecraftAvatar(textureUrl = option.iconUrl)
                                    } else {
                                        UserAvatar(id = option.provider.id, label = option.provider.label, imageUrl = option.iconUrl)
                                    }
                                },

                            )
                        }
                        if (current.image != null) {
                            SettingsItem(
                                title = stringResource(R.string.profile_delete_icon),
                                destructive = true,
                                modifier = Modifier.clickable(onClick = viewModel::deleteIcon),
                                leading = {
                                    Icon(Icons.Filled.Delete, contentDescription = null, tint = iconTint(MaterialTheme.colorScheme.error))
                                },

                            )
                        }
                    }
                }
            }
        }
    }
}
