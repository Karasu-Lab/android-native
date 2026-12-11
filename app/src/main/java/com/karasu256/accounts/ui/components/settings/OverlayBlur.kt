package com.karasu256.accounts.ui.components.settings

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.DialogWindowProvider
import com.karasu256.accounts.ui.components.layout.BackdropSnapshot
import com.karasu256.accounts.ui.components.layout.FrostedBackdrop
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.LocalContainerStyle

internal fun Modifier.progressBlur(radius: Dp, progress: () -> Float): Modifier = graphicsLayer {
    val current = radius.toPx() * progress()
    renderEffect = if (current > 0f) BlurEffect(current, current, TileMode.Clamp) else null
    clip = current > 0f
}

@Composable
fun SheetOverlayEffect(frosted: Boolean = false, content: @Composable () -> Unit) {
    val window = LocalWindowInfo.current
    var visibility by remember { mutableFloatStateOf(0f) }
    val progress = { visibility }
    Box(
        Modifier.onGloballyPositioned {
            val containerHeight = window.containerSize.height
            val fullHeight = minOf(it.size.height, containerHeight / 2)
            if (fullHeight > 0) {
                visibility =
                    ((containerHeight - it.positionOnScreen().y) / fullHeight).coerceIn(0f, 1f)
            }
        },
    ) {
        OverlayEffect(
            progress,
            frosted && LocalContainerStyle.current == ContainerStyle.LiquidGlass,
            content,
        )
    }
}

@Composable
fun DialogOverlayEffect(content: @Composable () -> Unit) {
    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    SideEffect {
        window?.setDimAmount(0f)
        window?.setWindowAnimations(0)
    }
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, tween(220)) }
    Surface(
        modifier = Modifier.graphicsLayer { alpha = enter.value },
        shape = AlertDialogDefaults.shape,
        color = if (glass) Color.Transparent else AlertDialogDefaults.containerColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        OverlayEffect({ enter.value }, glass, content)
    }
}

@Composable
private fun OverlayEffect(
    progress: () -> Float,
    frosted: Boolean,
    content: @Composable () -> Unit,
) {
    val capture = LocalScreenCapture.current
    DisposableEffect(capture) {
        capture?.overlays?.add(progress)
        onDispose { capture?.overlays?.remove(progress) }
    }
    if (!frosted) {
        content()
        return
    }
    var snapshot by remember { mutableStateOf<BackdropSnapshot?>(null) }
    LaunchedEffect(capture) {
        if (capture != null) {
            withFrameNanos {}
            snapshot = BackdropSnapshot(capture.layer.toImageBitmap(), capture.origin)
        }
    }
    FrostedBackdrop(snapshot, progress, content = content)
}
