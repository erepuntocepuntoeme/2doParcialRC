package com.example.a2doparcialrc.data.remote.dto

/*
 * DTOs (Data Transfer Objects): reflejan EXACTAMENTE la forma del JSON de la API.
 * Los nombres estan en ingles porque son los de la API; el modelo del dominio los traduce.
 * Los campos que pueden faltar (por ejemplo, al usar `select=`) son nullable: Gson deja null.
 */

// GET https://dummyjson.com/products?limit=0
data class ProductosRespuestaDto(
    val products: List<ProductoDto>,
    val total: Int,
    val skip: Int,
    val limit: Int
)

data class ProductoDto(
    val id: Int,
    val title: String,
    val description: String?,
    val category: String?,
    val price: Double,
    val discountPercentage: Double?,
    val rating: Double?,
    val stock: Int?,
    val brand: String?,
    val thumbnail: String?,
    val images: List<String>?
)
