package com.karasu256.theme

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button as MaterialButton
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch as MaterialSwitch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.ui.components.button.GlassButton
import com.karasu256.accounts.ui.components.button.GlassIconButton
import com.karasu256.accounts.ui.components.button.GlassSwitch
import com.karasu256.accounts.ui.components.dialog.DialogWidgets
import com.karasu256.accounts.ui.components.dialog.GlassDialogWidgets
import com.karasu256.accounts.ui.components.form.GlassTextFieldWidget
import com.karasu256.accounts.ui.components.form.TextFieldWidget
import com.karasu256.accounts.ui.components.settings.LiquidGlassRenderer
import javax.inject.Inject

val LocalThemeWidgets =
    staticCompositionLocalOf<ThemeWidgets> { MaterialWidgets(DialogWidgets(), TextFieldWidget()) }

abstract class ThemeWidgets(val dialogs: DialogWidgets, val fields: TextFieldWidget) {
    open val glass: LiquidGlassRenderer? = null
    open val settingsItemModifier: Modifier = Modifier

    @Composable
    open fun Button(
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: ButtonColors?,
        outlined: Boolean,
        content: @Composable RowScope.() -> Unit,
    ) {
        if (outlined) {
            OutlinedButton(
                onClick,
                modifier,
                enabled,
                colors = colors ?: ButtonDefaults.outlinedButtonColors(),
                content = content,
            )
        } else {
            MaterialButton(
                onClick,
                modifier,
                enabled,
                colors = colors ?: ButtonDefaults.buttonColors(),
                content = content,
            )
        }
    }

    @Composable
    open fun IconButton(
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: IconButtonColors,
        content: @Composable () -> Unit,
    ) {
        FilledIconButton(onClick, modifier, enabled, colors = colors, content = content)
    }

    @Composable
    open fun Switch(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        MaterialSwitch(checked, onCheckedChange, modifier, enabled = enabled)
    }

    @Composable
    open fun Divider(modifier: Modifier) {
        HorizontalDivider(modifier)
    }
}

class MaterialWidgets @Inject constructor(dialogs: DialogWidgets, fields: TextFieldWidget) :
    ThemeWidgets(dialogs, fields)

class RedesignedWidgets @Inject constructor(dialogs: DialogWidgets, fields: TextFieldWidget) :
    ThemeWidgets(dialogs, fields) {
    override val settingsItemModifier = Modifier.height(72.dp)
}

class LiquidGlassWidgets
@Inject
constructor(
    override val glass: LiquidGlassRenderer,
    dialogs: GlassDialogWidgets,
    fields: GlassTextFieldWidget,
) : ThemeWidgets(dialogs, fields) {
    @Composable
    override fun Button(
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: ButtonColors?,
        outlined: Boolean,
        content: @Composable RowScope.() -> Unit,
    ) {
        GlassButton(onClick, modifier, enabled, colors, content)
    }

    @Composable
    override fun IconButton(
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: IconButtonColors,
        content: @Composable () -> Unit,
    ) {
        GlassIconButton(onClick, modifier, enabled, colors, content)
    }

    @Composable
    override fun Switch(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        GlassSwitch(checked, onCheckedChange, modifier, enabled)
    }

    @Composable override fun Divider(modifier: Modifier) = Unit
}
