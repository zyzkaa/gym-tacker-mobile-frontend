package pl.edu.wat.network

import java.time.Instant

interface TokenStore {
    var accessToken : String?
    var accessTokenExpiresAt: Instant?
    var refreshToken : String?
    var refreshTokenExpiresAt: Instant?

    fun isAccessTokenValid(seconds: Long = 30): Boolean =
        accessToken != null && accessTokenExpiresAt?.isAfter(Instant.now().plusSeconds(seconds)) == true
}