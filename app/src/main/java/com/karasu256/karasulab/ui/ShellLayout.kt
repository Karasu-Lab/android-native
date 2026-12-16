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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.pages.settings.AccountScaffold
import com.karasu256.accounts.pages.settings.AppSettingsContent
import com.karasu256.accounts.ui.components.settings.AppBackdrop
import com.karasu256.karasulab.R
import com.karasu256.theme.AppTheme
import com.karasu256.theme.ThemeRepository
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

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
    var settings by rememberSaveable { mutableStateOf(false) }
    val homeTitle = stringResource(R.string.home_title)
    val settingsTitle = stringResource(R.string.app_settings_title)
    BackHandler(enabled = settings) { settings = false }

    Column(Modifier.fillMaxSize()) {
        AccountScaffold(
            title = if (settings) settingsTitle else homeTitle,
            navigator = navigator,
            modifier = Modifier.weight(1f).consumeWindowInsets(WindowInsets.navigationBars),
            shell = true,
        ) {
            if (settings) AppSettingsContent(navigator)
        }
        ShellNavigationBar(settings, onSelect = { settings = it })
    }
}

@Composable
private fun ShellNavigationBar(settings: Boolean, onSelect: (Boolean) -> Unit) {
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
