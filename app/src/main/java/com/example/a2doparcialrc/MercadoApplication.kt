package com.example.a2doparcialrc

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.a2doparcialrc.di.AppContainer

/**
 * Clase Application: Android la crea UNA vez al iniciar el proceso, antes que cualquier pantalla.
 *
 * Aqui vive el [AppContainer] (inyeccion de dependencias MANUAL, sin Hilt): todas las pantallas
 * piden sus repositorios a este contenedor, asi hay una sola base de datos y un solo Retrofit.
 */
class MercadoApplication : Application(), ImageLoaderFactory {

    lateinit var contenedor: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        contenedor = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            // Igual que en el PokeApiEjemplo: Coil reutiliza la imagen guardada en disco aunque
            // las cabeceras HTTP digan que "vencio". Asi las imagenes ya vistas salen sin internet.
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
}
