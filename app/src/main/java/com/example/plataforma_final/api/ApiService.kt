package com.example.plataforma_final.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET

// 🔹 Modelos de datos para login
data class LoginRequest(val email: String, val password: String)
data class User(val nombre: String, val email: String, val rol: String)
data class LoginResponse(val success: Boolean, val message: String?, val user: User?)

// 🔹 Modelos de datos para usuarios (adaptados desde tutoriaapp)
data class UsuariosResponse(
    val success: Boolean,
    val usuarios: List<Usuario>
)

data class Usuario(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String
)

// 🔹 Interfaz de Retrofit con todos los endpoints
interface ApiService {

    // --- Login ---
    @POST("login.php")
    fun login(@Body request: LoginRequest): Call<LoginResponse>

    // --- Usuarios ---
    @GET("get_alumno.php")
    suspend fun getAlumnos(): UsuariosResponse

    @GET("get_tutor.php")
    suspend fun getTutores(): UsuariosResponse

    @GET("listar.php")
    suspend fun listarUsuarios(): com.example.plataforma_final.model.UsuariosResponse
}