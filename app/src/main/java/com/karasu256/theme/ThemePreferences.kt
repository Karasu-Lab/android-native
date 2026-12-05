package com.karasu256.theme

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class ThemePreferences @Inject constructor(@ApplicationContext context: Context) {
    private val preferences = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    private val stored = preferences.getString("container_style", null)
    private val selection =
        MutableStateFlow(
            ContainerStyle.entries.firstOrNull { it.name == stored }
                ?: ContainerStyle.MaterialDesign,
        )
    val style = selection.asStateFlow()

    fun select(style: ContainerStyle) {
        preferences.edit().putString("container_style", style.name).apply()
        selection.value = style
    }
}
