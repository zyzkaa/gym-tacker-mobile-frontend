package pl.edu.wat.network

import TokenAuthenticator
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val url = "http://192.168.1.23:8080/"
//    const val url = "http://10.0.2.2:8080/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val tokenStore = InMemoryTokenStore()
    fun tokenStore() = tokenStore

//    private val nonAuthOkHttp = OkHttpClient.Builder()
//        .addInterceptor(logging)
//        .build()
//
//    private val refreshRetrofit = Retrofit.Builder()
//        .baseUrl(url)
//        .client(nonAuthOkHttp)
//        .addConverterFactory(GsonConverterFactory.create())
//        .build()

//    private val refreshApi: RefreshApi = refreshRetrofit.create(RefreshApi::class.java)

    private val authInterceptor = AuthInterceptor(tokenStore)

//    private val authenticator = TokenAuthenticator(tokenStore, refreshApi)

    private val authOkHttp = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor(authInterceptor)
//        .authenticator(authenticator)
        .build()

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(url)
            .client(authOkHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ApiService by lazy { retrofit.create(ApiService::class.java) }
}
