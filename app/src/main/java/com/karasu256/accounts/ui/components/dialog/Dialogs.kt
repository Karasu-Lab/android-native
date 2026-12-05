package com.karasu256.accounts.ui.components.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.ui.components.form.TextEntryField
import com.karasu256.accounts.ui.components.state.FormError
import com.karasu256.karasulab.R
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.LocalContainerStyle

@Composable
fun ConfirmDialog(
    title: String,
    description: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
) {
    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    AppDialog(
        onDismissRequest = onDismiss,
        title = title,
        text = { Text(description) },
        confirmButton = {
            AppDialogButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    color =
                        when {
                            glass -> Color.Unspecified
                            destructive -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.primary
                        },
                )
            }
        },
        dismissButton = {
            AppDialogButton(onClick = onDismiss, secondary = true) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
fun FormDialog(
    title: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    busy: Boolean,
    confirmEnabled: Boolean,
    error: String? = null,
    content: @Composable () -> Unit,
) {
    AppDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = title,
        text = {
            Column {
                content()
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    FormError(error)
                }
            }
        },
        confirmButton = {
            AppDialogButton(onClick = onConfirm, enabled = confirmEnabled && !busy) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = LocalContentColor.current,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(confirmLabel)
                }
            }
        },
        dismissButton = {
            AppDialogButton(onClick = onDismiss, enabled = !busy, secondary = true) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
fun TextInputDialog(
    title: String,
    label: String,
    initialValue: String,
    confirmLabel: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    busy: Boolean = false,
    error: String? = null,
    placeholder: String? = null,
) {
    var value by rememberSaveable { mutableStateOf(initialValue) }
    FormDialog(
        title = title,
        confirmLabel = confirmLabel,
        onConfirm = { onConfirm(value.trim()) },
        onDismiss = onDismiss,
        busy = busy,
        confirmEnabled = value.isNotBlank(),
        error = error,
    ) {
        TextEntryField(
            value = value,
            onValueChange = { value = it },
            label = label,
            enabled = !busy,
            placeholder = placeholder,
            onImeAction = { if (value.isNotBlank()) onConfirm(value.trim()) },
        )
    }
}
