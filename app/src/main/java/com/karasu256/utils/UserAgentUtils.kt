package com.karasu256.utils

object UserAgentUtils {
    fun platformOf(userAgent: String?): String? =
        when {
            userAgent == null -> null
            "Android" in userAgent -> "Android"
            "iPhone" in userAgent || "iPad" in userAgent -> "iOS"
            "Windows" in userAgent -> "Windows"
            "Mac OS X" in userAgent -> "macOS"
            "Linux" in userAgent -> "Linux"
            else -> null
        }

    fun browserOf(userAgent: String?): String? =
        when {
            userAgent == null -> null
            "Edg/" in userAgent -> "Edge"
            "Firefox/" in userAgent -> "Firefox"
            "Chrome/" in userAgent -> "Chrome"
            "Safari/" in userAgent -> "Safari"
            else -> null
        }
}
