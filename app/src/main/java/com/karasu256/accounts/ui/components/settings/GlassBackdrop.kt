package com.karasu256.accounts.ui.components.settings

import android.graphics.drawable.GradientDrawable
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.liquidglass.LiquidGlassView
import com.karasu256.theme.LocalThemeColors
import com.karasu256.theme.LocalThemeWidgets
import com.karasu256.theme.glassScrimBlur
import javax.inject.Inject

private val LocalGlassSource = staticCompositionLocalOf<View?> { null }

@Composable
internal fun glassGradient(): Brush {
    val colors = LocalThemeColors.current.components.backdrop.gradient
    return remember(colors) { Brush.linearGradient(colors) }
}

@Composable
fun AppBackdrop(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val gradientColors = LocalThemeColors.current.components.backdrop.gradient
    val brush = glassGradient()
    Box(Modifier.fillMaxSize()) {
        val source =
            if (LocalThemeWidgets.current.glass != null) {
                val gradient =
                    remember(context, gradientColors) {
                        View(context).apply {
                            background =
                                GradientDrawable(
                                    GradientDrawable.Orientation.TL_BR,
                                    gradientColors.map { it.toArgb() }.toIntArray(),
                                )
                        }
                    }
                AndroidView(factory = { gradient }, modifier = Modifier.matchParentSize())
                gradient
            } else null
        val screen = rememberGraphicsLayer()
        val capture = remember(screen) { ScreenCapture(screen) }
        val glass = source != null
        val blur =
            if (glass) {
                Modifier.progressBlur(glassScrimBlur) {
                    capture.overlays.maxOfOrNull { it() } ?: 0f
                }
            } else {
                Modifier
            }
        Box(
            Modifier.fillMaxSize()
                .then(blur)
                .onGloballyPositioned { capture.origin = it.positionOnScreen() }
                .drawWithContent {
                    if (glass) {
                        screen.record {
                            drawRect(brush)
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(screen)
                    } else {
                        drawContent()
                    }
                },
        ) {
            CompositionLocalProvider(
                LocalGlassSource provides source,
                LocalScreenCapture provides capture,
                content = content,
            )
        }
    }
}

internal class ScreenCapture(val layer: GraphicsLayer) {
    var origin = Offset.Zero
    val overlays = mutableStateListOf<() -> Float>()
}

internal val LocalScreenCapture = staticCompositionLocalOf<ScreenCapture?> { null }

@Composable
internal fun GlassBackdrop(modifier: Modifier, radius: Dp, strongBlur: Boolean = false) {
    LocalThemeWidgets.current.glass?.Backdrop(modifier, radius, strongBlur)
}

class LiquidGlassRenderer @Inject constructor() {
    @Composable
    fun Backdrop(modifier: Modifier, radius: Dp, strongBlur: Boolean) {
        val source = LocalGlassSource.current
        val radiusPx = with(LocalDensity.current) { radius.toPx() }
        AndroidView(
            modifier = modifier,
            factory = { LiquidGlassView(it) },
            update = { glass ->
                glass.backdropSource = source
                glass.cornerRadius = radiusPx
                if (strongBlur) glass.blurAmount = 0.25f
                glass.enableDynamicBackground = true
            },
        )
    }
}
