package com.karasu256.accounts.repository

import com.karasu256.accounts.api.AccountClient
import com.karasu256.accounts.data.Passkey
import com.karasu256.accounts.data.SecuritySettings
import com.karasu256.accounts.data.dto.ChangePasswordRequest
import com.karasu256.accounts.data.dto.DeleteUserRequest
import com.karasu256.accounts.data.dto.SetPasswordRequest
import com.karasu256.auth.Session
import com.karasu256.utils.http.apiCall
import com.karasu256.utils.http.ensureSuccess
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityRepository
@Inject
constructor(
    private val accountClient: AccountClient,
    private val session: Session,
) {
    suspend fun settings(): SecuritySettings {
        val response = apiCall { accountClient.securitySettings(session.cookieHeader()) }
        return SecuritySettings(
            hasPassword = response.hasPassword,
            passkeys =
                response.passkeys.map {
                    Passkey(
                        id = it.id,
                        name = it.name,
                        createdOn = it.createdAt?.take(10),
                    )
                },
        )
    }

    suspend fun changePassword(currentPassword: String, newPassword: String) {
        accountClient
            .changePassword(
                session.cookieHeader(),
                ChangePasswordRequest(currentPassword, newPassword),
            )
            .ensureSuccess()
    }

    suspend fun setPassword(newPassword: String) {
        accountClient
            .setPassword(session.cookieHeader(), SetPasswordRequest(newPassword))
            .ensureSuccess()
    }

    suspend fun deleteAccount(password: String?) {
        accountClient
            .deleteUser(session.cookieHeader(), DeleteUserRequest(password))
            .ensureSuccess()
        session.signOutActive()
    }
}
