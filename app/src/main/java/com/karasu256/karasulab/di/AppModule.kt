package com.karasu256.karasulab.di

import com.karasu256.accounts.api.AccountClient
import com.karasu256.accounts.api.ApiClient
import com.karasu256.accounts.api.ApiHttpClient
import com.karasu256.accounts.api.CdnClient
import com.karasu256.auth.AuthHttpClient
import com.karasu256.auth.Session
import com.karasu256.karasulab.BuildConfig
import com.karasu256.utils.logging.HttpErrorLoggingInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    private val jsonMediaType = "application/json".toMediaType()

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    @ApiHttpClient
    fun provideApiHttpClient(session: Session): OkHttpClient =
        session
            .authenticate(OkHttpClient.Builder())
            .addInterceptor(HttpErrorLoggingInterceptor())
            .build()

    @Provides
    @Singleton
    fun provideAccountClient(
        @AuthHttpClient client: OkHttpClient,
        json: Json,
    ): AccountClient =
        Retrofit.Builder()
            .baseUrl("https://${BuildConfig.AUTH_HOST}/")
            .client(client)
            .addConverterFactory(json.asConverterFactory(jsonMediaType))
            .build()
            .create(AccountClient::class.java)

    @Provides
    @Singleton
    fun provideApiClient(
        @ApiHttpClient client: OkHttpClient,
        json: Json,
    ): ApiClient =
        Retrofit.Builder()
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
    ): CdnClient =
        Retrofit.Builder()
            .baseUrl(BuildConfig.CDN_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory(jsonMediaType))
            .build()
            .create(CdnClient::class.java)
}
