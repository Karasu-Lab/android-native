package com.karasu256.karasulab.components.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.karasu256.karasulab.components.ui.settings.animatedBlur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import com.karasu256.karasulab.theme.glassBackgroundBlur
import com.karasu256.karasulab.theme.glassSheetColor

data class BackdropSnapshot(val image: ImageBitmap, val origin: Offset)

@Composable
fun FrostedBackdrop(snapshot: BackdropSnapshot?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var position by remember { mutableStateOf(Offset.Zero) }
    val blur = animatedBlur(snapshot != null, glassBackgroundBlur)
    Box(modifier.onGloballyPositioned { position = it.positionOnScreen() }) {
        if (snapshot != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .clipToBounds()
                    .then(blur)
                    .drawBehind { drawImage(snapshot.image, topLeft = snapshot.origin - position) },
            )
        }
        Box(Modifier.matchParentSize().background(glassSheetColor()))
        content()
    }
}
