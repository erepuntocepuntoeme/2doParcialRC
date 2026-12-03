package com.example.a2doparcialrc.data.mapper

import com.example.a2doparcialrc.data.remote.dto.ProductoDto
import com.example.a2doparcialrc.data.remote.dto.TasaCambioDto
import com.example.a2doparcialrc.model.Producto
import com.example.a2doparcialrc.model.TasasCambio

/*
 * MAPPER del repositorio 1 (DummyJSON + Frankfurter).
 *
 * Es la barra "-mapper-" del diagrama del profe: recibe los DTOs de las DOS APIs
 * (List<ProductoDto> y List<TasaCambioDto>) y devuelve UN solo modelo: Producto con su
 * precio en USD, BOB y EUR. Son funciones puras (sin red ni base de datos): faciles de probar.
 */

/** Une las dos APIs: a cada producto de DummyJSON le aplica la tasa del dia de Frankfurter. */
fun unirProductosConTasas(
    productos: List<ProductoDto>,
    tasas: List<TasaCambioDto>
): List<Producto> {
    val tasasDelDia = tasas.aTasasCambio()
    return productos.map { it.aProducto(tasasDelDia) }
}

/** Frankfurter v2 entrega una fila por moneda; aqui se juntan en un solo objeto. */
fun List<TasaCambioDto>.aTasasCambio(): TasasCambio {
    val bob = firstOrNull { it.quote == "BOB" }
        ?: throw IllegalStateException("La API de tipos de cambio no devolvió la tasa USD → BOB")
    val eur = firstOrNull { it.quote == "EUR" }
        ?: throw IllegalStateException("La API de tipos de cambio no devolvió la tasa USD → EUR")
    return TasasCambio(bob = bob.rate, eur = eur.rate, fecha = bob.date)
}

fun ProductoDto.aProducto(tasas: TasasCambio): Producto = Producto(
    id = id,
    titulo = title,
    descripcion = description.orEmpty(),
    categoria = category.orEmpty(),
    marca = brand,
    precios = tasas.convertir(price), // aqui se cruzan los datos de las dos APIs
    descuento = discountPercentage ?: 0.0,
    rating = rating ?: 0.0,
    stock = stock ?: 0,
    miniaturaUrl = thumbnail.orEmpty(),
    imagenes = images.orEmpty(),
    fechaTasa = tasas.fecha
)
