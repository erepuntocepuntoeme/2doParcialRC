package com.example.a2doparcialrc.data.remote

import com.example.a2doparcialrc.data.remote.dto.PublicacionDto
import retrofit2.http.GET

/** API 1 del repositorio de publicaciones: posts de prueba (https://jsonplaceholder.typicode.com). */
interface JsonPlaceholderApiService {

    @GET("posts")
    suspend fun obtenerPublicaciones(): List<PublicacionDto>
}
