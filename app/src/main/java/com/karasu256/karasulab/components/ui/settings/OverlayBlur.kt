package com.karasu256.karasulab.components.ui.settings

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.karasulab.components.ui.layout.BackdropSnapshot
import com.karasu256.karasulab.theme.ContainerStyle
import com.karasu256.karasulab.theme.LocalContainerStyle

@Composable
internal fun animatedBlur(active: Boolean, radius: Dp): Modifier {
    val current by animateDpAsState(if (active) radius else 0.dp, tween(220))
    return if (current > 0.dp) Modifier.blur(current) else Modifier
}

@Composable
fun OverlayBlurEffect() {
    val capture = LocalScreenCapture.current
    DisposableEffect(capture) {
        capture?.let { it.openOverlays++ }
        onDispose { capture?.let { it.openOverlays-- } }
    }
}

@Composable
fun rememberOverlayBackdrop(): BackdropSnapshot? {
    OverlayBlurEffect()
    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    val capture = LocalScreenCapture.current
    var snapshot by remember { mutableStateOf<BackdropSnapshot?>(null) }
    LaunchedEffect(glass, capture) {
        if (glass && capture != null) {
            withFrameNanos { }
            snapshot = BackdropSnapshot(capture.layer.toImageBitmap(), capture.origin)
        }
    }
    return snapshot
}
