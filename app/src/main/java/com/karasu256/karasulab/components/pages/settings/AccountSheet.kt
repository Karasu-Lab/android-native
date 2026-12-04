package com.karasu256.karasulab.components.pages.settings

import com.karasu256.karasulab.components.ui.settings.SettingsItem
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.MaterialTheme
import com.karasu256.karasulab.components.ui.layout.BackdropSnapshot
import com.karasu256.karasulab.components.ui.layout.FrostedBackdrop
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.material3.Surface
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import com.karasu256.karasulab.components.ui.layout.ThemeDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.karasu256.karasulab.theme.ContainerStyle
import com.karasu256.karasulab.theme.LocalContainerStyle
import com.karasu256.karasulab.theme.accountColors
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.karasu256.karasulab.R
import com.karasu256.karasulab.data.Account
import com.karasu256.karasulab.components.ui.avatar.UserAvatar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSheet(
    accounts: List<Account>,
    backdrop: BackdropSnapshot?,
    onSwitch: (String) -> Unit,
    onAddAccount: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    val body: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            if (glass) BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
            accounts.forEach { account ->
                SettingsItem(
                    title = account.displayName,
                    modifier = Modifier
                        .semantics { selected = account.isActive }
                        .clickable(enabled = !account.isActive) { onSwitch(account.id) },
                    description = account.email,
                    leading = {
                        val border = if (account.isActive) {
                            Modifier.border(2.dp, accountColors().activeBorder, CircleShape)
                        } else {
                            Modifier
                        }
                        Box(border) {
                            UserAvatar(id = account.id, label = account.displayName, imageUrl = account.image)
                        }
                    },
                )
            }
            ThemeDivider(modifier = Modifier.padding(vertical = 8.dp))
            SettingsItem(
                title = stringResource(R.string.account_add),
                modifier = Modifier.clickable(onClick = onAddAccount),
                leading = { Icon(Icons.Filled.Add, contentDescription = null) },

            )
            SettingsItem(
                title = stringResource(R.string.settings_sign_out),
                modifier = Modifier.clickable(onClick = onSignOut),
                leading = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },

            )
        }
    }
    if (glass) {
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
            dragHandle = null,
            contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        ) {
            FrostedBackdrop(backdrop, content = body)
        }
    } else {
        ModalBottomSheet(onDismissRequest = onDismiss) { body() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignOutDialog(
    backdrop: BackdropSnapshot?,
    onSignOutCurrent: () -> Unit,
    onSignOutAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalContainerStyle.current == ContainerStyle.LiquidGlass
    val body: @Composable () -> Unit = {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = stringResource(R.string.settings_sign_out),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.headlineSmall,
            )
            SettingsItem(
                title = stringResource(R.string.sign_out_current_account),
                modifier = Modifier.clickable(onClick = onSignOutCurrent),
                leading = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
            )
            SettingsItem(
                title = stringResource(R.string.sign_out_all_accounts),
                modifier = Modifier.clickable(onClick = onSignOutAll),
                leading = { Icon(Icons.Filled.Group, contentDescription = null) },
            )
            SettingsItem(
                title = stringResource(R.string.action_cancel),
                modifier = Modifier.clickable(onClick = onDismiss),
                leading = { Icon(Icons.Filled.Close, contentDescription = null) },
            )
        }
    }
    BasicAlertDialog(onDismissRequest = onDismiss) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0f) }
        Surface(
            shape = AlertDialogDefaults.shape,
            color = if (glass) Color.Transparent else AlertDialogDefaults.containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            if (glass) FrostedBackdrop(backdrop, content = body) else body()
        }
    }
}

@Composable
fun AddAccountDialog(onContinue: (switchToNew: Boolean) -> Unit, onDismiss: () -> Unit) {
    var switchToNew by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.account_add)) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { switchToNew = !switchToNew },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Checkbox(checked = switchToNew, onCheckedChange = null)
                Text(stringResource(R.string.account_switch_after_add))
            }
        },
        confirmButton = {
            TextButton(onClick = { onContinue(switchToNew) }) { Text(stringResource(R.string.account_continue_to_sign_in)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}
