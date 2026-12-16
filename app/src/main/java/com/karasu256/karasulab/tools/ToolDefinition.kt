package com.karasu256.karasulab.tools

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector

interface ToolDefinition {
    @get:StringRes val title: Int
    val icon: ImageVector
}
