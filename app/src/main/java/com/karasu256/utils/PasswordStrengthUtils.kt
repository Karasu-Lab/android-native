package com.karasu256.utils

object PasswordStrengthUtils {
    fun level(password: String): Int {
        val score =
            listOf(
                    password.length >= 8,
                    password.any { it in 'A'..'Z' },
                    password.any { it in 'a'..'z' },
                    password.any { it in '0'..'9' },
                    password.any { !it.isLetterOrDigit() || it.code > 127 },
                )
                .count { it }
        return when {
            score <= 1 -> 1
            score <= 2 -> 2
            score <= 4 -> 3
            else -> 4
        }
    }
}
