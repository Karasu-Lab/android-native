package com.karasu256.accounts.ui.components.form

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecureTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.karasu256.theme.LocalThemeWidgets
import com.karasu256.theme.glassFieldColors
import javax.inject.Inject

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    error: String? = null,
    placeholder: String? = null,
    textStyle: TextStyle = LocalTextStyle.current,
    obfuscation: TextObfuscationMode? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onImeAction: () -> Unit = {},
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    LocalThemeWidgets.current.fields.Field(
        value,
        onValueChange,
        label,
        modifier,
        enabled,
        error,
        placeholder,
        textStyle,
        obfuscation,
        keyboardOptions,
        onImeAction,
        trailingIcon,
    )
}

@Composable
private fun rememberSyncedTextState(
    value: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val state = rememberTextFieldState(value)
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(value) {
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .collect { if (it != currentValue) currentOnValueChange(it) }
    }
    return state
}

open class TextFieldWidget @Inject constructor() {
    @Composable
    open fun Field(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier,
        enabled: Boolean,
        error: String?,
        placeholder: String?,
        textStyle: TextStyle,
        obfuscation: TextObfuscationMode?,
        keyboardOptions: KeyboardOptions,
        onImeAction: () -> Unit,
        trailingIcon: (@Composable () -> Unit)?,
    ) {
        if (obfuscation != null) {
            OutlinedSecureTextField(
                state = rememberSyncedTextState(value, onValueChange),
                modifier = modifier,
                enabled = enabled,
                textStyle = textStyle,
                label = { Text(label) },
                placeholder = placeholder?.let { { Text(it) } },
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                textObfuscationMode = obfuscation,
                keyboardOptions = keyboardOptions,
                onKeyboardAction = KeyboardActionHandler { onImeAction() },
                trailingIcon = trailingIcon,
            )
            return
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            textStyle = textStyle,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            singleLine = true,
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            keyboardOptions = keyboardOptions,
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            trailingIcon = trailingIcon,
        )
    }
}

class GlassTextFieldWidget @Inject constructor() : TextFieldWidget() {
    @Composable
    override fun Field(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier,
        enabled: Boolean,
        error: String?,
        placeholder: String?,
        textStyle: TextStyle,
        obfuscation: TextObfuscationMode?,
        keyboardOptions: KeyboardOptions,
        onImeAction: () -> Unit,
        trailingIcon: (@Composable () -> Unit)?,
    ) {
        val colors = glassFieldColors()
        val shape = RoundedCornerShape(16.dp)
        val fieldModifier =
            Modifier.fillMaxWidth()
                .background(colors.container, shape)
                .innerShadow(shape, Shadow(8.dp, colors.shade, offset = DpOffset(3.dp, 3.dp)))
                .innerShadow(
                    shape,
                    Shadow(8.dp, colors.light, offset = DpOffset((-3).dp, (-3).dp)),
                )
        val fieldColors =
            TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                errorContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                focusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                cursorColor = MaterialTheme.colorScheme.onSurface,
            )
        Column(modifier) {
            if (obfuscation != null) {
                SecureTextField(
                    state = rememberSyncedTextState(value, onValueChange),
                    modifier = fieldModifier,
                    enabled = enabled,
                    textStyle = textStyle,
                    label = { Text(label) },
                    placeholder = placeholder?.let { { Text(it) } },
                    isError = error != null,
                    textObfuscationMode = obfuscation,
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = KeyboardActionHandler { onImeAction() },
                    trailingIcon = trailingIcon,
                    shape = shape,
                    colors = fieldColors,
                )
            } else {
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = fieldModifier,
                    enabled = enabled,
                    textStyle = textStyle,
                    label = { Text(label) },
                    placeholder = placeholder?.let { { Text(it) } },
                    singleLine = true,
                    isError = error != null,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = KeyboardActions(onAny = { onImeAction() }),
                    trailingIcon = trailingIcon,
                    shape = shape,
                    colors = fieldColors,
                )
            }
            if (error != null) {
                Text(
                    text = error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
