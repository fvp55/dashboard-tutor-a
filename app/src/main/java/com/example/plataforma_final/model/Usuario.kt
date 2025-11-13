package com.example.plataforma_final.model

data class Usuario(
    val id_usuario: Int,
    val nombre: String,
    val apellido: String,
    val email: String,
    val ciudad: String,
    val provincia: String,
    val departamento: String,
    val rol: String
)