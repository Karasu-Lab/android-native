package com.karasu256.karasulab.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.karasu256.accounts.ui.components.settings.AppBackdrop
import com.karasu256.theme.AppTheme
import com.karasu256.theme.ContainerStyle

@Composable
fun ShellLayout(containerStyle: ContainerStyle, content: @Composable () -> Unit) {
    AppTheme(containerStyle = containerStyle) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            AppBackdrop { content() }
        }
    }
}
