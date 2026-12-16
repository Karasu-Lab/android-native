package com.karasu256.karasulab.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.karasu256.accounts.pages.settings.AccountMenuBusy
import com.karasu256.accounts.pages.settings.AccountMenuViewModel
import com.karasu256.accounts.pages.settings.AccountSheet
import com.karasu256.accounts.pages.settings.AddAccountDialog
import com.karasu256.accounts.pages.settings.AppSettingsContent
import com.karasu256.accounts.pages.settings.SignOutDialog
import com.karasu256.accounts.ui.components.avatar.UserAvatar
import com.karasu256.accounts.ui.components.dialog.AppDialogSurface
import com.karasu256.accounts.ui.components.layout.SettingsScaffold
import com.karasu256.accounts.ui.components.settings.AppBackdrop
import com.karasu256.accounts.ui.components.settings.SkeletonBar
import com.karasu256.accounts.ui.components.state.LoadingView
import com.karasu256.karasulab.R
import com.karasu256.theme.AppTheme
import com.karasu256.theme.LocalThemeWidgets
import com.karasu256.theme.ThemeRepository
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SignInScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.Direction

@Composable
fun AppSurface(repository: ThemeRepository, content: @Composable () -> Unit) {
    AppTheme(repository) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AppBackdrop { content() }
        }
    }
}

@Destination<RootGraph>(start = true)
@Composable
fun ShellLayout(navigator: DestinationsNavigator) {
    val navigation = LocalShellNavigation.current
    BackHandler(enabled = navigation.settings) { navigation.onSelect(false) }
    if (!navigation.listOutsideNavHost) {
        ShellList(onNavigate = { navigator.navigate(it) })
    }
}

@Composable
internal fun ShellList(
    onNavigate: (Direction) -> Unit,
    menuViewModel: AccountMenuViewModel = hiltViewModel(),
) {
    val menu by menuViewModel.uiState.collectAsStateWithLifecycle()
    val accounts by menuViewModel.accounts.collectAsStateWithLifecycle()
    val active = accounts?.firstOrNull { it.isActive }
    val snackbarHostState = remember { SnackbarHostState() }
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    var addDialogOpen by rememberSaveable { mutableStateOf(false) }
    val message = menu.message?.resolve()

    LaunchedEffect(menuViewModel) {
        menuViewModel.switched.collect {
            sheetOpen = false
        }
    }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            menuViewModel.messageShown()
        }
    }

    val navigation = LocalShellNavigation.current
    val settings = navigation.settings
    val homeTitle = stringResource(R.string.home_title)
    val settingsTitle = stringResource(R.string.app_settings_title)

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            SettingsScaffold(
                title = if (settings) settingsTitle else homeTitle,
                onBack = null,
                snackbarHostState = snackbarHostState,
                modifier = Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars),
                actions = {
                    val account = active
                    val label =
                        stringResource(
                            if (accounts?.isEmpty() == true) R.string.sign_in
                            else R.string.account_menu,
                        )
                    IconButton(
                        modifier = Modifier.semantics { contentDescription = label },
                        enabled = accounts != null && menu.busy == AccountMenuBusy.None,
                        onClick = {
                            if (accounts?.isEmpty() == true) onNavigate(SignInScreenDestination())
                            else sheetOpen = true
                        },
                    ) {
                        if (accounts == null) {
                            SkeletonBar(
                                width = 32.dp,
                                height = 32.dp,
                                modifier = Modifier.clip(CircleShape),
                            )
                        } else if (account == null) {
                            Icon(Icons.Filled.AccountCircle, contentDescription = null)
                        } else {
                            UserAvatar(
                                id = account.id,
                                label = account.displayName,
                                imageUrl = account.image,
                                size = 32.dp,
                            )
                        }
                    }
                },
            ) {
                if (settings) AppSettingsContent(onNavigate) else HomeScreen()
            }
            if (!navigation.listOutsideNavHost) ShellNavigationBar(settings, navigation.onSelect)
        }
        when (menu.busy) {
            AccountMenuBusy.SigningOut -> BusyOverlay(stringResource(R.string.settings_signing_out))
            AccountMenuBusy.Switching -> BusyOverlay(stringResource(R.string.account_switching))
            AccountMenuBusy.None -> Unit
        }
    }
    if (sheetOpen && !accounts.isNullOrEmpty()) {
        AccountSheet(
            accounts = accounts.orEmpty(),
            onManage = {
                sheetOpen = false
                onNavigate(SettingsScreenDestination)
            },
            onSwitch = menuViewModel::switchTo,
            onAddAccount = {
                sheetOpen = false
                addDialogOpen = true
            },
            onSignOut = {
                sheetOpen = false
                menuViewModel.requestSignOut()
            },
            onDismiss = { sheetOpen = false },
        )
    }
    if (menu.signOutDialogOpen) {
        SignOutDialog(
            onSignOutCurrent = menuViewModel::signOut,
            onSignOutAll = menuViewModel::signOutAll,
            onDismiss = menuViewModel::dismissSignOut,
        )
    }
    if (addDialogOpen) {
        AddAccountDialog(
            onContinue = { switchToNew ->
                addDialogOpen = false
                onNavigate(
                    SignInScreenDestination(addAccount = true, switchToNewAccount = switchToNew),
                )
            },
            onDismiss = { addDialogOpen = false },
        )
    }
}

@Composable
private fun BusyOverlay(message: String) {
    if (LocalThemeWidgets.current.glass != null) {
        AppDialogSurface(onDismissRequest = {}) {
            LoadingView(modifier = Modifier.height(160.dp), message = message)
        }
        return
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
    ) {
        LoadingView(message = message)
    }
}

@Composable
internal fun ShellNavigationBar(settings: Boolean, onSelect: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val iconSize = 24.dp
    val indicatorWidth = iconSize + 24.dp
    Surface(color = colors.surfaceContainer) {
        BoxWithConstraints(Modifier.fillMaxWidth().navigationBarsPadding().height(56.dp)) {
            val center by
                animateDpAsState(
                    targetValue = maxWidth * (if (settings) 0.75f else 0.25f),
                    animationSpec = tween(durationMillis = 280, easing = EaseInOut),
                    label = "Tab indicator",
                )
            Box(
                Modifier.offset(x = center - indicatorWidth / 2)
                    .width(indicatorWidth)
                    .fillMaxHeight()
                    .background(colors.secondaryContainer),
            )
            Row(Modifier.fillMaxSize().selectableGroup()) {
                listOf(Icons.Filled.Home, Icons.Filled.Settings).forEachIndexed { index, icon ->
                    val isSettings = index == 1
                    val selected = settings == isSettings
                    Box(
                        modifier =
                            Modifier.weight(1f)
                                .fillMaxHeight()
                                .selectable(
                                    selected = selected,
                                    interactionSource = null,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelect(isSettings) },
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription =
                                stringResource(
                                    if (isSettings) R.string.app_settings_title
                                    else R.string.home_title,
                                ),
                            modifier = Modifier.size(iconSize),
                            tint =
                                if (selected) colors.onSecondaryContainer
                                else colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
