package com.example.plataforma_final.data.remote.model

data class UsersResponse(
    val success: Boolean,
    val count: Int,
    val data: List<UserDto>
)