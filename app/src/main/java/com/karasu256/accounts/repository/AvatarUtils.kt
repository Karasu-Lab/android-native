package com.karasu256.accounts.repository

import com.karasu256.karasulab.BuildConfig

object AvatarUtils {
    fun avatarUrl(userId: String?, providerId: String, served: String?): String? {
        if (served == null || providerId == "minecraft" || userId == null) return served
        return "${BuildConfig.CDN_URL}u/profiles/$userId/avatars/$providerId/avatar.png"
    }

    fun defaultAvatarPath(userId: String): String = "u/profiles/$userId/avatars/default/avatar.png"

    fun versionedUrl(path: String, sha256: String): String =
        "${BuildConfig.CDN_URL}$path?v=${sha256.take(16)}"
}
