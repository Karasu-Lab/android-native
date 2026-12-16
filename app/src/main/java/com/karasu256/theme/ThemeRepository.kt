package com.karasu256.theme

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeRepository
@Inject
constructor(
    private val preferences: ThemePreferences,
    private val themes: Map<ContainerStyle, @JvmSuppressWildcards AbstractTheme>,
) {
    val styles = ContainerStyle.entries.filter { it in themes }
    val style = preferences.style

    fun themeFor(style: ContainerStyle): AbstractTheme = themes.getValue(style)

    fun select(style: ContainerStyle) {
        require(style in themes)
        preferences.select(style)
    }
}
