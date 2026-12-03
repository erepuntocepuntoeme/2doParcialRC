package com.example.a2doparcialrc.model

/**
 * Publicacion (post) mostrada como una resena o novedad de un producto. Es la UNION de dos APIs:
 *  - JSONPlaceholder aporta el titulo y el contenido del post;
 *  - DummyJSON aporta el producto ligado (regla: productoId = post.id, ver PublicacionMapper).
 */
data class Publicacion(
    val id: Int,
    val usuarioId: Int,
    val titulo: String,
    val contenido: String,
    val producto: ProductoLigado
)

/** Version liviana del producto: solo lo necesario para dibujarlo dentro de la publicacion. */
data class ProductoLigado(
    val id: Int,
    val titulo: String,
    val categoria: String,
    val miniaturaUrl: String,
    val precioUsd: Double
)
