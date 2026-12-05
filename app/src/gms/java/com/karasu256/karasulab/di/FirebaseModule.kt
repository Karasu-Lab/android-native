package com.karasu256.karasulab.di

import com.karasu256.auth.firebase.CrashlyticsLogSink
import com.karasu256.auth.firebase.FirebaseRepository
import com.karasu256.auth.firebase.GmsFirebaseRepository
import com.karasu256.utils.logging.LogSink
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FirebaseModule {
    @Binds
    @Singleton
    abstract fun bindFirebaseRepository(repository: GmsFirebaseRepository): FirebaseRepository

    @Binds
    @Singleton
    abstract fun bindLogSink(sink: CrashlyticsLogSink): LogSink
}
