package com.example.a2doparcialrc.ui.detalle

import com.example.a2doparcialrc.model.Producto

data class DetalleProductoUiState(
    val producto: Producto? = null,
    val esFavorito: Boolean = false,
    val cargando: Boolean = true,
    val error: String? = null
)
