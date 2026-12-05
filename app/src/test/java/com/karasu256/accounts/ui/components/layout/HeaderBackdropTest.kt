package com.karasu256.accounts.ui.components.layout

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import org.junit.Assert.assertEquals
import org.junit.Test

class HeaderBackdropTest {
    @Test
    fun glassHeaderPreservesBackdropAtFirstVisibleRow() {
        val gradient = Color(0xFFE7AFE7)
        val item = Color(0xFFB998CA)
        for (surface in listOf(Color.Black, Color.White)) {
            for (blur in listOf(false, true)) {
                val overlay = headerSurfaceColor(true, blur, surface)
                for (itemTop in -1..1) {
                    val backdropAtTop = if (itemTop <= 0) item else gradient
                    assertEquals(
                        "itemTop=$itemTop blur=$blur surface=$surface",
                        backdropAtTop,
                        overlay.compositeOver(backdropAtTop),
                    )
                }
            }
        }
    }
}
