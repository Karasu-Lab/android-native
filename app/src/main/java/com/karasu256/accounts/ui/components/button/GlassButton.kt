package com.karasu256.accounts.ui.components.button

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.ui.components.settings.GlassBackdrop
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.LocalContainerStyle
import com.karasu256.theme.LocalThemeColors

@Composable
internal fun GlassButtonSurface(
    modifier: Modifier,
    enabled: Boolean,
    interactions: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable (MutableInteractionSource) -> Unit,
) {
    val pressed by interactions.collectIsPressedAsState()
    val relief by animateFloatAsState(if (enabled && !pressed) 1f else 0f, tween(140))
    val colors = LocalThemeColors.current.components.glassButton
    val light = colors.highlight
    val dark = colors.shade
    val offset = 4.dp
    val blur = 8.dp
    Box(
        modifier
            .dropShadow(
                CircleShape,
                Shadow(blur, light, offset = DpOffset(-offset, -offset), alpha = relief),
            )
            .dropShadow(
                CircleShape,
                Shadow(blur, dark, offset = DpOffset(offset, offset), alpha = relief),
            ),
        propagateMinConstraints = true,
    ) {
        GlassBackdrop(
            Modifier.matchParentSize().clip(CircleShape),
            radius = 32.dp,
            strongBlur = true,
        )
        Box(
            Modifier.matchParentSize()
                .innerShadow(
                    CircleShape,
                    Shadow(blur, dark, offset = DpOffset(offset, offset), alpha = 1f - relief),
                )
                .innerShadow(
                    CircleShape,
                    Shadow(blur, light, offset = DpOffset(-offset, -offset), alpha = 1f - relief),
                ),
        )
        content(interactions)
    }
}

@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors? = null,
    outlined: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    if (LocalContainerStyle.current == ContainerStyle.LiquidGlass) {
        val foreground = LocalContentColor.current
        GlassButtonSurface(modifier, enabled) { interactions ->
            Button(
                onClick,
                enabled = enabled,
                interactionSource = interactions,
                elevation = null,
                colors =
                    colors
                        ?: ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = foreground,
                            disabledContainerColor = Color.Transparent,
                            disabledContentColor = foreground.copy(alpha = 0.38f),
                        ),
                content = content,
            )
        }
    } else if (outlined) {
        OutlinedButton(onClick, modifier, enabled, content = content)
    } else {
        Button(
            onClick,
            modifier,
            enabled,
            colors = colors ?: ButtonDefaults.buttonColors(),
            content = content,
        )
    }
}

@Composable
fun AppFilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: IconButtonColors,
    content: @Composable () -> Unit,
) {
    if (LocalContainerStyle.current == ContainerStyle.LiquidGlass) {
        GlassButtonSurface(modifier, enabled) { interactions ->
            FilledIconButton(
                onClick,
                enabled = enabled,
                colors = colors,
                interactionSource = interactions,
                content = content,
            )
        }
    } else {
        FilledIconButton(onClick, modifier, enabled, colors = colors, content = content)
    }
}
