package com.karasu256.karasulab

import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.karasu256.accounts.ui.components.settings.glassGradient
import com.karasu256.theme.LocalThemeWidgets

private data class SplashBackground(val brush: Brush, val arrivalColors: List<Color>? = null)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SplashScreen(first: Boolean, ready: Boolean, drawn: Boolean, onFinished: () -> Unit) {
    val arrival = remember(first) { Animatable(if (first) 0f else 1f) }
    val exit = remember { Animatable(0f) }
    val colors = MaterialTheme.colorScheme
    val initial = colorResource(R.color.splash_background)
    val background =
        when {
            !drawn -> SplashBackground(SolidColor(initial))
            first ->
                SplashBackground(
                    SolidColor(colors.background),
                    listOf(colors.primaryContainer, colors.background, colors.tertiaryContainer),
                )
            LocalThemeWidgets.current.glass != null -> SplashBackground(glassGradient())
            else -> SplashBackground(SolidColor(colors.background))
        }
    val transition = updateTransition(background, label = "Splash theme")
    val themeReady = drawn && transition.currentState == background && !transition.isRunning
    LaunchedEffect(first) { if (first) arrival.animateTo(1f, tween(800)) }
    LaunchedEffect(ready, themeReady, arrival.value == 1f) {
        if (ready && themeReady && arrival.value == 1f) {
            exit.animateTo(1f, tween(450))
            onFinished()
        }
    }
    val context = LocalContext.current
    val pixels = with(LocalDensity.current) { 192.dp.roundToPx() }
    val icon =
        remember(context, pixels) {
            requireNotNull(context.getDrawable(R.mipmap.ic_launcher))
                .toBitmap(pixels, pixels)
                .asImageBitmap()
        }
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            }
            .graphicsLayer { alpha = 1f - exit.value },
        contentAlignment = Alignment.Center,
    ) {
        transition.Crossfade(
            modifier = Modifier.fillMaxSize().background(initial),
            animationSpec = tween(300),
        ) { layer ->
            val brush =
                layer.arrivalColors?.let {
                    Brush.verticalGradient(
                        it,
                        startY = -constraints.maxHeight * (1f - arrival.value),
                    )
                } ?: layer.brush
            Spacer(Modifier.fillMaxSize().background(brush))
        }
        val edge = maxOf(maxHeight, maxWidth)
        Image(
            icon,
            null,
            Modifier.size(192.dp).graphicsLayer {
                translationY = constraints.maxHeight * (1f - arrival.value)
                scaleX = 1f + (edge / 192.dp - 1f) * exit.value
                scaleY = scaleX
            },
        )
    }
}
