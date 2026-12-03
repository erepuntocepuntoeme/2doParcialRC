package com.example.a2doparcialrc.model

/*
 * Modelo del dominio: lo que la app entiende por "producto". Es independiente del JSON de las
 * APIs (DTOs), de Room (entidades) y de la interfaz (Compose). Si una API cambia, solo se
 * ajusta el mapeador.
 */

/**
 * Producto listo para mostrar. Es la UNION de dos APIs:
 *  - DummyJSON aporta los datos del producto y su precio en USD;
 *  - Frankfurter aporta el tipo de cambio con el que se calculan [Precios.bob] y [Precios.eur].
 */
data class Producto(
    val id: Int,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val marca: String?,
    val precios: Precios,
    val descuento: Double,
    val rating: Double,
    val stock: Int,
    val miniaturaUrl: String,
    val imagenes: List<String>,
    /** Fecha (yyyy-MM-dd) de la tasa de cambio que se uso para convertir los precios. */
    val fechaTasa: String
)

/** El mismo precio en las tres monedas. */
data class Precios(
    val usd: Double,
    val bob: Double,
    val eur: Double
)

/** Tipo de cambio del dia: cuantos BOB y cuantos EUR vale 1 USD. */
data class TasasCambio(
    val bob: Double,
    val eur: Double,
    val fecha: String
) {
    /** Regla de negocio de la conversion: precio en USD x tasa de cada moneda. */
    fun convertir(usd: Double): Precios = Precios(usd = usd, bob = usd * bob, eur = usd * eur)
}
