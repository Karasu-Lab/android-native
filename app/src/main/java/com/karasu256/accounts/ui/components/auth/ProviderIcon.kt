package com.karasu256.accounts.ui.components.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.karasu256.theme.isAppInDarkTheme

@Composable
fun ProviderGlyph(provider: ProviderButtonStyle, size: Dp, modifier: Modifier = Modifier) {
    val foreground = provider.foreground.resolve(isAppInDarkTheme())
    AsyncImage(
        model = provider.iconUrl,
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.tint(foreground),
    )
}

@Composable
fun ProviderIcon(provider: ProviderButtonStyle, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val background = provider.background.resolve(isAppInDarkTheme())
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        ProviderGlyph(provider = provider, size = size * 0.6f)
    }
}
