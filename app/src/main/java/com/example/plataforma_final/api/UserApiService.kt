package com.example.plataforma_final.api

import com.example.plataforma_final.data.remote.model.UsersResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface UserApiService {
    @GET("users.php")
    suspend fun getUsersByRole(
        @Query("role") role: String
    ): UsersResponse
}