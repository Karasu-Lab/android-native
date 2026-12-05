package com.karasu256.theme

import androidx.compose.ui.graphics.Color

object LiquidGlassTheme : AbstractTheme() {
    override fun light(): ThemeColors =
        themeColors(isDark = false, colorScheme = lightScheme, sheetScrim = Color.Transparent)

    override fun dark(): ThemeColors = light()
}
