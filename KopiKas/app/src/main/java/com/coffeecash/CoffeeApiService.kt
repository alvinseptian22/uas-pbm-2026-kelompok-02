package com.coffeecash

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class MenuApiItem(
    val nama: String = "",
    val kategori: String = "",
    val harga: Int = 0
)

interface CoffeeApiService {
    @GET("MenuKopiKas")
    suspend fun getMenuKafe(): List<MenuApiItem>
}

object RetrofitClient {
    private const val BASE_URL = "https://gist.githubusercontent.com/fharadiva55/aa2e54c17c203838475a212889ce9d0/raw/"

    val api: CoffeeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoffeeApiService::class.java)
    }
}