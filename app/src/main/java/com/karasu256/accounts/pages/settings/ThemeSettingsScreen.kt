package com.karasu256.accounts.pages.settings

import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import com.karasu256.accounts.ui.components.button.AppSwitch
import com.karasu256.accounts.ui.components.settings.SettingsGroup
import com.karasu256.accounts.ui.components.settings.SettingsItem
import com.karasu256.karasulab.R
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.LocalContainerStyle
import com.karasu256.theme.ThemeRepository
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ThemeSettingsViewModel @Inject constructor(private val repository: ThemeRepository) :
    ViewModel() {
    val styles = repository.styles

    fun select(style: ContainerStyle) = repository.select(style)
}

@Destination<RootGraph>
@Composable
fun ThemeSettingsScreen(
    navigator: DestinationsNavigator,
    viewModel: ThemeSettingsViewModel = hiltViewModel(),
) {
    val selected = LocalContainerStyle.current
    AccountScaffold(title = stringResource(R.string.settings_theme), navigator = navigator) {
        SettingsGroup {
            viewModel.styles.forEach { style ->
                item {
                    val checked = selected == style
                    SettingsItem(
                        title =
                            stringResource(
                                when (style) {
                                    ContainerStyle.MaterialDesign -> R.string.theme_material_design
                                    ContainerStyle.Redesigned -> R.string.theme_redesigned
                                    ContainerStyle.LiquidGlass -> R.string.theme_liquid_glass
                                },
                            ),
                        modifier =
                            Modifier.toggleable(value = checked, role = Role.Switch) { enabled ->
                                if (enabled) viewModel.select(style)
                            },
                        trailing = { AppSwitch(checked = checked, onCheckedChange = null) },
                    )
                }
            }
        }
    }
}
