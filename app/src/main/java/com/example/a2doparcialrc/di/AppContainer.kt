package com.example.a2doparcialrc.di

import android.content.Context
import com.example.a2doparcialrc.data.remote.RetrofitClient
import com.example.a2doparcialrc.data.remote.datasource.ProductosRemoteDataSource
import com.example.a2doparcialrc.data.remote.datasource.PublicacionesRemoteDataSource
import com.example.a2doparcialrc.data.remote.datasource.TasasCambioRemoteDataSource
import com.example.a2doparcialrc.data.repository.ProductoRepository
import com.example.a2doparcialrc.data.repository.ProductoRepositoryImpl
import com.example.a2doparcialrc.data.repository.PublicacionRepository
import com.example.a2doparcialrc.data.repository.PublicacionRepositoryImpl

/**
 * Contenedor de dependencias (inyeccion MANUAL, sin Hilt). Es el UNICO lugar que conoce las
 * clases concretas (…Impl, DataSources, Retrofit). Los ViewModels reciben las INTERFACES:
 * principio D de SOLID (dependo de abstracciones, no de detalles).
 *
 * `by lazy`: cada pieza se crea la primera vez que alguien la pide, y una sola vez.
 */
class AppContainer(private val context: Context) {

    // --- DataSources: uno por API ---
    private val productosRemoto by lazy { ProductosRemoteDataSource(RetrofitClient.dummyJson) }
    private val tasasRemoto by lazy { TasasCambioRemoteDataSource(RetrofitClient.frankfurter) }
    private val publicacionesRemoto by lazy { PublicacionesRemoteDataSource(RetrofitClient.jsonPlaceholder) }

    // --- Repositorios: cada uno junta 2 APIs (DummyJSON se reutiliza en ambos) ---
    val productoRepository: ProductoRepository by lazy {
        ProductoRepositoryImpl(productosRemoto, tasasRemoto)
    }

    val publicacionRepository: PublicacionRepository by lazy {
        PublicacionRepositoryImpl(publicacionesRemoto, productosRemoto)
    }
}
