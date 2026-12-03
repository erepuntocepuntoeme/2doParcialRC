package com.example.a2doparcialrc.data.remote.datasource

import com.example.a2doparcialrc.data.remote.DummyJsonApiService
import com.example.a2doparcialrc.data.remote.dto.ProductoDto

/**
 * DataSource de DummyJSON (principio S: una clase = una fuente de datos).
 *
 * Es la API que se REPITE en los dos repositorios: ProductoRepository la usa como API 1 y
 * PublicacionRepository como API 2. Por eso es una clase aparte y reutilizable.
 * Devuelve DTOs: convertirlos al dominio es trabajo del mapper.
 */
class ProductosRemoteDataSource(private val api: DummyJsonApiService) {

    /** Todos los productos con todos sus campos, en UNA sola peticion (limit=0). */
    suspend fun obtenerTodos(): List<ProductoDto> =
        api.obtenerProductos(limite = 0).products

    /** Solo los campos que necesita una publicacion, para los primeros `cantidad` productos. */
    suspend fun obtenerResumen(cantidad: Int = 100): List<ProductoDto> =
        api.obtenerProductos(limite = cantidad, campos = "id,title,price,thumbnail,category").products
}
