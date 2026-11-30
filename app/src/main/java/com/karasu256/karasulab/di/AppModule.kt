package com.karasu256.karasulab.di

import android.content.Context
import androidx.room.Room
import com.karasu256.karasulab.BuildConfig
import com.karasu256.karasulab.data.auth.Base64JwtExpiry
import com.karasu256.karasulab.data.auth.JwtExpiry
import com.karasu256.karasulab.data.local.AppDatabase
import com.karasu256.karasulab.data.local.RoomSessionStore
import com.karasu256.karasulab.data.local.SessionStore
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.data.remote.CustomTokenAuthenticator
import com.karasu256.karasulab.data.remote.CustomTokenInterceptor
import com.karasu256.karasulab.logging.HttpErrorLoggingInterceptor
import com.karasu256.karasulab.data.remote.OriginInterceptor
import com.karasu256.karasulab.api.client.ApiClient
import com.karasu256.karasulab.api.client.CdnClient
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AuthHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApiHttpClient

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    private val jsonMediaType = "application/json".toMediaType()

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    @AuthHttpClient
    fun provideAuthHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(OriginInterceptor("https://${BuildConfig.AUTH_HOST}"))
        .addInterceptor(HttpErrorLoggingInterceptor())
        .build()

    @Provides
    @Singleton
    @ApiHttpClient
    fun provideApiHttpClient(
        interceptor: CustomTokenInterceptor,
        authenticator: CustomTokenAuthenticator,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .addInterceptor(HttpErrorLoggingInterceptor())
        .authenticator(authenticator)
        .build()

    @Provides
    @Singleton
    fun provideAuthClient(
        @AuthHttpClient client: OkHttpClient,
        json: Json,
    ): AuthClient = Retrofit.Builder()
        .baseUrl("https://${BuildConfig.AUTH_HOST}/")
        .client(client)
        .addConverterFactory(json.asConverterFactory(jsonMediaType))
        .build()
        .create(AuthClient::class.java)

    @Provides
    @Singleton
    fun provideApiClient(
        @ApiHttpClient client: OkHttpClient,
        json: Json,
    ): ApiClient = Retrofit.Builder()
        .baseUrl("https://${BuildConfig.API_HOST}/api/v1/")
        .client(client)
        .addConverterFactory(json.asConverterFactory(jsonMediaType))
        .build()
        .create(ApiClient::class.java)

    @Provides
    @Singleton
    fun provideCdnClient(
        @ApiHttpClient client: OkHttpClient,
        json: Json,
    ): CdnClient = Retrofit.Builder()
        .baseUrl(BuildConfig.CDN_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory(jsonMediaType))
        .build()
        .create(CdnClient::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "app.db").build()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingModule {
    @Binds
    @Singleton
    abstract fun bindSessionStore(store: RoomSessionStore): SessionStore

    @Binds
    abstract fun bindJwtExpiry(expiry: Base64JwtExpiry): JwtExpiry
}
