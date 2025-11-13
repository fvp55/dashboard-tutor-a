package com.example.plataforma_final.data.remote.model

import com.google.gson.annotations.SerializedName

data class UserDto(
    @SerializedName("id_usuario") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("apellido") val apellido: String,
    @SerializedName("email") val email: String?,
    @SerializedName("telefono") val telefono: String?,
    @SerializedName("rol") val rol: String,
    @SerializedName("provincia") val provincia: String?,
    @SerializedName("departamento") val departamento: String?,
    @SerializedName("ciudad") val ciudad: String?
)



