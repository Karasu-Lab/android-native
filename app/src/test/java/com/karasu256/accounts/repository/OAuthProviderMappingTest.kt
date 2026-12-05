package com.karasu256.accounts.repository

import com.karasu256.accounts.data.OAuthProvider
import com.karasu256.accounts.data.ProviderColors
import com.karasu256.accounts.data.dto.OAuthProviderColors
import com.karasu256.accounts.data.dto.OAuthProviderResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class OAuthProviderMappingTest {
    @Test
    fun mapsProviderDtosToDomainModelsGenerically() {
        val response =
            OAuthProviderResponse(
                id = "github",
                label = "GitHub",
                kind = "social",
                signIn = true,
                link = true,
                backgroundColor = OAuthProviderColors(default = "#fff", dark = "#000"),
                foregroundColor = OAuthProviderColors(default = "#000", dark = "#fff"),
                iconUrl = "https://api.example.com/github.svg",
            )

        assertEquals(
            OAuthProvider(
                id = "github",
                label = "GitHub",
                kind = "social",
                signIn = true,
                link = true,
                backgroundColor = ProviderColors(default = "#fff", dark = "#000"),
                foregroundColor = ProviderColors(default = "#000", dark = "#fff"),
                iconUrl = "https://api.example.com/github.svg",
            ),
            response.toModel(),
        )
    }
}
