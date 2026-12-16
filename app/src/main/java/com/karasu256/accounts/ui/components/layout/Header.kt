package com.karasu256.accounts.ui.components.layout

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.karasu256.karasulab.R
import com.karasu256.theme.LocalThemeColors
import com.karasu256.theme.LocalThemeWidgets
import com.karasu256.theme.frostedGlassColors

internal class PaneMaximizer(val maximize: (() -> Unit)?)

internal val LocalPaneMaximizer = compositionLocalOf<PaneMaximizer?> { null }

@Composable
private fun MaximizeButton(maximizer: PaneMaximizer? = LocalPaneMaximizer.current) {
    if (maximizer == null) return
    IconButton(
        enabled = maximizer.maximize != null,
        onClick = { maximizer.maximize?.invoke() },
    ) {
        Icon(
            imageVector = Icons.Filled.OpenInFull,
            contentDescription = stringResource(R.string.pane_maximize),
        )
    }
}

internal fun headerSurfaceColor(glass: Boolean, supportsBlur: Boolean, surface: Color): Color =
    when {
        glass -> Color.Transparent
        supportsBlur -> surface
        else -> surface.copy(alpha = 0.94f)
    }

@Composable
fun Header(
    title: String,
    backdrop: GraphicsLayer,
    modifier: Modifier = Modifier,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = frostedGlassColors()
    val gradientStart = LocalThemeColors.current.components.backdrop.gradient.first()
    val supportsBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val glass = LocalThemeWidgets.current.glass != null
    Box(modifier.fillMaxWidth().clipToBounds()) {
        if (supportsBlur) {
            val blurred = rememberGraphicsLayer()
            val radius = with(LocalDensity.current) { 32.dp.toPx() }
            blurred.renderEffect = BlurEffect(radius, radius, TileMode.Decal)
            val background = MaterialTheme.colorScheme.background
            val statusBarHeight = WindowInsets.statusBars.getTop(LocalDensity.current)
            val fadeHeight = with(LocalDensity.current) { 24.dp.toPx() }
            val compositing = if (glass) CompositingStrategy.Offscreen else CompositingStrategy.Auto
            Box(
                Modifier.matchParentSize()
                    .graphicsLayer { compositingStrategy = compositing }
                    .drawBehind {
                        blurred.record(size = backdrop.size) {
                            if (!glass) drawRect(background)
                            drawLayer(backdrop)
                        }
                        drawLayer(blurred)
                        if (glass && size.height > 0f) {
                            val solidEnd = (statusBarHeight / size.height).coerceIn(0f, 1f)
                            drawRect(
                                brush =
                                    Brush.verticalGradient(
                                        0f to gradientStart,
                                        solidEnd to gradientStart,
                                        1f to gradientStart.copy(alpha = 0f),
                                    ),
                            )
                            drawRect(
                                brush =
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Black, Color.Transparent),
                                        startY = size.height - fadeHeight,
                                        endY = size.height,
                                    ),
                                blendMode = BlendMode.DstIn,
                            )
                        }
                    },
            )
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = headerSurfaceColor(glass, supportsBlur, colors.containerColor),
            contentColor = colors.contentColor,
        ) {
            Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    navigationIcon?.invoke()
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    MaximizeButton()
                    actions?.invoke(this)
                }
            }
        }
    }
}
