package com.karasu256.accounts.ui.components.layout

import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.LocalContainerStyle

@Composable
fun ThemeDivider(modifier: Modifier = Modifier) {
    if (LocalContainerStyle.current != ContainerStyle.LiquidGlass) {
        HorizontalDivider(modifier)
    }
}
