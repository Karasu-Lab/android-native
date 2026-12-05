package com.karasu256.accounts.pages.landing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import kotlin.random.Random

private class DriftingCircle {
    private fun point() = Offset(Random.nextFloat(), Random.nextFloat())

    private var start = point()
    private var end = point()
    private var progress by mutableFloatStateOf(0f)
    private val duration = Random.nextFloat() * 6f + 10f

    fun advance(seconds: Float) {
        progress += seconds / duration
        if (progress >= 1f) {
            start = end
            end = point()
            progress -= 1f
        }
    }

    val position: Offset
        get() = start + (end - start) * (progress * progress * (3f - 2f * progress))
}

@Composable
internal fun LandingBackground(transitionTimeNanos: () -> Long) {
    val readTransitionTime by rememberUpdatedState(transitionTimeNanos)
    val circles = remember { List(3) { DriftingCircle() } }
    LaunchedEffect(Unit) {
        var previous = withFrameNanos { it }
        var previousTransitionTime = readTransitionTime()
        while (true) {
            withFrameNanos { now ->
                val delta = ((now - previous) / 1_000_000_000f).coerceAtMost(0.1f)
                previous = now
                val transitionTime = readTransitionTime()
                val speed = if (transitionTime != previousTransitionTime) 5f else 1f
                previousTransitionTime = transitionTime
                circles.forEach { it.advance(delta * speed) }
            }
        }
    }
    val scheme = MaterialTheme.colorScheme
    val colors = listOf(scheme.primary, scheme.secondary, scheme.tertiary)
    Canvas(Modifier.fillMaxSize()) {
        drawRect(scheme.background)
        val radius = size.minDimension * 0.65f
        if (radius > 0f)
            circles.forEachIndexed { index, circle ->
                val center = Offset(circle.position.x * size.width, circle.position.y * size.height)
                val color = colors[index]
                val brush =
                    Brush.radialGradient(
                        0f to color.copy(alpha = 0.44f),
                        0.45f to color.copy(alpha = 0.23f),
                        0.8f to color.copy(alpha = 0.04f),
                        1f to color.copy(alpha = 0f),
                        center = center,
                        radius = radius,
                    )
                drawCircle(brush, radius, center)
            }
    }
}
