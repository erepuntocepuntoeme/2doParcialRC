package com.example.a2doparcialrc.data.remote.datasource

import com.example.a2doparcialrc.data.remote.JsonPlaceholderApiService
import com.example.a2doparcialrc.data.remote.dto.PublicacionDto

/** DataSource de JSONPlaceholder: las 100 publicaciones (posts). */
class PublicacionesRemoteDataSource(private val api: JsonPlaceholderApiService) {

    suspend fun obtenerPublicaciones(): List<PublicacionDto> = api.obtenerPublicaciones()
}
