package com.karasu256.utils

import kotlinx.coroutines.runBlocking
import java.io.IOException

fun <T> blockingIo(block: suspend () -> T): T = try {
    runBlocking { block() }
} catch (e: IOException) {
    throw e
} catch (e: Exception) {
    throw IOException(e)
}
