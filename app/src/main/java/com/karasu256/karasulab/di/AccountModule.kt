package com.karasu256.karasulab.di

import com.karasu256.accounts.repository.AccountRepository
import com.karasu256.accounts.repository.DefaultAccountRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AccountModule {
    @Binds @Singleton fun bindAccountRepository(repository: DefaultAccountRepository): AccountRepository
}
