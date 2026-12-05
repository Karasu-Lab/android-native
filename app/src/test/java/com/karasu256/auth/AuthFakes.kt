package com.karasu256.auth

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.karasu256.auth.dto.EmailChallengeRequest
import com.karasu256.auth.dto.OAuthLinkRequest
import com.karasu256.auth.dto.OneTimeTokenRequest
import com.karasu256.auth.dto.PasskeyVerifyRequest
import com.karasu256.auth.dto.RevokeSessionRequest
import com.karasu256.auth.dto.SessionEntryResponse
import com.karasu256.auth.dto.SocialSignInRequest
import com.karasu256.auth.dto.VerifyOtpRequest
import com.karasu256.auth.internal.ActiveSessionCookie
import com.karasu256.auth.internal.AuthService
import com.karasu256.auth.internal.JwtExpiry
import com.karasu256.auth.internal.NativeOAuthStateStore
import com.karasu256.auth.internal.OAuthCallbackHub
import com.karasu256.auth.internal.OAuthRedirect
import com.karasu256.auth.internal.SessionTokenExchanger
import com.karasu256.auth.internal.SignInCompleter
import com.karasu256.auth.internal.local.AccountEntity
import com.karasu256.auth.internal.local.AuthTokenEntity
import com.karasu256.auth.internal.local.SessionStore
import com.karasu256.karasulab.BuildConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

val sessionCookieName = "${BuildConfig.COOKIE_PREFIX}.session_token"

fun response(
    code: Int = 200,
    body: String = "{}",
    cookie: String? = null,
    jwt: String? = null,
): Response<ResponseBody> {
    val raw =
        okhttp3.Response.Builder()
            .request(Request.Builder().url("https://auth.example.com/").build())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("message")
            .apply {
                if (cookie != null)
                    addHeader("Set-Cookie", "$sessionCookieName=$cookie; Path=/; Max-Age=3600")
                if (jwt != null) addHeader("set-auth-jwt", jwt)
            }
            .build()
    return if (code in 200..299) Response.success(body.toResponseBody(), raw)
    else Response.error(body.toResponseBody(), raw)
}

internal class FakeAuthService : AuthService {
    val signedOut = mutableListOf<String>()
    val users = mutableMapOf<String, String>()
    var signInResponse: () -> Response<ResponseBody> = { response(cookie = "first") }
    var oneTimeTokenResponse: () -> Response<ResponseBody> = { response(cookie = "first") }

    override suspend fun getSession(cookie: String): Response<ResponseBody> {
        val id = users[cookie.substringAfter('=')] ?: return response(code = 401)
        return response(
            body = """{"user":{"id":"$id","email":"$id@example.com"}}""",
            jwt = "jwt-$id",
        )
    }

    override suspend fun signInSocial(body: SocialSignInRequest) = signInResponse()

    override suspend fun verifyOneTimeToken(state: String, body: OneTimeTokenRequest) =
        oneTimeTokenResponse()

    override suspend fun startOAuthLink(cookie: String, body: OAuthLinkRequest) =
        response(body = """{"url":"https://provider.example.com/link"}""")

    override suspend fun startOAuthSignIn(body: OAuthLinkRequest) =
        response(body = """{"url":"https://provider.example.com/sign-in"}""")

    override suspend fun lookupSignIn(email: String) = response(body = """{"hasPasskey":true}""")

    override suspend fun startEmailChallenge(body: EmailChallengeRequest) =
        response(cookie = "challenge")

    override suspend fun verifyEmailOtp(cookie: String, body: VerifyOtpRequest) = signInResponse()

    override suspend fun generatePasskeyAuthenticateOptions() = response()

    override suspend fun verifyPasskeyAuthentication(cookie: String, body: PasskeyVerifyRequest) =
        signInResponse()

    override suspend fun signOut(cookie: String, body: JsonObject): Response<ResponseBody> {
        signedOut += cookie.substringAfter('=')
        return response()
    }

    override suspend fun listSessions(cookie: String) =
        listOf(
            SessionEntryResponse(
                id = "current",
                token = cookie.substringAfter('='),
                createdAt = "2026-01-01",
            ),
            SessionEntryResponse(id = "other", token = "other-token", createdAt = "2026-01-01"),
        )

    override suspend fun revokeSession(cookie: String, body: RevokeSessionRequest) = response()
}

internal class FakeSessionStore : SessionStore {
    private val tokenState = MutableStateFlow<AuthTokenEntity?>(null)
    private val accountState = MutableStateFlow<List<AccountEntity>>(emptyList())

    override val token: Flow<AuthTokenEntity?> = tokenState

    override val accounts: Flow<List<AccountEntity>> = accountState

    override val activeAccount: Flow<AccountEntity?> = accountState.map { list ->
        list.firstOrNull { it.isActive }
    }

    override suspend fun currentToken() = tokenState.value

    override suspend fun currentAccount() = accountState.value.firstOrNull { it.isActive }

    override suspend fun account(id: String) = accountState.value.firstOrNull { it.id == id }

    override suspend fun allAccounts() = accountState.value

    override suspend fun saveSession(token: AuthTokenEntity, account: AccountEntity) {
        accountState.value =
            accountState.value.filterNot { it.id == account.id }.map { it.copy(isActive = false) } +
                account
        tokenState.value = token
    }

    override suspend fun updateProfile(id: String, name: String?, image: String?) {
        accountState.value =
            accountState.value.map { if (it.id == id) it.copy(name = name, image = image) else it }
    }

    override suspend fun updateEmailVerified(id: String, emailVerified: Boolean) {
        accountState.value =
            accountState.value.map {
                if (it.id == id) it.copy(emailVerified = emailVerified) else it
            }
    }

    override suspend fun removeAccount(id: String) {
        accountState.value = accountState.value.filterNot { it.id == id }
    }

    override suspend fun clearActive() {
        accountState.value = accountState.value.filterNot { it.isActive }
        tokenState.value = null
    }

    override suspend fun clear() {
        accountState.value = emptyList()
        tokenState.value = null
    }
}

private class MemoryPreferences : SharedPreferences {
    private val values = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = values

    override fun getString(key: String, defValue: String?) = values[key] as String? ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: MutableSet<String>?) =
        values[key] as MutableSet<String>? ?: defValues

    override fun getInt(key: String, defValue: Int) = values[key] as Int? ?: defValue

    override fun getLong(key: String, defValue: Long) = values[key] as Long? ?: defValue

    override fun getFloat(key: String, defValue: Float) = values[key] as Float? ?: defValue

    override fun getBoolean(key: String, defValue: Boolean) = values[key] as Boolean? ?: defValue

    override fun contains(key: String) = key in values

    override fun edit(): SharedPreferences.Editor =
        object : SharedPreferences.Editor {
            override fun putString(key: String, value: String?) = apply { values[key] = value }

            override fun putStringSet(key: String, value: MutableSet<String>?) = apply {
                values[key] = value
            }

            override fun putInt(key: String, value: Int) = apply { values[key] = value }

            override fun putLong(key: String, value: Long) = apply { values[key] = value }

            override fun putFloat(key: String, value: Float) = apply { values[key] = value }

            override fun putBoolean(key: String, value: Boolean) = apply { values[key] = value }

            override fun remove(key: String) = apply { values.remove(key) }

            override fun clear() = apply { values.clear() }

            override fun commit() = true

            override fun apply() = Unit
        }

    override fun registerOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(
        listener: SharedPreferences.OnSharedPreferenceChangeListener,
    ) = Unit
}

private class MemoryContext : ContextWrapper(null) {
    private val preferences = MemoryPreferences()

    override fun getSharedPreferences(name: String?, mode: Int): SharedPreferences = preferences

    override fun getApplicationContext(): Context = this
}

internal class AuthFixture {
    val service = FakeAuthService()
    val store = FakeSessionStore()
    private val json = Json { ignoreUnknownKeys = true }
    private val exchanger =
        SessionTokenExchanger(service, store, JwtExpiry { Long.MAX_VALUE }, json)
    private val completer = SignInCompleter(service, exchanger)
    private val cookie = ActiveSessionCookie(store)
    val stateStore = NativeOAuthStateStore(MemoryContext())

    val authClient = AuthClient(service, store, completer, json)
    val oauthClient =
        OAuthClient(
            service,
            exchanger,
            cookie,
            stateStore,
            json,
            OAuthRedirect(service),
            completer,
            OAuthCallbackHub(),
        )
    val session =
        Session(
            service,
            store,
            exchanger,
            cookie,
            { error("not used") },
            { error("not used") },
        )

    suspend fun signIn(id: String, cookieValue: String) {
        service.users[cookieValue] = id
        service.signInResponse = { response(cookie = cookieValue) }
        authClient.signInWithGoogle("id-token")
    }
}
