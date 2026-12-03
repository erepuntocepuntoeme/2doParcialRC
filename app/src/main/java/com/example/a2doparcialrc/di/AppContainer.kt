package com.example.a2doparcialrc.di

import android.content.Context

/**
 * Contenedor de dependencias (inyeccion MANUAL). Crea UNA sola vez cada pieza de la capa de datos
 * y se la entrega a quien la necesite. Se completa en los checkpoints 2 y 3.
 */
class AppContainer(private val context: Context)
