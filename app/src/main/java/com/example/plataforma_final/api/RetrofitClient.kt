package com.example.plataforma_final.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 🔹 Usamos el enlace de plataforma_final
    private const val BASE_URL = "http://192.168.1.175/TUTORIAKOTLIN/usuarios/"

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}