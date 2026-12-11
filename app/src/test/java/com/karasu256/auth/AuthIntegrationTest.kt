package com.karasu256.auth

import android.app.Application
import androidx.room.Room
import com.karasu256.auth.internal.ActiveSessionCookie
import com.karasu256.auth.internal.AuthService
import com.karasu256.auth.internal.Base64JwtExpiry
import com.karasu256.auth.internal.SessionTokenExchanger
import com.karasu256.auth.internal.SignInCompleter
import com.karasu256.auth.internal.local.AppDatabase
import com.karasu256.auth.internal.local.RoomSessionStore
import com.karasu256.auth.model.SignInResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okhttp3.MediaType.Companion.toMediaType
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class AuthIntegrationTest {
    private val server = MockWebServer()
    private val json = Json { ignoreUnknownKeys = true }
    private val signedOut = mutableListOf<String>()
    private var nextUser = "alice"
    private lateinit var database: AppDatabase
    private lateinit var authClient: AuthClient
    private lateinit var session: Session

    @Before
    fun setUp() {
        server.dispatcher =
            object : Dispatcher() {
                override fun dispatch(request: RecordedRequest): MockResponse {
                    val user = request.headers["Cookie"]?.substringAfter('=')
                    return when (request.url.encodedPath) {
                        "/api/auth/sign-in/social" ->
                            MockResponse.Builder()
                                .addHeader(
                                    "Set-Cookie",
                                    "$sessionCookieName=$nextUser; Path=/; Max-Age=3600",
                                )
                                .body("{}")
                                .build()
                        "/api/auth/get-session" ->
                            MockResponse.Builder()
                                .addHeader("set-auth-jwt", "jwt-$user")
                                .body("""{"user":{"id":"$user","email":"$user@example.com"}}""")
                                .build()
                        "/api/auth/sign-out" -> {
                            signedOut += user.orEmpty()
                            MockResponse.Builder().body("{}").build()
                        }
                        else -> MockResponse.Builder().code(404).build()
                    }
                }
            }
        server.start()
        val service =
            Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(AuthService::class.java)
        database =
            Room.inMemoryDatabaseBuilder(
                    RuntimeEnvironment.getApplication(),
                    AppDatabase::class.java,
                )
                .build()
        val store = RoomSessionStore(database)
        val exchanger = SessionTokenExchanger(service, store, Base64JwtExpiry(json), json)
        authClient = AuthClient(service, store, SignInCompleter(service, exchanger), json)
        session =
            Session(
                service,
                store,
                exchanger,
                ActiveSessionCookie(store),
                { error("not used") },
                { error("not used") },
            )
    }

    @After
    fun tearDown() {
        database.close()
        server.close()
    }

    private suspend fun signIn(user: String): SignInResult {
        nextUser = user
        return authClient.signInWithGoogle("id-token")
    }

    @Test
    fun signInSwitchAndSignOutThroughHttpAndRoom() =
        runBlocking<Unit> {
            assertEquals(SignInResult.Success, signIn("alice"))
            assertEquals(SignInResult.Success, signIn("bob"))
            assertEquals("bob", session.activeAccountId())
            assertEquals(2, session.accounts.first().size)

            assertTrue(session.switchTo("alice"))
            assertEquals("$sessionCookieName=alice", session.cookieHeader())

            session.signOutActive()
            assertEquals("bob", session.activeAccountId())

            session.signOutAll()
            assertFalse(session.isSignedIn.first())
            assertEquals(listOf("alice", "bob"), signedOut)
        }
}
