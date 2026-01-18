package com.example.skeleton.Model.Retrofit.TokenHandlers

import com.example.skeleton.Model.Retrofit.AuthAPIs
import kotlinx.coroutines.runBlocking
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.Authenticator


class TokenAuthenticator(
    private val useTokens: TokenStore,    // TokenStore interface for managing tokens
    private val auth: AuthAPIs
) :    // Source for internal token refresh requests
    Authenticator {
    override fun authenticate(
        route: Route?,
        response: Response
    ): Request? {   // Handles the authentication process
        val refreshToken = useTokens.getRefreshToken() ?: return null    // Get the refresh token

        if (responseCount(response) >= 2) {  // Check if refresh has failed more than twice
            useTokens.logout()
            return null    // Cancel the request if too many attempts
        }

        return try {
//            val newTokens = runBlocking {  // Request new access and refresh tokens internally
//                auth.refresh(RefreshRequest(refreshToken))
//            }

//            useTokens.storeTokens(
//                newTokens.accessToken,
//                newTokens.refreshToken
//            )  // Save the new tokens
            response.request.newBuilder()
//                .header(   // Retry the failed request with the new access token
//                    "Authorization",
//                    "Bearer ${newTokens.accessToken}")
                .build()
        } catch (e: Exception) {  // Cancel the request if the network fails
            useTokens.logout()
            null
        }
    }

    private fun responseCount(response: Response): Int {    // Counts the number of failed authentication attempts
        var count = 1
        var priorResponse = response.priorResponse
        while (priorResponse != null) {
            count++
            priorResponse = priorResponse.priorResponse
        }
        return count
    }
}