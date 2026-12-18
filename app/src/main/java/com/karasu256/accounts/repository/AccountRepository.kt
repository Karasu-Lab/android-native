package com.karasu256.accounts.repository

import com.karasu256.accounts.data.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    val accounts: Flow<List<Account>>

    suspend fun refresh()
}
