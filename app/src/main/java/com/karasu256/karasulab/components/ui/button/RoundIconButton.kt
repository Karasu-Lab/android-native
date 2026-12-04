package com.karasu256.karasulab.components.ui.button

import com.karasu256.karasulab.components.ui.button.AppFilledIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.karasu256.karasulab.theme.IconButtonTone
import com.karasu256.karasulab.theme.appIconButtonColors

@Composable
fun RoundIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tone: IconButtonTone = IconButtonTone.Primary,
    content: @Composable () -> Unit,
) {
    AppFilledIconButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = appIconButtonColors(tone),
        content = content,
    )
}
