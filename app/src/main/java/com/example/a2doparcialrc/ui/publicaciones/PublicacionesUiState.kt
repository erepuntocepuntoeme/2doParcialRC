package com.example.a2doparcialrc.ui.publicaciones

import com.example.a2doparcialrc.model.Publicacion

data class PublicacionesUiState(
    val publicaciones: List<Publicacion> = emptyList(),
    val cargando: Boolean = true,
    val refrescando: Boolean = false,
    val error: String? = null,
    val aviso: String? = null
)
