package com.example.a2doparcialrc.ui

/**
 * Estado de la conexion con las APIs: lo unico que cada ViewModel maneja por su cuenta.
 * Los DATOS no van aqui: llegan del repositorio por Flow.
 *
 * @property cargando primera descarga (todavia no hay nada que mostrar).
 * @property refrescando hay datos en pantalla y se estan actualizando por detras.
 * @property error mensaje del ultimo intento fallido (null si salio bien).
 */
data class EstadoRed(
    val cargando: Boolean = true,
    val refrescando: Boolean = false,
    val error: String? = null
)
