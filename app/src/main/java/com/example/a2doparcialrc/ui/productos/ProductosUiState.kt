package com.example.a2doparcialrc.ui.productos

import com.example.a2doparcialrc.model.Producto
import com.example.a2doparcialrc.model.TasasCambio

/** Todo lo que la pantalla de productos necesita para dibujarse, en un solo objeto inmutable. */
data class ProductosUiState(
    /** Productos ya filtrados por busqueda y categoria. */
    val productos: List<Producto> = emptyList(),
    /** Cuantos productos hay en total (sin filtrar): sirve para distinguir "vacio" de "sin resultados". */
    val totalProductos: Int = 0,
    val categorias: List<String> = emptyList(),
    val categoriaSeleccionada: String? = null,
    val busqueda: String = "",
    val tasas: TasasCambio? = null,
    val favoritosIds: Set<Int> = emptySet(),
    val cargando: Boolean = true,
    val refrescando: Boolean = false,
    /** Error que impide mostrar algo (no hay datos guardados). */
    val error: String? = null,
    /** Aviso no bloqueante: hay datos, pero el ultimo refresco fallo. */
    val aviso: String? = null
)
