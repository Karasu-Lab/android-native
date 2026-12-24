package com.karasu256.auth.internal

import android.content.Context
import android.os.Build
import androidx.room.Room
import com.karasu256.auth.AuthHttpClient
import com.karasu256.auth.internal.local.AppDatabase
import com.karasu256.auth.internal.local.RoomSessionStore
import com.karasu256.auth.internal.local.SessionStore
import com.karasu256.karasulab.BuildConfig
import com.karasu256.utils.OriginInterceptor
import com.karasu256.utils.UserAgentInterceptor
import com.karasu256.utils.logging.HttpErrorLoggingInterceptor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
internal object AuthModule {
    @Provides
    @Singleton
    @AuthHttpClient
    fun provideAuthHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(
                UserAgentInterceptor(
                    "KarasuLab/${BuildConfig.VERSION_NAME} (Linux; Android ${Build.VERSION.RELEASE}; ${Build.MODEL})",
                ),
            )
            .addInterceptor(OriginInterceptor("https://${BuildConfig.AUTH_HOST}"))
            .addInterceptor(HttpErrorLoggingInterceptor())
            .build()

    @Provides
    @Singleton
    fun provideAuthService(
        @AuthHttpClient client: OkHttpClient,
        json: Json,
    ): AuthService =
        Retrofit.Builder()
            .baseUrl("https://${BuildConfig.AUTH_HOST}/")
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AuthService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "app.db").build()
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class AuthBindingModule {
    @Binds @Singleton abstract fun bindSessionStore(store: RoomSessionStore): SessionStore

    @Binds abstract fun bindJwtExpiry(expiry: Base64JwtExpiry): JwtExpiry
}
