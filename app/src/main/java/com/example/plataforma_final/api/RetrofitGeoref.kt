package com.example.plataforma_final.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// 🔹 Modelos de datos que devuelve la API georef
data class Centroide(val lat: Double, val lon: Double)
data class Localidad(val id: String, val nombre: String, val centroide: Centroide)
data class GeorefResponse(val localidades: List<Localidad>)

// 🔹 Interfaz Retrofit para la API georef
interface GeorefService {
    @GET("localidades")
    suspend fun localidades(
        @Query("provincia") provincia: String,
        @Query("departamento") departamento: String,
        @Query("campos") campos: String = "id,nombre,centroide.lat,centroide.lon",
        @Query("max") max: Int = 1000
    ): GeorefResponse
}

// 🔹 Cliente Retrofit para georef
object RetrofitGeoref {
    val instance: GeorefService by lazy {
        Retrofit.Builder()
            .baseUrl("https://apis.datos.gob.ar/georef/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeorefService::class.java)
    }
}