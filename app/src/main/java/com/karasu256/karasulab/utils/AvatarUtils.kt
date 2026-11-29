package com.karasu256.karasulab.utils

import com.karasu256.karasulab.BuildConfig

object AvatarUtils {
    fun avatarUrl(userId: String?, providerId: String, served: String?): String? {
        if (served == null || providerId == "minecraft" || userId == null) return served
        return "${BuildConfig.CDN_URL}u/profiles/$userId/avatars/$providerId/avatar.png"
    }
}
