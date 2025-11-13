package com.example.plataforma_final.data

import com.example.plataforma_final.api.RetrofitClient
import com.example.plataforma_final.domain.model.User
import com.example.plataforma_final.domain.model.toDomain

class UserRepository {

    // 🔹 Usar el servicio correcto que apunta a users.php
    private val api = RetrofitClient.userApiService

    suspend fun fetchUsers(role: String): Result<List<User>> = runCatching {
        val response = api.getUsersByRole(role)   // 🔹 ahora sí, llama a users.php
        response.data.map { it.toDomain() }       // 🔹 convierte UserDto → User
    }
}