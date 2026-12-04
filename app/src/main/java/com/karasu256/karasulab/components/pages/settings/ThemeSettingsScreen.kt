package com.karasu256.karasulab.components.pages.settings

import androidx.compose.foundation.selection.toggleable
import com.karasu256.karasulab.components.ui.button.AppSwitch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.karasu256.karasulab.R
import com.karasu256.karasulab.components.ui.layout.SettingsScaffold
import com.karasu256.karasulab.components.ui.settings.SettingsGroup
import com.karasu256.karasulab.components.ui.settings.SettingsItem
import com.karasu256.karasulab.theme.ContainerStyle
import com.karasu256.karasulab.theme.LocalContainerStyle
import com.karasu256.karasulab.theme.ThemePreferences
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ThemeSettingsViewModel @Inject constructor(private val preferences: ThemePreferences) : ViewModel() {
    fun select(style: ContainerStyle) = preferences.select(style)
}

@Destination<RootGraph>
@Composable
fun ThemeSettingsScreen(navigator: DestinationsNavigator, viewModel: ThemeSettingsViewModel = hiltViewModel()) {
    val selected = LocalContainerStyle.current
    SettingsScaffold(title = stringResource(R.string.settings_theme), navigator = navigator) {
        SettingsGroup {
            ContainerStyle.entries.forEach { style ->
                item {
                    val checked = selected == style
                    SettingsItem(
                        title = stringResource(when (style) {
                            ContainerStyle.MaterialDesign -> R.string.theme_material_design
                            ContainerStyle.Redesigned -> R.string.theme_redesigned
                            ContainerStyle.LiquidGlass -> R.string.theme_liquid_glass
                        }),
                        modifier = Modifier.toggleable(value = checked, role = Role.Switch) { enabled ->
                            if (enabled) viewModel.select(style)
                        },
                        trailing = { AppSwitch(checked = checked, onCheckedChange = null) },
                    )
                }
            }
        }
    }
}
