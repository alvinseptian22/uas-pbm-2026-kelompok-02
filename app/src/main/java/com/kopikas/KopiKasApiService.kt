package com.kopikas

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

data class MenuApiItem(
    @SerializedName(value = "nama", alternate = ["name", "nama_menu", "title"])
    val nama: String = "",
    @SerializedName(value = "kategori", alternate = ["category"])
    val kategori: String = "",
    @SerializedName(value = "harga", alternate = ["price"])
    val harga: Int = 0
)

interface KopiKasApiService {
    @GET("MenuKopiKas")
    suspend fun getMenuKafe(): List<MenuApiItem>
}

object RetrofitClient {
    private const val BASE_URL =
        "https://gist.githubusercontent.com/fharadiva55/aa2e54c17c2038338475a212889ce9d0/raw/"
    private const val USER_AGENT_VALUE = "KopiKas-Android-App"
    private const val TIMEOUT_SECONDS = 15L

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT_VALUE)
                    .header("Cache-Control", "no-cache")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    val api: KopiKasApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KopiKasApiService::class.java)
    }
}
