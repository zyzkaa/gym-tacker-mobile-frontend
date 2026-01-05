package pl.edu.wat.data

import java.time.LocalDateTime

data class LoginResponse(
    val userInfo: UserResponse,
    val tokenType: String,
    val accessToken: String,
    val accessTokenExpiresIn: Long,
    val refreshToken: String,
    val refreshTokenExpiresIn: Long
)
