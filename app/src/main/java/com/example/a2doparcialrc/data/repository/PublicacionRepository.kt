package com.example.a2doparcialrc.data.repository

import com.example.a2doparcialrc.model.Publicacion
import com.example.a2doparcialrc.util.Resultado
import kotlinx.coroutines.flow.Flow

/** Repositorio 2: publicaciones de JSONPlaceholder, cada una ligada a un producto de DummyJSON. */
interface PublicacionRepository {

    fun observarPublicaciones(): Flow<List<Publicacion>>

    suspend fun hayDatosGuardados(): Boolean

    /** Descarga las DOS APIs, las une con el mapper y actualiza los datos observados. */
    suspend fun refrescar(): Resultado<Unit>
}
