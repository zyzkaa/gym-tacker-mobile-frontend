package pl.edu.wat.network

import pl.edu.wat.data.LoginResponse
import java.time.Clock
import java.time.Instant

class InMemoryTokenStore : TokenStore {
    @Volatile override var accessToken : String? = null
    @Volatile override var refreshToken : String? = null
    @Volatile override var accessTokenExpiresAt: Instant? = null
    @Volatile override var refreshTokenExpiresAt: Instant? = null
    private val SKEW_SECONDS = 30L

    fun setValues(response: LoginResponse, clock: Clock = Clock.systemUTC()){
        accessToken = response.accessToken
        refreshToken = response.refreshToken
        accessTokenExpiresAt = Instant.now(clock)
            .plusSeconds(response.accessTokenExpiresIn - SKEW_SECONDS)
        refreshTokenExpiresAt = Instant.now(clock)
            .plusSeconds(response.refreshTokenExpiresIn - SKEW_SECONDS)
    }

    suspend fun loadFromDisk() { /* read + assign */ }
    suspend fun persist() { /* write to disk */ }
}