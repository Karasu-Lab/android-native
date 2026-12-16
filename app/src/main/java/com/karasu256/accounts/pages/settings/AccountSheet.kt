package com.karasu256.accounts.pages.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.data.Account
import com.karasu256.accounts.ui.components.avatar.UserAvatar
import com.karasu256.accounts.ui.components.dialog.AppBottomSheet
import com.karasu256.accounts.ui.components.dialog.AppDialog
import com.karasu256.accounts.ui.components.dialog.AppDialogButton
import com.karasu256.accounts.ui.components.dialog.AppDialogSurface
import com.karasu256.accounts.ui.components.layout.ThemeDivider
import com.karasu256.accounts.ui.components.settings.SettingsItem
import com.karasu256.karasulab.R
import com.karasu256.theme.accountColors

@Composable
fun AccountSheet(
    accounts: List<Account>,
    onManage: () -> Unit,
    onSwitch: (String) -> Unit,
    onAddAccount: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppBottomSheet(onDismissRequest = onDismiss) {
        accounts.forEach { account ->
            SettingsItem(
                title = account.displayName,
                modifier =
                    Modifier.semantics { selected = account.isActive }
                        .clickable(enabled = !account.isActive) { onSwitch(account.id) },
                description = account.email,
                leading = {
                    val border =
                        if (account.isActive) {
                            Modifier.border(2.dp, accountColors().activeBorder, CircleShape)
                        } else {
                            Modifier
                        }
                    Box(border) {
                        UserAvatar(
                            id = account.id,
                            label = account.displayName,
                            imageUrl = account.image,
                        )
                    }
                },
            )
        }
        ThemeDivider(modifier = Modifier.padding(vertical = 8.dp))
        SettingsItem(
            title = stringResource(R.string.account_manage),
            modifier = Modifier.clickable(onClick = onManage),
            leading = { Icon(Icons.Filled.ManageAccounts, contentDescription = null) },
        )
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

@Composable
fun SignOutDialog(
    onSignOutCurrent: () -> Unit,
    onSignOutAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppDialogSurface(onDismiss) {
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
}

@Composable
fun AddAccountDialog(onContinue: (switchToNew: Boolean) -> Unit, onDismiss: () -> Unit) {
    var switchToNew by rememberSaveable { mutableStateOf(false) }
    AppDialog(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.account_add),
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
            AppDialogButton(onClick = { onContinue(switchToNew) }) {
                Text(stringResource(R.string.account_continue_to_sign_in))
            }
        },
        dismissButton = {
            AppDialogButton(onClick = onDismiss, secondary = true) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
