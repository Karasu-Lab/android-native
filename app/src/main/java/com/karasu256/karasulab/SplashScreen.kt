package com.karasu256.karasulab

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

@Composable
fun SplashScreen(first: Boolean, ready: Boolean, onFinished: () -> Unit) {
    val arrival = remember { Animatable(if (first) 0f else 1f) }
    val exit = remember { Animatable(0f) }
    LaunchedEffect(Unit) { if (first) arrival.animateTo(1f, tween(800)) }
    LaunchedEffect(ready, arrival.isRunning, arrival.value == 1f) {
        if (ready && arrival.value == 1f) {
            exit.animateTo(1f, tween(450))
            onFinished()
        }
    }
    val colors = MaterialTheme.colorScheme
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
        val background =
            if (first)
                Modifier.background(
                    Brush.verticalGradient(
                        listOf(
                            colors.primaryContainer,
                            colors.background,
                            colors.tertiaryContainer,
                        ),
                        startY = -constraints.maxHeight * (1f - arrival.value),
                    ),
                )
            else Modifier.background(colors.background)
        Spacer(Modifier.fillMaxSize().then(background))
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
