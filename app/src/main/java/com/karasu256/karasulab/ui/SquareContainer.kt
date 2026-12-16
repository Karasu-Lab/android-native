package com.karasu256.karasulab.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.karasu256.theme.LocalThemeWidgets

@Composable
fun SquareContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val radius = 24.dp
    val glass = LocalThemeWidgets.current.glass
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(radius))
            .then(
                if (glass == null) Modifier.background(MaterialTheme.colorScheme.surfaceContainer)
                else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        glass?.Backdrop(Modifier.matchParentSize(), radius, false)
        content()
    }
}
