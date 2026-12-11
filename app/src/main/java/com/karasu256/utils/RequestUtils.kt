package com.karasu256.utils

import okhttp3.Request

fun Request.withBearer(token: String): Request =
    newBuilder().header("Authorization", "Bearer $token").build()
