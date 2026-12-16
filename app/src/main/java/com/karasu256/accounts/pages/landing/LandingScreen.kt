package com.karasu256.accounts.pages.landing

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.ui.components.button.AppButton
import com.karasu256.accounts.ui.components.layout.StepHost
import com.karasu256.karasulab.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collect

@Composable
fun LandingScreen(notifications: Boolean, onBack: () -> Unit, advance: () -> Unit) {
    val state = remember { SeekableTransitionState(notifications) }
    val transition = rememberTransition(state)
    LaunchedEffect(notifications) { state.animateTo(notifications) }
    PredictiveBackHandler(enabled = !notifications) { events ->
        try {
            events.collect { event -> state.seekTo(event.progress, true) }
            onBack()
        } catch (cancelled: CancellationException) {
            state.animateTo(false)
            throw cancelled
        }
    }
    Box(Modifier.fillMaxSize()) {
        LandingBackground { transition.playTimeNanos }
        StepHost(notifications, listOf(true, false), transition = transition) { notificationStep ->
            LandingContent(notificationStep) {
                if (notificationStep == notifications) advance()
            }
        }
        if (!notifications) {
            IconButton(onClick = onBack, modifier = Modifier.safeDrawingPadding()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.action_back))
            }
        }
    }
}

@Composable
private fun LandingContent(notifications: Boolean, advance: () -> Unit) {
    val context = LocalContext.current
    val permission = Manifest.permission.POST_NOTIFICATIONS
    val request =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { advance() }
    val canRequest =
        notifications &&
            Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED
    BoxWithConstraints(
        Modifier.fillMaxSize().safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Layout(
            modifier =
                Modifier.widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight),
            content = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        if (notifications) Icons.Default.Notifications
                        else Icons.Default.CheckCircle,
                        null,
                        Modifier.size(64.dp),
                    )
                    Text(
                        stringResource(
                            if (notifications) R.string.landing_notifications
                            else R.string.landing_setup_complete,
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        stringResource(
                            if (notifications) R.string.landing_notification_detail
                            else R.string.landing_setup_complete_detail,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
                Column(
                    Modifier.widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AppButton(
                        onClick = { if (canRequest) request.launch(permission) else advance() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(),
                    ) {
                        Text(
                            if (canRequest) stringResource(R.string.landing_allow)
                            else if (notifications) stringResource(R.string.landing_next)
                            else stringResource(R.string.landing_continue),
                        )
                    }
                    if (canRequest)
                        AppButton(
                            onClick = advance,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.filledTonalButtonColors(),
                        ) {
                            Text(stringResource(R.string.landing_deny))
                        }
                }
            },
        ) { children, constraints ->
            val childConstraints = constraints.copy(minHeight = 0)
            val message = children[0].measure(childConstraints)
            val actions = children[1].measure(childConstraints)
            val height = maxOf(constraints.minHeight, message.height + actions.height)
            val messageTop =
                minOf((height - message.height) / 2, height - actions.height - message.height)
            layout(constraints.maxWidth, height) {
                message.placeRelative(0, messageTop)
                actions.placeRelative(0, height - actions.height)
            }
        }
    }
}
