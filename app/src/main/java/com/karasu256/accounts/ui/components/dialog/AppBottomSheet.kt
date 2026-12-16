package com.karasu256.accounts.ui.components.dialog

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import com.karasu256.theme.LocalThemeWidgets

@Composable
fun AppBottomSheet(onDismissRequest: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    LocalThemeWidgets.current.dialogs.BottomSheet(onDismissRequest, content)
}
