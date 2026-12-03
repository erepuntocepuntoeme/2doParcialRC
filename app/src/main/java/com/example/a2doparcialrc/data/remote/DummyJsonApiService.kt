package com.example.a2doparcialrc.data.remote

import com.example.a2doparcialrc.data.remote.dto.ProductosRespuestaDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API 1 del repositorio de productos y API 2 del de publicaciones: https://dummyjson.com/docs/products
 * Un ApiService por API (principio I de SOLID): interfaces pequenas y enfocadas.
 */
interface DummyJsonApiService {

    /**
     * Lista de productos. `limite = 0` trae TODOS en una sola peticion.
     * `campos` (select) pide solo algunas columnas, ej: "id,title,price,thumbnail".
     */
    @GET("products")
    suspend fun obtenerProductos(
        @Query("limit") limite: Int,
        @Query("skip") salto: Int = 0,
        @Query("select") campos: String? = null // Retrofit omite el parametro si es null
    ): ProductosRespuestaDto
}
