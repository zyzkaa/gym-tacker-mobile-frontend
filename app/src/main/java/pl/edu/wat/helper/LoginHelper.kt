package pl.edu.wat.helper

import pl.edu.wat.data.LoginResponse
import pl.edu.wat.network.TokenStore
import java.time.Instant

class LoginHelper {
    companion object{
        fun setTokens(loginResponse: LoginResponse, tokenStore: TokenStore){
            tokenStore.accessToken = loginResponse.accessToken
            tokenStore.accessTokenExpiresAt = Instant.now().plusSeconds(loginResponse.accessTokenExpiresIn)
            tokenStore.refreshToken = loginResponse.refreshToken
            tokenStore.refreshTokenExpiresAt = Instant.now().plusSeconds(loginResponse.refreshTokenExpiresIn)
        }
    }

}