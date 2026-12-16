package com.karasu256.karasulab.ui

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.karasu256.accounts.ui.components.layout.LocalPaneMaximizer
import com.karasu256.accounts.ui.components.layout.PaneMaximizer
import kotlin.math.roundToInt

@Composable
internal fun ShellPane(
    resizeWidth: Dp?,
    maximizer: PaneMaximizer?,
    content: @Composable () -> Unit,
) {
    val resizing = resizeWidth != null
    val opacity =
        animateFloatAsState(
            targetValue = if (resizing) 0f else 1f,
            animationSpec =
                if (resizing) snap() else tween(durationMillis = 260, easing = EaseInOut),
            label = "Settled pane opacity",
        )
    val fading by remember { derivedStateOf { opacity.value < 1f } }
    val previous = if (resizing || fading) rememberGraphicsLayer() else null
    val layout =
        when {
            resizeWidth != null ->
                Modifier.wrapContentWidth(AbsoluteAlignment.Left, unbounded = true)
                    .width(resizeWidth)
            fading -> Modifier.graphicsLayer { alpha = opacity.value }
            else -> Modifier
        }
    Box(
        Modifier.fillMaxSize()
            .drawWithContent {
                when {
                    previous == null -> drawContent()
                    resizeWidth != null -> {
                        previous.alpha = 1f
                        previous.record(
                            size = IntSize(resizeWidth.roundToPx(), size.height.roundToInt()),
                        ) {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(previous)
                    }
                    else -> {
                        previous.alpha = 1f - opacity.value
                        drawLayer(previous)
                        drawContent()
                    }
                }
            }
            .then(layout),
    ) {
        CompositionLocalProvider(LocalPaneMaximizer provides maximizer, content = content)
    }
}
