package com.karasu256.auth

import com.karasu256.auth.model.SignInResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthFlowTest {
    private val fixture = AuthFixture()
    private val session = fixture.session

    @Test
    fun signInStoresTheSessionAndMarksTheUserSignedIn() =
        runBlocking<Unit> {
            assertFalse(session.isSignedIn.first())

            fixture.signIn("alice", "alice-cookie")

            assertTrue(session.isSignedIn.first())
            assertEquals("alice", session.activeAccountId())
            assertEquals("$sessionCookieName=alice-cookie", session.cookieHeader())
        }

    @Test
    fun rejectedCredentialsLeaveTheUserSignedOut() =
        runBlocking<Unit> {
            fixture.service.signInResponse = { response(code = 401) }

            assertEquals(
                SignInResult.Rejected(401, null),
                fixture.authClient.signInWithGoogle("id-token"),
            )
            assertFalse(session.isSignedIn.first())
        }

    @Test
    fun addingAKnownAccountRevokesTheNewSession() =
        runBlocking<Unit> {
            fixture.signIn("alice", "alice-cookie")
            fixture.service.users["second-cookie"] = "alice"
            fixture.service.signInResponse = { response(cookie = "second-cookie") }

            val result = fixture.authClient.signInWithGoogle("id-token", rejectKnown = true)

            assertEquals(SignInResult.AccountAlreadySignedIn, result)
            assertEquals(listOf("second-cookie"), fixture.service.signedOut)
            assertEquals("$sessionCookieName=alice-cookie", session.cookieHeader())
        }

    @Test
    fun switchesBetweenAccountsAndFallsBackAfterSignOut() =
        runBlocking<Unit> {
            fixture.signIn("alice", "alice-cookie")
            fixture.signIn("bob", "bob-cookie")
            assertEquals(2, session.accounts.first().size)

            assertTrue(session.switchTo("alice"))
            assertEquals("alice", session.activeAccountId())

            session.signOutActive()

            assertEquals("bob", session.activeAccountId())
            assertEquals(listOf("alice-cookie"), fixture.service.signedOut)
        }

    @Test
    fun signOutAllRevokesEveryAccount() =
        runBlocking<Unit> {
            fixture.signIn("alice", "alice-cookie")
            fixture.signIn("bob", "bob-cookie")

            session.signOutAll()

            assertFalse(session.isSignedIn.first())
            assertNull(session.activeAccountId())
            assertEquals(listOf("alice-cookie", "bob-cookie"), fixture.service.signedOut)
        }

    @Test
    fun theCurrentSessionCannotBeRevoked() =
        runBlocking<Unit> {
            fixture.signIn("alice", "alice-cookie")

            val sessions = session.activeSessions()

            assertFalse(session.revokeSession(sessions.single { it.current }))
            assertTrue(session.revokeSession(sessions.single { !it.current }))
        }

    @Test
    fun nativeOAuthCallbackSignsInOnlyOnce() =
        runBlocking<Unit> {
            fixture.service.users["first"] = "alice"
            fixture.oauthClient.startSignIn("github")
            val state = "native-state-1234567890"
            fixture.stateStore.save(state, "github", rejectKnown = false)
            val callback =
                "karasulab://api/auth/callback/github?state=$state&token=token.signature1"

            assertEquals(SignInResult.Success, fixture.oauthClient.completeCallback(callback))
            assertEquals("alice", session.activeAccountId())
            assertEquals(SignInResult.Failed, fixture.oauthClient.completeCallback(callback))
        }
}
