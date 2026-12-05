package com.karasu256.auth.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class NativeOAuthCallbackUriTest {
    @Test
    fun createsProviderCallbackUrl() {
        val state = "native-state-1234567890"

        assertEquals(
            "karasulab://api/auth/callback/github?state=$state",
            NativeOAuthCallbackUri.callback("github", state),
        )
    }

    @Test
    fun parsesOneTimeTokenAndRejectsMismatchedOrDuplicateState() {
        val state = "native-state-1234567890"
        val callback =
            NativeOAuthCallbackUri.parse(
                "karasulab://api/auth/callback/github?state=$state&token=token.signature1",
            )

        assertNotNull(callback)
        assertEquals("github", callback?.providerId)
        assertEquals(state, callback?.state)
        assertEquals("token.signature1", callback?.token)
        val linkedCallback =
            NativeOAuthCallbackUri.parse(
                "karasulab://api/auth/callback/github?state=$state&linked=github",
            )
        assertEquals("github", linkedCallback?.linked)
        assertNull(
            NativeOAuthCallbackUri.parse("karasulab://attacker/auth/callback/github?state=$state"),
        )
        assertNull(
            NativeOAuthCallbackUri.parse(
                "karasulab://api/auth/callback/github?state=$state&state=$state",
            ),
        )
        assertFalse(NativeOAuthCallbackUri.newState().contains("="))
    }
}
