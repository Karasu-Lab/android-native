package com.karasu256.karasulab.components.ui.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.karasu256.karasulab.components.ui.layout.BackdropSnapshot
import com.karasu256.karasulab.components.ui.layout.FrostedBackdrop
import com.karasu256.karasulab.components.ui.settings.LocalScreenCapture
import com.karasu256.karasulab.theme.ContainerStyle
import com.karasu256.karasulab.theme.LocalContainerStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDialogSurface(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    val capture = LocalScreenCapture.current
    var snapshot by remember { mutableStateOf<BackdropSnapshot?>(null) }
    DisposableEffect(capture) {
        capture?.let { it.openDialogs++ }
        onDispose { capture?.let { it.openDialogs-- } }
    }
    LaunchedEffect(glass, capture) {
        if (glass && capture != null) {
            withFrameNanos { }
            snapshot = BackdropSnapshot(capture.layer.toImageBitmap(), capture.origin)
        }
    }
    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0f) }
        Surface(
            shape = AlertDialogDefaults.shape,
            color = if (glass) Color.Transparent else AlertDialogDefaults.containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            if (glass) FrostedBackdrop(snapshot, content = content) else content()
        }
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
        Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
            colors = if (secondary) {
                ButtonDefaults.buttonColors(containerColor = colors.secondary, contentColor = colors.onSecondary)
            } else {
                ButtonDefaults.buttonColors()
            },
            elevation = null,
        ) { content() }
    } else {
        TextButton(onClick = onClick, enabled = enabled) { content() }
    }
}
