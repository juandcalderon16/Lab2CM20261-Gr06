package com.example.lab2

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// 1. Modelo de datos que empareja con el JSON de MockAPI
data class ShippingConfig(
    val id: String,
    val shippingCost: Long,
    val taxPercentage: Int
)

// 2. Interfaz que define el Endpoint para Retrofit
interface ShippingApiService {
    @GET("config")
    suspend fun getShippingConfig(): List<ShippingConfig>
}

// 3. Cliente para inicializar la conexión con tu URL
object RetrofitClient {
    // ⚠️ REEMPLAZA ESTA URL POR TU URL REAL DE MOCKAPI (Asegúrate de dejar el "/" al final)
    private const val BASE_URL = "https://6a22ee065c610353286a8aa7.mockapi.io/"

    val instance: ShippingApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ShippingApiService::class.java)
    }
}