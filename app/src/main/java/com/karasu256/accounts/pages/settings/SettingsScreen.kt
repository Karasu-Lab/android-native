package com.karasu256.accounts.pages.settings

import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karasu256.accounts.ui.components.avatar.UserAvatar
import com.karasu256.accounts.ui.components.layout.ThemeDivider
import com.karasu256.accounts.ui.components.settings.IconTile
import com.karasu256.accounts.ui.components.settings.SectionHeader
import com.karasu256.accounts.ui.components.settings.SettingsGroup
import com.karasu256.accounts.ui.components.settings.SettingsItem
import com.karasu256.accounts.ui.components.settings.SettingsItemSkeleton
import com.karasu256.karasulab.BuildConfig
import com.karasu256.karasulab.R
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ActiveSessionsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AuthorizedAppsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DebugScreenDestination
import com.ramcosta.composedestinations.generated.destinations.LicensesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.LinkedAccountsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ProfileScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SecurityScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ThemeSettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.Direction

@Destination<RootGraph>
@Composable
fun SettingsScreen(
    navigator: DestinationsNavigator,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val accounts by LocalAccountMenu.current.accounts.collectAsStateWithLifecycle()
    val account = accounts?.firstOrNull { it.isActive }
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    AccountScaffold(
        title = stringResource(R.string.settings_title),
        navigator = navigator,
        loading = loading,
    ) {
        if (accounts == null) {
            SettingsGroup { item { SettingsItemSkeleton() } }
            ThemeDivider()
        }
        account?.let { current ->
            SettingsGroup {
                item {
                    SettingsItem(
                        title = current.displayName,
                        descriptionContent = {
                            Text(
                                current.email,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leading = {
                            UserAvatar(
                                id = current.id,
                                label = current.displayName,
                                imageUrl = current.image,
                            )
                        },
                        chevron = true,
                        onClick = { navigator.navigate(ProfileScreenDestination) },
                    )
                }
            }
            ThemeDivider()
        }
        SectionHeader(stringResource(R.string.settings_section_general))
        SettingsGroup {
            item {
                SettingsItem(
                    title = stringResource(R.string.settings_connections),
                    leading = { IconTile(Icons.Filled.Link) },
                    chevron = true,
                    onClick = { navigator.navigate(LinkedAccountsScreenDestination) },
                )
            }
            item {
                SettingsItem(
                    title = stringResource(R.string.settings_authorized_apps),
                    leading = { IconTile(Icons.Filled.Apps) },
                    chevron = true,
                    onClick = { navigator.navigate(AuthorizedAppsScreenDestination) },
                )
            }
        }
        SectionHeader(stringResource(R.string.settings_security))
        SettingsGroup {
            item {
                SettingsItem(
                    title = stringResource(R.string.settings_security),
                    leading = { IconTile(Icons.Filled.Security) },
                    chevron = true,
                    onClick = { navigator.navigate(SecurityScreenDestination) },
                )
            }
            item {
                SettingsItem(
                    title = stringResource(R.string.settings_active_sessions),
                    leading = { IconTile(Icons.Filled.Devices) },
                    chevron = true,
                    onClick = { navigator.navigate(ActiveSessionsScreenDestination) },
                )
            }
        }
    }
}

@Composable
fun AppSettingsContent(
    onNavigate: (Direction) -> Unit,
    viewModel: AppSettingsViewModel = hiltViewModel(),
) {
    val developerOptionsEnabled by viewModel.developerOptionsEnabled.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.toast.collect { text ->
            Toast.makeText(
                    context,
                    context.getString(text.id, *text.args.toTypedArray()),
                    Toast.LENGTH_SHORT,
                )
                .show()
        }
    }

    SectionHeader(stringResource(R.string.settings_section_general))
    SettingsGroup {
        item {
            SettingsItem(
                title = stringResource(R.string.settings_theme),
                leading = { IconTile(Icons.Filled.Palette) },
                chevron = true,
                onClick = { onNavigate(ThemeSettingsScreenDestination) },
            )
        }
    }
    SectionHeader(stringResource(R.string.settings_section_other))
    SettingsGroup {
        item {
            SettingsItem(
                title = stringResource(R.string.settings_licenses),
                leading = { IconTile(Icons.Filled.Description) },
                chevron = true,
                onClick = { onNavigate(LicensesScreenDestination) },
            )
        }
        if (developerOptionsEnabled) {
            item {
                SettingsItem(
                    title = stringResource(R.string.settings_developer_options),
                    description = stringResource(R.string.settings_developer_options_description),
                    leading = { IconTile(Icons.Filled.Code) },
                    chevron = true,
                    onClick = { onNavigate(DebugScreenDestination) },
                )
            }
        }
    }
    SectionHeader(stringResource(R.string.settings_section_build_info))
    SettingsGroup {
        item {
            SettingsItem(
                title = stringResource(R.string.settings_client_version),
                description = BuildConfig.VERSION_NAME,
                leading = { IconTile(Icons.Filled.Info) },
                onClick = viewModel::onVersionTapped,
            )
        }
        item {
            SettingsItem(
                title = stringResource(R.string.settings_release_channel),
                description =
                    stringResource(
                        when (BuildConfig.RELEASE_CHANNEL) {
                            "open-beta" -> R.string.settings_release_channel_open_beta
                            "closed-beta" -> R.string.settings_release_channel_closed_beta
                            "internal-test" -> R.string.settings_release_channel_internal_test
                            else -> R.string.settings_release_channel_production
                        },
                    ),
                leading = { IconTile(Icons.Filled.Update) },
            )
        }
        item {
            SettingsItem(
                title = stringResource(R.string.settings_build_type),
                description =
                    BuildConfig.FLAVOR + BuildConfig.BUILD_TYPE.replaceFirstChar { it.uppercase() },
                leading = { IconTile(Icons.Filled.Build) },
            )
        }
    }
}
