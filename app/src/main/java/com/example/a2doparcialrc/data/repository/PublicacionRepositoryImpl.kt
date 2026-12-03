package com.example.a2doparcialrc.data.repository

import com.example.a2doparcialrc.data.mapper.unirPublicacionesConProductos
import com.example.a2doparcialrc.data.remote.datasource.ProductosRemoteDataSource
import com.example.a2doparcialrc.data.remote.datasource.PublicacionesRemoteDataSource
import com.example.a2doparcialrc.model.Publicacion
import com.example.a2doparcialrc.util.Resultado
import com.example.a2doparcialrc.util.llamarApiSeguro
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementacion del repositorio 2 que junta DOS fuentes remotas:
 *   API 1 -> [PublicacionesRemoteDataSource] (JSONPlaceholder)
 *   API 2 -> [ProductosRemoteDataSource] (DummyJSON, la misma clase que usa el repositorio 1)
 *
 * Checkpoint 2: los datos ya unidos se guardan en MEMORIA (StateFlow).
 */
class PublicacionRepositoryImpl(
    private val publicacionesRemoto: PublicacionesRemoteDataSource,
    private val productosRemoto: ProductosRemoteDataSource
) : PublicacionRepository {

    private val publicaciones = MutableStateFlow<List<Publicacion>>(emptyList())

    override fun observarPublicaciones(): Flow<List<Publicacion>> = publicaciones.asStateFlow()

    override suspend fun hayDatosGuardados(): Boolean = publicaciones.value.isNotEmpty()

    override suspend fun refrescar(): Resultado<Unit> = llamarApiSeguro {
        coroutineScope {
            val postsDto = async { publicacionesRemoto.obtenerPublicaciones() }
            // UNA sola peticion con los 100 primeros productos (no 100 llamadas sueltas).
            val productosDto = async { productosRemoto.obtenerResumen(cantidad = 100) }

            publicaciones.value = unirPublicacionesConProductos(postsDto.await(), productosDto.await())
        }
    }
}
