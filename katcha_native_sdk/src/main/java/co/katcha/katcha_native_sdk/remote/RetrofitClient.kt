package co.katcha.katcha_native_sdk.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitClient private constructor(baseUrl: String) {
    val api: CaptchaApiInterface

    init {
        val okHttpClient = OkHttpClient.Builder()
            .build()

        api = Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
            .create(CaptchaApiInterface::class.java)
    }

    companion object {
        private val clients = mutableMapOf<String, RetrofitClient>()

        fun getInstance(baseUrl: String): RetrofitClient {
            return synchronized(clients) {
                clients.getOrPut(baseUrl) { RetrofitClient(baseUrl) }
            }
        }
    }
}
