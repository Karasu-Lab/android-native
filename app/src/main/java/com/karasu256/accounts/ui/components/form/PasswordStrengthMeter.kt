package com.karasu256.accounts.ui.components.form

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karasu256.karasulab.R
import com.karasu256.utils.PasswordStrengthUtils

@Composable
fun PasswordStrengthMeter(password: String, modifier: Modifier = Modifier) {
    val level = PasswordStrengthUtils.level(password)
    val colors = MaterialTheme.colorScheme
    val color by
        animateColorAsState(
            targetValue =
                when (level) {
                    1 -> colors.error
                    2 -> colors.tertiary
                    3 -> colors.secondary
                    else -> colors.primary
                },
        )
    val progress by animateFloatAsState(targetValue = if (password.isEmpty()) 0f else level / 4f)
    val label =
        when (level) {
            1 -> R.string.strength_weak
            2 -> R.string.strength_fair
            3 -> R.string.strength_good
            else -> R.string.strength_strong
        }
    Column(modifier = modifier.fillMaxWidth()) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = colors.surfaceContainerHighest,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Text(
            text = if (password.isEmpty()) " " else stringResource(label),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
    }
}
