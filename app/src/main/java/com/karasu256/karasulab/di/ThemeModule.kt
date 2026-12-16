package com.karasu256.karasulab.di

import com.karasu256.theme.AbstractTheme
import com.karasu256.theme.ContainerStyle
import com.karasu256.theme.DefaultTheme
import com.karasu256.theme.LiquidGlassTheme
import com.karasu256.theme.Material3Theme
import dagger.Binds
import dagger.MapKey
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoMap

@MapKey annotation class ThemeKey(val value: ContainerStyle)

@Module
@InstallIn(SingletonComponent::class)
interface ThemeModule {
    @Binds
    @IntoMap
    @ThemeKey(ContainerStyle.MaterialDesign)
    fun material(theme: Material3Theme): AbstractTheme

    @Binds
    @IntoMap
    @ThemeKey(ContainerStyle.Redesigned)
    fun redesigned(theme: DefaultTheme): AbstractTheme

    @Binds
    @IntoMap
    @ThemeKey(ContainerStyle.LiquidGlass)
    fun glass(theme: LiquidGlassTheme): AbstractTheme
}
