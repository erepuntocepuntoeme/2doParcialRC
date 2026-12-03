package com.example.a2doparcialrc.data.repository

import com.example.a2doparcialrc.data.mapper.aTasasCambio
import com.example.a2doparcialrc.data.mapper.unirProductosConTasas
import com.example.a2doparcialrc.data.remote.datasource.ProductosRemoteDataSource
import com.example.a2doparcialrc.data.remote.datasource.TasasCambioRemoteDataSource
import com.example.a2doparcialrc.model.Producto
import com.example.a2doparcialrc.model.TasasCambio
import com.example.a2doparcialrc.util.Resultado
import com.example.a2doparcialrc.util.llamarApiSeguro
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

/**
 * Implementacion del repositorio 1 que junta DOS fuentes remotas:
 *   API 1 -> [ProductosRemoteDataSource] (DummyJSON)
 *   API 2 -> [TasasCambioRemoteDataSource] (Frankfurter)
 *
 * Checkpoint 2: los datos ya unidos se guardan en MEMORIA (StateFlow).
 */
class ProductoRepositoryImpl(
    private val productosRemoto: ProductosRemoteDataSource,
    private val tasasRemoto: TasasCambioRemoteDataSource
) : ProductoRepository {

    private val productos = MutableStateFlow<List<Producto>>(emptyList())
    private val tasas = MutableStateFlow<TasasCambio?>(null)

    override fun observarProductos(): Flow<List<Producto>> = productos.asStateFlow()

    override fun observarProducto(id: Int): Flow<Producto?> =
        productos.map { lista -> lista.firstOrNull { it.id == id } }

    override fun observarTasas(): Flow<TasasCambio?> = tasas.asStateFlow()

    override suspend fun hayDatosGuardados(): Boolean = productos.value.isNotEmpty()

    override suspend fun refrescar(): Resultado<Unit> = llamarApiSeguro {
        coroutineScope {
            // Las dos APIs se piden EN PARALELO (async): el tiempo total es el de la mas lenta.
            val productosDto = async { productosRemoto.obtenerTodos() }
            val tasasDto = async { tasasRemoto.obtenerTasasUsd() }

            // El mapper une List<ProductoDto> + List<TasaCambioDto> -> List<Producto>.
            productos.value = unirProductosConTasas(productosDto.await(), tasasDto.await())
            tasas.value = tasasDto.await().aTasasCambio()
        }
    }
}
