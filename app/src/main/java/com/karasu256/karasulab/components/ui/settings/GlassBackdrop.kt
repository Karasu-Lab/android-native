package com.karasu256.karasulab.components.ui.settings

import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.liquidglass.LiquidGlassView
import com.karasu256.karasulab.theme.ContainerStyle
import com.karasu256.karasulab.theme.LocalContainerStyle

private val LocalGlassSource = staticCompositionLocalOf<View?> { null }
private val gradientColors = listOf(Color(0xFFE7AFE7), Color(0xFF5C5CAE))
internal val glassGradient = Brush.linearGradient(gradientColors)
internal val glassGradientStartColor = gradientColors.first()

@Composable
fun AppBackdrop(content: @Composable () -> Unit) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        val source = if (LocalContainerStyle.current == ContainerStyle.LiquidGlass) {
            val gradient = remember(context) {
                View(context).apply {
                    background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        gradientColors.map { it.toArgb() }.toIntArray())
                }
            }
            AndroidView(factory = { gradient }, modifier = Modifier.matchParentSize())
            gradient
        } else null
        CompositionLocalProvider(LocalGlassSource provides source, content = content)
    }
}

@Composable
internal fun GlassBackdrop(modifier: Modifier, radius: Dp, strongBlur: Boolean = false) {
    val source = LocalGlassSource.current
    val radiusPx = with(LocalDensity.current) { radius.toPx() }
    AndroidView(modifier = modifier, factory = { LiquidGlassView(it) }, update = { glass ->
        glass.backdropSource = source
        glass.cornerRadius = radiusPx
        if (strongBlur) glass.blurAmount = 0.25f
        glass.enableDynamicBackground = true
    })
}
