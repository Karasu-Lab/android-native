package com.karasu256.theme

import androidx.compose.ui.graphics.Color
import javax.inject.Inject

class LiquidGlassTheme @Inject constructor(widgets: LiquidGlassWidgets) : AbstractTheme(widgets) {
    override fun light(): ThemeColors =
        themeColors(isDark = false, colorScheme = lightScheme, sheetScrim = Color.Transparent)

    override fun dark(): ThemeColors = light()
}
