package com.karasu256.accounts.pages.providers

import com.karasu256.accounts.data.OAuthProvider
import com.karasu256.accounts.ui.components.auth.ProviderButtonColor
import com.karasu256.accounts.ui.components.auth.ProviderButtonStyle

fun OAuthProvider.toButtonStyle(): ProviderButtonStyle =
    ProviderButtonStyle(
        id = id,
        label = label,
        iconUrl = iconUrl,
        background =
            ProviderButtonColor(default = backgroundColor.default, dark = backgroundColor.dark),
        foreground =
            ProviderButtonColor(default = foregroundColor.default, dark = foregroundColor.dark),
    )
