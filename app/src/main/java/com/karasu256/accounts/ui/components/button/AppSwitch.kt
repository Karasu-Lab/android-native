package com.karasu256.accounts.ui.components.button

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.karasu256.theme.LocalThemeColors
import com.karasu256.theme.LocalThemeWidgets

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    LocalThemeWidgets.current.Switch(checked, onCheckedChange, modifier, enabled)
}

@Composable
internal fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier,
    enabled: Boolean,
) {
    val thumbOffset by animateDpAsState(if (checked) 24.dp else 4.dp, tween(140))
    val colors = LocalThemeColors.current.components.switch
    val trackColor by
        animateColorAsState(
            if (checked)
                MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.8f else 0.38f)
            else colors.uncheckedTrack,
            tween(140),
        )
    val interactions = remember { MutableInteractionSource() }
    val toggle =
        if (onCheckedChange != null) {
            Modifier.toggleable(
                value = checked,
                interactionSource = interactions,
                indication = null,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
        } else {
            Modifier
        }
    Box(
        modifier.then(
            if (onCheckedChange != null) Modifier.size(width = 72.dp, height = 48.dp) else Modifier,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(width = 52.dp, height = 32.dp)
                .background(trackColor, CircleShape)
                .innerShadow(
                    CircleShape,
                    Shadow(6.dp, colors.shade, offset = DpOffset(2.dp, 2.dp)),
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            GlassButtonSurface(
                Modifier.offset(x = thumbOffset).size(24.dp),
                enabled,
                interactions,
            ) {}
        }
        Box(Modifier.matchParentSize().then(toggle))
    }
}
