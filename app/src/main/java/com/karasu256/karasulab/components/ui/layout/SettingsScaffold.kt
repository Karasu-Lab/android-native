package com.karasu256.karasulab.components.ui.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import com.karasu256.karasulab.theme.glassBackgroundBlur
import com.karasu256.karasulab.theme.glassScrimBlur
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import com.karasu256.karasulab.R
import com.karasu256.karasulab.components.pages.settings.AccountMenuBusy
import com.karasu256.karasulab.components.pages.settings.AccountMenuViewModel
import com.karasu256.karasulab.components.pages.settings.AccountSheet
import com.karasu256.karasulab.components.pages.settings.AddAccountDialog
import com.karasu256.karasulab.components.pages.settings.SignOutDialog
import com.karasu256.karasulab.components.ui.avatar.UserAvatar
import com.karasu256.karasulab.components.ui.state.BusyBar
import com.karasu256.karasulab.components.ui.state.LoadingView
import com.karasu256.karasulab.theme.ContainerStyle
import com.karasu256.karasulab.theme.LocalContainerStyle
import com.karasu256.karasulab.components.ui.settings.glassGradient
import androidx.compose.ui.graphics.Color
import com.ramcosta.composedestinations.generated.NavGraphs
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SignInScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Composable
fun SettingsScaffold(
    title: String,
    navigator: DestinationsNavigator,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    menuViewModel: AccountMenuViewModel = hiltViewModel(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val entry = LocalViewModelStoreOwner.current as? NavBackStackEntry
    val showBack = entry?.destination?.route != SettingsScreenDestination.route
    val menu by menuViewModel.uiState.collectAsStateWithLifecycle()
    val accounts by menuViewModel.accounts.collectAsStateWithLifecycle()
    val active by menuViewModel.activeAccount.collectAsStateWithLifecycle()
    var sheetOpen by rememberSaveable { mutableStateOf(false) }
    var addDialogOpen by rememberSaveable { mutableStateOf(false) }
    val message = menu.message?.resolve()

    LaunchedEffect(menuViewModel) {
        menuViewModel.switched.collect {
            sheetOpen = false
            navigator.navigate(SettingsScreenDestination) { popUpTo(NavGraphs.root) { inclusive = true } }
        }
    }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            menuViewModel.messageShown()
        }
    }

    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    val screen = rememberGraphicsLayer()
    var screenOrigin by remember { mutableStateOf(Offset.Zero) }
    var snapshot by remember { mutableStateOf<BackdropSnapshot?>(null) }
    LaunchedEffect(glass, sheetOpen) {
        snapshot = if (glass && sheetOpen) {
            withFrameNanos { }
            BackdropSnapshot(screen.toImageBitmap(), screenOrigin)
        } else {
            null
        }
    }
    val screenBlur = when {
        !glass -> Modifier
        menu.signOutDialogOpen -> Modifier.blur(glassBackgroundBlur)
        sheetOpen -> Modifier.blur(glassScrimBlur)
        else -> Modifier
    }
    Scaffold(
        containerColor = if (glass) Color.Transparent else MaterialTheme.colorScheme.background,
        modifier = modifier
            .then(screenBlur)
            .onGloballyPositioned { screenOrigin = it.positionOnScreen() }
            .drawWithContent {
                screen.record {
                    if (glass) drawRect(glassGradient)
                    this@drawWithContent.drawContent()
                }
                drawLayer(screen)
            },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val headerTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 64.dp
        val backdrop = rememberGraphicsLayer()
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().drawWithContent {
                backdrop.record {
                    if (glass) drawRect(glassGradient)
                    this@drawWithContent.drawContent()
                }
                drawLayer(backdrop)
            }.padding(bottom = padding.calculateBottomPadding())) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .padding(horizontal = if (glass) 16.dp else 0.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(top = headerTop + 8.dp, bottom = 8.dp),
                    ) {
                        active?.takeIf { !it.emailVerified }?.let {
                            EmailVerificationBanner(onSend = menuViewModel::resendVerification)
                        }
                        content()
                    }
                }
                BusyBar(active = loading, modifier = Modifier.align(Alignment.TopCenter).padding(top = headerTop))
                when (menu.busy) {
                    AccountMenuBusy.SigningOut -> BusyOverlay(stringResource(R.string.settings_signing_out))
                    AccountMenuBusy.Switching -> BusyOverlay(stringResource(R.string.account_switching))
                    AccountMenuBusy.None -> Unit
                }
            }
            Header(
                title = title,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                navigationIcon = {
                    if (showBack) {
                        IconButton(onClick = { navigator.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                        }
                    }
                },
                actions = {
                    if (!showBack) active?.let { account ->
                        IconButton(onClick = { sheetOpen = true }) {
                            UserAvatar(
                                id = account.id,
                                label = account.displayName,
                                imageUrl = account.image,
                                size = 32.dp,
                            )
                        }
                    }
                },
            )
        }
    }

    if (sheetOpen) {
        AccountSheet(
            accounts = accounts,
            backdrop = snapshot,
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
                navigator.navigate(SignInScreenDestination(addAccount = true, switchToNewAccount = switchToNew))
            },
            onDismiss = { addDialogOpen = false },
        )
    }
}

@Composable
private fun BusyOverlay(message: String) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)) {
        LoadingView(message = message)
    }
}

@Composable
private fun EmailVerificationBanner(onSend: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.tertiaryContainer) {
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
