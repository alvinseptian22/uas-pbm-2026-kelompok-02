package com.kopikas

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class MenuApiItem(
    @SerializedName(value = "nama", alternate = ["name", "nama_menu", "title"])
    val nama: String = "",
    @SerializedName(value = "kategori", alternate = ["category"])
    val kategori: String = "",
    @SerializedName(value = "harga", alternate = ["price"])
    val harga: Int = 0
)

interface CoffeeApiService {
    @GET("MenuKopiKas")
    suspend fun getMenuKafe(): List<MenuApiItem>
}

object RetrofitClient {
    private const val BASE_URL =
        "https://gist.githubusercontent.com/fharadiva55/aa2e54c17c2038338475a212889ce9d0/raw/"

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", "KopiKas-Android-App")
                .header("Cache-Control", "no-cache")
                .build()
            chain.proceed(request)
        }
        .build()

    val api: CoffeeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoffeeApiService::class.java)
    }
}