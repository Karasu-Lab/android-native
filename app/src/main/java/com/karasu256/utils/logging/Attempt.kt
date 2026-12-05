package com.karasu256.utils.logging

import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> attempt(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("Attempt", "Operation failed: $e", e)
        Result.failure(e)
    }
