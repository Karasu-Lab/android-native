package com.karasu256.karasulab.components.pages.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.karasu256.karasulab.R
import com.karasu256.karasulab.components.ui.theme.preloadAppFonts
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    fadeDurationMs: Int = 500,
    staggerMs: Long = 300L,
) {
    val karasuAlpha = remember { Animatable(0f) }
    val labAlpha = remember { Animatable(0f) }
    val fontFamilyResolver = LocalFontFamilyResolver.current
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { karasuAlpha.animateTo(1f, tween(fadeDurationMs)) }
            launch {
                delay(staggerMs)
                labAlpha.animateTo(1f, tween(fadeDurationMs))
            }
            launch { fontFamilyResolver.preloadAppFonts() }
        }
        coroutineScope {
            launch { labAlpha.animateTo(0f, tween(fadeDurationMs)) }
            launch {
                delay(staggerMs)
                karasuAlpha.animateTo(0f, tween(fadeDurationMs))
            }
        }
        currentOnFinished()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.splash_karasu),
            modifier = Modifier.graphicsLayer { alpha = karasuAlpha.value },
            style = MaterialTheme.typography.displayMedium.copy(fontFamily = FontFamily.Default),
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.splash_lab),
            modifier = Modifier.graphicsLayer { alpha = labAlpha.value },
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Default),
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
