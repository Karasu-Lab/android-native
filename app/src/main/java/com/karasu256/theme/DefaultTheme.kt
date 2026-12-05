package com.karasu256.theme

object DefaultTheme : AbstractTheme() {
    override fun light(): ThemeColors = themeColors(isDark = false, colorScheme = lightScheme)

    override fun dark(): ThemeColors = themeColors(isDark = true, colorScheme = darkScheme)
}
