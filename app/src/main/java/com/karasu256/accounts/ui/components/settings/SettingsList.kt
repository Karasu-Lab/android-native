package com.karasu256.accounts.ui.components.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.karasu256.theme.LocalThemeWidgets
import com.karasu256.theme.iconTint

@Stable
class SettingsGroupScope {
    internal val entries = mutableListOf<@Composable () -> Unit>()

    fun item(content: @Composable () -> Unit) {
        entries += content
    }
}

@Composable
fun SettingsGroup(modifier: Modifier = Modifier, content: SettingsGroupScope.() -> Unit) {
    val entries = SettingsGroupScope().apply(content).entries
    val glass = LocalThemeWidgets.current.glass != null
    val radius = 32.dp
    Box(
        modifier
            .fillMaxWidth()
            .then(if (glass) Modifier.clip(RoundedCornerShape(radius)) else Modifier),
    ) {
        if (glass) GlassBackdrop(Modifier.matchParentSize(), radius)
        Column {
            entries.forEach { entry -> entry() }
        }
    }
}

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    val foreground = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier =
            modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 24.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            color = foreground,
        )
        if (LocalThemeWidgets.current.glass != null) {
            CompositionLocalProvider(LocalContentColor provides foreground) { action?.invoke() }
        } else action?.invoke()
    }
}

enum class Tone {
    Neutral,
    Primary,
    Error,
}

@Composable
fun IconTile(icon: ImageVector, tone: Tone = Tone.Neutral) {
    val colors = MaterialTheme.colorScheme
    Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(24.dp),
        tint =
            iconTint(
                when (tone) {
                    Tone.Neutral -> colors.onSurfaceVariant
                    Tone.Primary -> colors.primary
                    Tone.Error -> colors.error
                },
            ),
    )
}

@Composable
fun SettingsItem(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    chevron: Boolean = false,
) {
    val clickable =
        if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier
    val titleColor =
        if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val descriptionColor =
        if (LocalThemeWidgets.current.glass != null) titleColor
        else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier =
            modifier
                .then(LocalThemeWidgets.current.settingsItemModifier)
                .fillMaxWidth()
                .then(clickable),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides descriptionColor) {
            if (leading != null) {
                Box(Modifier.padding(start = 16.dp), contentAlignment = Alignment.CenterStart) {
                    leading()
                }
            }
            ListItem(
                modifier = Modifier.weight(1f),
                headlineContent = {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = titleColor,
                    )
                },
                supportingContent =
                    descriptionContent
                        ?: description?.let {
                            { Text(text = it, maxLines = 2, overflow = TextOverflow.Ellipsis) }
                        },
                colors =
                    ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        supportingColor = descriptionColor,
                    ),
            )
            if (trailing != null || chevron) {
                Box(Modifier.padding(end = 16.dp), contentAlignment = Alignment.CenterEnd) {
                    if (trailing != null) trailing()
                    else
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = iconTint(MaterialTheme.colorScheme.onSurfaceVariant),
                        )
                }
            }
        }
    }
}

@Composable
fun SkeletonBar(width: Dp, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .width(width)
                .height(height)
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
    )
}

@Composable
fun SettingsItemSkeleton(modifier: Modifier = Modifier, leading: (@Composable () -> Unit)? = null) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading?.invoke()
        Column(modifier = if (leading != null) Modifier.padding(start = 16.dp) else Modifier) {
            SkeletonBar(width = 120.dp, height = 16.dp)
            SkeletonBar(width = 80.dp, height = 12.dp, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
