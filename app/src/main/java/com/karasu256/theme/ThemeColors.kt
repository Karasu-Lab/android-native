package com.karasu256.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.karasu256.theme.components.BackdropColors
import com.karasu256.theme.components.GlassButtonColors
import com.karasu256.theme.components.SheetColors
import com.karasu256.theme.components.SwitchColors
import com.karasu256.theme.components.TextFieldColors
import com.karasu256.theme.screens.AccountSheetColors

@Immutable
data class ComponentColors(
    val backdrop: BackdropColors,
    val glassButton: GlassButtonColors,
    val switch: SwitchColors,
    val textField: TextFieldColors,
    val sheet: SheetColors,
)

@Immutable
data class ScreenColors(
    val accountSheet: AccountSheetColors,
)

@Immutable
data class ThemeColors(
    val isDark: Boolean,
    val colorScheme: ColorScheme,
    val components: ComponentColors,
    val screens: ScreenColors,
)

abstract class AbstractTheme(val widgets: ThemeWidgets) {
    open fun light(): ThemeColors = themeColors(isDark = false, colorScheme = lightScheme)

    open fun dark(): ThemeColors = themeColors(isDark = true, colorScheme = darkScheme)
}

private val glassShade = Color(0xFF2E2E6E).copy(alpha = 0.45f)
private val glassHighlight = Color.White.copy(alpha = 0.6f)
private val glassFill = Color.White.copy(alpha = 0.16f)

internal fun themeColors(isDark: Boolean, colorScheme: ColorScheme, sheetScrim: Color? = null) =
    ThemeColors(
        isDark = isDark,
        colorScheme = colorScheme,
        components =
            ComponentColors(
                backdrop = BackdropColors(gradient = listOf(Color(0xFFE7AFE7), Color(0xFF5C5CAE))),
                glassButton = GlassButtonColors(highlight = glassHighlight, shade = glassShade),
                switch = SwitchColors(uncheckedTrack = glassFill, shade = glassShade),
                textField =
                    TextFieldColors(
                        container = glassFill,
                        shade = glassShade,
                        light = glassHighlight,
                    ),
                sheet = SheetColors(scrim = sheetScrim),
            ),
        screens =
            ScreenColors(
                accountSheet = AccountSheetColors(activeBorder = Color(0xFF93E7E1)),
            ),
    )

val LocalThemeColors = staticCompositionLocalOf {
    themeColors(isDark = false, colorScheme = lightScheme)
}
