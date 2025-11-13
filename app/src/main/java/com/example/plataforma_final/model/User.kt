package com.example.plataforma_final.domain.model

import com.example.plataforma_final.data.remote.model.UserDto

// 🔹 Modelo de dominio: lo que usa tu app internamente
data class User(
    val id: Int,
    val nombre: String,
    val apellido: String,
    val email: String?,
    val telefono: String?,
    val rol: String,
    val provincia: String?,
    val departamento: String?,
    val ciudad: String?
)

// 🔹 Mapper: convierte un UserDto (JSON crudo) en User (modelo limpio)
fun UserDto.toDomain(): User = User(
    id = id,
    nombre = nombre,
    apellido = apellido,
    email = email,
    telefono = telefono,
    rol = rol,
    provincia = provincia,
    departamento = departamento,
    ciudad = ciudad
)