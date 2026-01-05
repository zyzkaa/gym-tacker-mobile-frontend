import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import pl.edu.wat.network.ApiService
import pl.edu.wat.network.RefreshRequest
import pl.edu.wat.network.TokenStore

class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val authApi: ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null

        val currentRefresh = tokenStore.refreshToken ?: return null

        val newTokens = try {
            runBlocking {
                authApi.refresh(RefreshRequest(currentRefresh))
            }
        } catch (e: Exception) {
            return null
        }

        tokenStore.accessToken = newTokens.accessToken
        newTokens.refreshToken?.let { tokenStore.refreshToken = it }

        return response.request.newBuilder()
            .header("Authorization", "Bearer ${newTokens.accessToken}")
            .build()
    }
}
