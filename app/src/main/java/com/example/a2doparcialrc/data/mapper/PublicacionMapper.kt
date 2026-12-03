package com.example.a2doparcialrc.data.mapper

import com.example.a2doparcialrc.data.remote.dto.ProductoDto
import com.example.a2doparcialrc.data.remote.dto.PublicacionDto
import com.example.a2doparcialrc.model.ProductoLigado
import com.example.a2doparcialrc.model.Publicacion

/*
 * MAPPER del repositorio 2 (JSONPlaceholder + DummyJSON).
 *
 * Recibe List<PublicacionDto> y List<ProductoDto> y devuelve List<Publicacion>, donde cada post
 * lleva "pegado" un producto. Las APIs no se conocen entre si, asi que la regla de enlace es nuestra:
 *
 *   REGLA: productoId = post.id
 *   - Los posts van del 1 al 100 y DummyJSON tiene 194 productos (ids 1..194), asi que siempre hay pareja.
 *   - Es determinista: el post 7 SIEMPRE se liga con el producto 7 (no cambia entre ejecuciones).
 *   - Respaldo por si faltara un id: se usa productos[(post.id - 1) mod n] (tambien determinista).
 *
 * Los productos llegan en UNA sola peticion y se indexan en un Map por id: buscar es O(1),
 * en vez de hacer 100 llamadas sueltas a /products/{id}.
 */
fun unirPublicacionesConProductos(
    publicaciones: List<PublicacionDto>,
    productos: List<ProductoDto>
): List<Publicacion> {
    if (productos.isEmpty()) return emptyList()
    val productosPorId = productos.associateBy { it.id }

    return publicaciones.map { post ->
        val producto = productoLigadoA(post.id, productosPorId, productos)
        Publicacion(
            id = post.id,
            usuarioId = post.userId,
            titulo = post.title,
            contenido = post.body,
            producto = producto.aProductoLigado()
        )
    }
}

/** Aplica la regla de enlace post -> producto. `productos` no puede estar vacia. */
fun productoLigadoA(
    postId: Int,
    productosPorId: Map<Int, ProductoDto>,
    productos: List<ProductoDto>
): ProductoDto = productosPorId[postId] ?: productos[(postId - 1).mod(productos.size)]

fun ProductoDto.aProductoLigado(): ProductoLigado = ProductoLigado(
    id = id,
    titulo = title,
    categoria = category.orEmpty(),
    miniaturaUrl = thumbnail.orEmpty(),
    precioUsd = price
)
