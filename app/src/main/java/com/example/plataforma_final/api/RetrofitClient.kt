package com.example.plataforma_final.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://192.168.1.175/TUTORIAKOTLIN/usuarios/"

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 🔹 Para login y estadísticas
    val instance: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    // 🔹 Para MainActivity (users.php)
    val userApiService: UserApiService by lazy {
        retrofit.create(UserApiService::class.java)
    }
}