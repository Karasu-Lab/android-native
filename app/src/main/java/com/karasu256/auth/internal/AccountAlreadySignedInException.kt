package com.karasu256.auth.internal

internal class AccountAlreadySignedInException(val cookie: SessionCookie) : Exception()
