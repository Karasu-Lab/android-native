package com.karasu256.auth.credential

enum class PasskeyFailure {
    NoCredential,
    NoCreateOption,
    ProviderUnavailable,
    Interrupted,
    Unsupported,
    Rejected,
    NotRegistered,
    Unexpected,
}

class PasskeyException(val failure: PasskeyFailure, cause: Throwable? = null) : Exception(cause)
