package com.example.plataforma_final.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

// Data class para login
data class LoginRequest(
    val email: String,
    val password: String
)

// Data class para la respuesta del servidor
data class LoginResponse(
    val success: Boolean,
    val message: String
)

interface ApiService {
    @POST("login.php") // Ajustá el endpoint según tu backend
    fun loginUser(@Body request: LoginRequest): Call<LoginResponse>
}
