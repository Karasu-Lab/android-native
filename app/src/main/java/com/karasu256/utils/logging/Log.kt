package com.karasu256.utils.logging

object Log {
    @Volatile private var sink: LogSink? = null

    fun install(logSink: LogSink) {
        sink = logSink
    }

    fun v(tag: String, msg: String): Int = android.util.Log.v(tag, msg).also { forward(msg) }

    fun v(tag: String, msg: String, tr: Throwable): Int =
        android.util.Log.v(tag, msg, tr).also { forward(msg, tr) }

    fun d(tag: String, msg: String): Int = android.util.Log.d(tag, msg).also { forward(msg) }

    fun d(tag: String, msg: String, tr: Throwable): Int =
        android.util.Log.d(tag, msg, tr).also { forward(msg, tr) }

    fun i(tag: String, msg: String): Int = android.util.Log.i(tag, msg).also { forward(msg) }

    fun i(tag: String, msg: String, tr: Throwable): Int =
        android.util.Log.i(tag, msg, tr).also { forward(msg, tr) }

    fun w(tag: String, msg: String): Int = android.util.Log.w(tag, msg).also { forward(msg) }

    fun w(tag: String, msg: String, tr: Throwable): Int =
        android.util.Log.w(tag, msg, tr).also { forward(msg, tr) }

    fun w(tag: String, tr: Throwable): Int = android.util.Log.w(tag, tr).also { forward(null, tr) }

    fun e(tag: String, msg: String): Int = android.util.Log.e(tag, msg).also { forward(msg) }

    fun e(tag: String, msg: String, tr: Throwable): Int =
        android.util.Log.e(tag, msg, tr).also { forward(msg, tr) }

    fun wtf(tag: String, msg: String): Int = android.util.Log.wtf(tag, msg).also { forward(msg) }

    fun wtf(tag: String, msg: String, tr: Throwable): Int =
        android.util.Log.wtf(tag, msg, tr).also { forward(msg, tr) }

    private fun forward(msg: String?, tr: Throwable? = null) {
        val current = sink ?: return
        msg?.let(current::log)
        tr?.let(current::recordException)
    }
}
