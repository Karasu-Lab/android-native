package com.karasu256.accounts.ui.components.layout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.ui.components.settings.glassGradient
import com.karasu256.accounts.ui.components.state.BusyBar
import com.karasu256.karasulab.R
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.LocalContainerStyle

@Composable
fun SettingsScaffold(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    actions: @Composable RowScope.() -> Unit = {},
    overlay: @Composable BoxScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    val gradient = glassGradient()
    Scaffold(
        containerColor = if (glass) Color.Transparent else MaterialTheme.colorScheme.background,
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val headerTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 64.dp
        val backdrop = rememberGraphicsLayer()
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .drawWithContent {
                            backdrop.record {
                                if (glass) drawRect(gradient)
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(backdrop)
                        }
                        .padding(bottom = padding.calculateBottomPadding()),
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        modifier =
                            Modifier.widthIn(max = 640.dp)
                                .fillMaxWidth()
                                .padding(horizontal = if (glass) 16.dp else 0.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(top = headerTop + 8.dp, bottom = 8.dp),
                    ) {
                        content()
                    }
                }
                BusyBar(
                    active = loading,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = headerTop),
                )
                overlay()
            }
            Header(
                title = title,
                backdrop = backdrop,
                modifier = Modifier.align(Alignment.TopCenter),
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                actions = actions,
            )
        }
    }
}
