package com.example.a2doparcialrc.data.repository

import com.example.a2doparcialrc.model.Producto
import com.example.a2doparcialrc.model.TasasCambio
import com.example.a2doparcialrc.util.Resultado
import kotlinx.coroutines.flow.Flow

/**
 * Repositorio 1: productos de DummyJSON + tipo de cambio de Frankfurter.
 *
 * Es una INTERFAZ (principios O, L y D de SOLID): los ViewModels dependen de este contrato y no
 * saben si detras hay memoria, Room o Retrofit. Se puede cambiar la implementacion sin tocarlos.
 */
interface ProductoRepository {

    /** Lista de productos (con precios en USD, BOB y EUR). Se actualiza sola cuando cambia. */
    fun observarProductos(): Flow<List<Producto>>

    /** Un producto por id; emite null si todavia no esta disponible. */
    fun observarProducto(id: Int): Flow<Producto?>

    /** Tipo de cambio guardado (null si nunca se descargo). */
    fun observarTasas(): Flow<TasasCambio?>

    suspend fun hayDatosGuardados(): Boolean

    /** Descarga las DOS APIs, las une con el mapper y actualiza los datos observados. */
    suspend fun refrescar(): Resultado<Unit>
}
