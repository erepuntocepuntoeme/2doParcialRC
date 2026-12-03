package com.example.a2doparcialrc.data.remote

import com.example.a2doparcialrc.data.remote.dto.TasaCambioDto
import retrofit2.http.GET
import retrofit2.http.Query

/** API 2 del repositorio de productos: tipos de cambio (https://frankfurter.dev). */
interface FrankfurterApiService {

    @GET("v2/rates")
    suspend fun obtenerTasas(
        @Query("base") base: String,
        @Query("quotes") monedas: String // ej: "EUR,BOB"
    ): List<TasaCambioDto>
}
