package com.karasu256.utils.logging

interface LogSink {
    fun log(message: String)

    fun recordException(throwable: Throwable)
}
