package com.karasu256.accounts.ui.components.auth

import androidx.compose.ui.graphics.Color
import com.karasu256.utils.ColorUtils

data class ProviderButtonColor(
    val default: String,
    val dark: String,
) {
    fun resolve(isDark: Boolean): Color =
        ColorUtils.parseOrNull(if (isDark) dark else default)?.let { Color(it) }
            ?: Color.Unspecified
}

data class ProviderButtonStyle(
    val id: String,
    val label: String,
    val iconUrl: String,
    val background: ProviderButtonColor,
    val foreground: ProviderButtonColor,
)
