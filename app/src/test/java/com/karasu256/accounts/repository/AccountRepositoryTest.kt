package com.karasu256.accounts.repository

import com.karasu256.accounts.api.ApiClient
import com.karasu256.accounts.data.dto.MetaResponse
import com.karasu256.accounts.data.dto.OAuthProvidersResponse
import com.karasu256.accounts.data.dto.ProfileResponse
import com.karasu256.accounts.data.dto.StoreAvatarRequest
import com.karasu256.accounts.data.dto.StoredAvatarResponse
import com.karasu256.accounts.data.dto.UploadVerifyRequest
import com.karasu256.accounts.data.dto.UploadVerifyResponse
import com.karasu256.auth.AuthFixture
import com.karasu256.utils.http.ServerVersion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response

private class FakeApiClient(var profile: ProfileResponse) : ApiClient {
    var profileCalls = 0

    override suspend fun profile(): ProfileResponse {
        profileCalls++
        return profile
    }

    override suspend fun oauthProviders(usage: String): OAuthProvidersResponse = error("unused")

    override suspend fun meta(): MetaResponse = error("unused")

    override suspend fun serverVersion(): ServerVersion = error("unused")

    override suspend fun verifyUpload(body: UploadVerifyRequest): UploadVerifyResponse =
        error("unused")

    override suspend fun storeAvatar(
        userId: String,
        body: StoreAvatarRequest,
    ): StoredAvatarResponse = error("unused")

    override suspend fun deleteAvatar(userId: String): Response<ResponseBody> = error("unused")
}

class AccountRepositoryTest {
    private val fixture = AuthFixture()
    private val api =
        FakeApiClient(ProfileResponse("alice", "Alice", "https://cdn.example.com/alice.png"))
    private val repository: AccountRepository = DefaultAccountRepository(api, fixture.session)

    @Test
    fun observingAccountsLoadsTheActiveAccountIcon() =
        runBlocking<Unit> {
            fixture.signIn("alice", "alice-cookie")
            assertNull(fixture.session.accounts.first().single().image)

            val loaded = withTimeout(5_000) { repository.accounts.first { it.single().image != null } }

            assertEquals("https://cdn.example.com/alice.png", loaded.single().image)
            assertEquals("Alice", loaded.single().name)
        }

    @Test
    fun switchingAccountsLoadsTheNewActiveAccountIcon() =
        runBlocking<Unit> {
            fixture.signIn("alice", "alice-cookie")
            fixture.signIn("bob", "bob-cookie")
            api.profile = ProfileResponse("bob", "Bob", "https://cdn.example.com/bob.png")

            val loaded =
                withTimeout(5_000) {
                    repository.accounts.first { list ->
                        list.firstOrNull { it.isActive }?.image != null
                    }
                }

            assertEquals("bob", loaded.first { it.isActive }.id)
            assertEquals("https://cdn.example.com/bob.png", loaded.first { it.isActive }.image)
        }
}
