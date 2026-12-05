package com.karasu256.utils

import java.io.IOException
import kotlinx.coroutines.runBlocking

fun <T> blockingIo(block: suspend () -> T): T =
    try {
        runBlocking { block() }
    } catch (e: IOException) {
        throw e
    } catch (e: Exception) {
        throw IOException(e)
    }
