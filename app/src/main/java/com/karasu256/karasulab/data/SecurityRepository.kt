package com.karasu256.karasulab.data

import com.karasu256.karasulab.data.auth.ActiveSessionCookie
import com.karasu256.karasulab.api.client.AuthClient
import com.karasu256.karasulab.api.client.ChangePasswordRequest
import com.karasu256.karasulab.api.client.DeleteUserRequest
import com.karasu256.karasulab.api.client.SetPasswordRequest
import com.karasu256.karasulab.errors.apiCall
import com.karasu256.karasulab.errors.ensureSuccess
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRepository @Inject constructor(
    private val authClient: AuthClient,
    private val sessionCookie: ActiveSessionCookie,
    private val accountRepository: AccountRepository,
) {
    suspend fun settings(): SecuritySettings {
        val response = apiCall { authClient.securitySettings(sessionCookie.header()) }
        return SecuritySettings(
            hasPassword = response.hasPassword,
            passkeys = response.passkeys.map {
                Passkey(
                    id = it.id,
                    name = it.name,
                    createdOn = it.createdAt?.take(10)
                )
            },
        )
    }

    suspend fun changePassword(currentPassword: String, newPassword: String) {
        authClient.changePassword(
            sessionCookie.header(),
            ChangePasswordRequest(currentPassword, newPassword)
        ).ensureSuccess()
    }

    suspend fun setPassword(newPassword: String) {
        authClient.setPassword(sessionCookie.header(), SetPasswordRequest(newPassword)).ensureSuccess()
    }

    suspend fun deleteAccount(password: String?) {
        authClient.deleteUser(sessionCookie.header(), DeleteUserRequest(password)).ensureSuccess()
        accountRepository.signOutActive()
    }
}
