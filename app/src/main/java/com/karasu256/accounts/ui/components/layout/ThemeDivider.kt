package com.karasu256.accounts.ui.components.layout

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.karasu256.theme.LocalThemeWidgets

@Composable
fun ThemeDivider(modifier: Modifier = Modifier) {
    LocalThemeWidgets.current.Divider(modifier)
}
