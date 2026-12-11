package com.karasu256.utils

object ColorUtils {
    fun parseOrNull(hex: String): Int? =
        try {
            android.graphics.Color.parseColor(hex)
        } catch (error: IllegalArgumentException) {
            null
        }
}
