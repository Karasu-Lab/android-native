package com.karasu256.accounts.ui.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.ui.components.settings.DialogOverlayEffect
import com.karasu256.accounts.ui.components.settings.SheetOverlayEffect
import com.karasu256.theme.LocalThemeWidgets
import com.karasu256.theme.sheetScrimColor
import javax.inject.Inject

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
    LocalThemeWidgets.current.dialogs.Dialog(
        onDismissRequest,
        title,
        text,
        confirmButton,
        dismissButton,
    )
}

@Composable
fun AppDialogButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    secondary: Boolean = false,
    content: @Composable () -> Unit,
) {
    LocalThemeWidgets.current.dialogs.DialogButton(onClick, enabled, secondary, content)
}

open class DialogWidgets @Inject constructor() {
    @Composable
    open fun Dialog(
        onDismissRequest: () -> Unit,
        title: String,
        text: @Composable () -> Unit,
        confirmButton: @Composable () -> Unit,
        dismissButton: @Composable () -> Unit,
    ) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = { Text(title) },
            text = text,
            confirmButton = confirmButton,
            dismissButton = dismissButton,
        )
    }

    @Composable
    open fun DialogButton(
        onClick: () -> Unit,
        enabled: Boolean,
        secondary: Boolean,
        content: @Composable () -> Unit,
    ) {
        TextButton(onClick = onClick, enabled = enabled) { content() }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    open fun BottomSheet(
        onDismissRequest: () -> Unit,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        ModalBottomSheet(onDismissRequest = onDismissRequest) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding(), content = content)
        }
    }
}

class GlassDialogWidgets @Inject constructor() : DialogWidgets() {
    @Composable
    override fun Dialog(
        onDismissRequest: () -> Unit,
        title: String,
        text: @Composable () -> Unit,
        confirmButton: @Composable () -> Unit,
        dismissButton: @Composable () -> Unit,
    ) {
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
    override fun DialogButton(
        onClick: () -> Unit,
        enabled: Boolean,
        secondary: Boolean,
        content: @Composable () -> Unit,
    ) {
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
                } else ButtonDefaults.buttonColors(),
            elevation = null,
        ) {
            content()
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun BottomSheet(
        onDismissRequest: () -> Unit,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            containerColor = Color.Transparent,
            scrimColor = sheetScrimColor(),
            contentColor = MaterialTheme.colorScheme.onSurface,
            dragHandle = null,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            SheetOverlayEffect(frosted = true) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding()) {
                    BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
                    content()
                }
            }
        }
    }
}
