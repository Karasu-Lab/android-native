package com.karasu256.karasulab.errors

import com.karasu256.karasulab.data.remote.SessionCookie

class AccountAlreadySignedInException(val cookie: SessionCookie) : Exception()
