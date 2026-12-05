package com.karasu256.accounts.ui.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.ui.components.settings.DialogOverlayEffect
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.LocalContainerStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDialogSurface(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        DialogOverlayEffect(content)
    }
}

@Composable
fun AppDialog(
    onDismissRequest: () -> Unit,
    title: String,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable () -> Unit,
) {
    if (LocalContainerStyle.current != ContainerStyle.LiquidGlass) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = { Text(title) },
            text = text,
            confirmButton = confirmButton,
            dismissButton = dismissButton,
        )
        return
    }
    AppDialogSurface(onDismissRequest) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            text()
            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                dismissButton()
                confirmButton()
            }
        }
    }
}

@Composable
fun AppDialogButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    secondary: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (LocalContainerStyle.current == ContainerStyle.LiquidGlass) {
        val colors = MaterialTheme.colorScheme
        Button(
            onClick = onClick,
            enabled = enabled,
            colors =
                if (secondary) {
                    ButtonDefaults.buttonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                },
            elevation = null,
        ) {
            content()
        }
    } else {
        TextButton(onClick = onClick, enabled = enabled) { content() }
    }
}
