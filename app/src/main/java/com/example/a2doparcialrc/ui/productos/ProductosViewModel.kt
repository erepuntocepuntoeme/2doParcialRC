package com.example.a2doparcialrc.ui.productos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2doparcialrc.data.repository.ProductoRepository
import com.example.a2doparcialrc.model.Producto
import com.example.a2doparcialrc.ui.EstadoRed
import com.example.a2doparcialrc.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lo que el usuario escribio o eligio para filtrar. */
private data class Filtro(val busqueda: String = "", val categoria: String? = null)

/**
 * ViewModel de la lista de productos. Depende de la INTERFAZ [ProductoRepository] (no de
 * Retrofit ni de Room) y la recibe por constructor desde la fabrica (inyeccion manual).
 *
 * Combina varios flujos en un solo [uiState]:
 *  1. los productos del repositorio;  2. el tipo de cambio;  3. el filtro;  4. el estado de la red.
 */
class ProductosViewModel(
    private val productoRepository: ProductoRepository
) : ViewModel() {

    private val _filtro = MutableStateFlow(Filtro())
    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<ProductosUiState> = combine(
        productoRepository.observarProductos(),
        productoRepository.observarTasas(),
        _filtro,
        _estadoRed
    ) { productos, tasas, filtro, red ->
        val hayDatos = productos.isNotEmpty()
        ProductosUiState(
            productos = filtrar(productos, filtro),
            totalProductos = productos.size,
            categorias = productos.map { it.categoria }.filter { it.isNotBlank() }.distinct().sorted(),
            categoriaSeleccionada = filtro.categoria,
            busqueda = filtro.busqueda,
            tasas = tasas,
            cargando = red.cargando && !hayDatos,
            refrescando = red.refrescando,
            // Sin datos el error bloquea la pantalla; con datos es solo un aviso.
            error = if (hayDatos) null else red.error,
            aviso = if (hayDatos) red.error else null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductosUiState()
    )

    init {
        viewModelScope.launch {
            if (productoRepository.hayDatosGuardados()) {
                // Ya hay datos: se muestran al instante y se actualizan por detras.
                _estadoRed.value = EstadoRed(cargando = false, refrescando = true)
            }
            descargar()
        }
    }

    fun buscar(texto: String) = _filtro.update { it.copy(busqueda = texto) }

    /** Tocar la categoria ya elegida la quita (vuelve a "Todas"). */
    fun seleccionarCategoria(categoria: String?) = _filtro.update {
        it.copy(categoria = if (it.categoria == categoria) null else categoria)
    }

    /** Gesto "deslizar para refrescar" o boton de la barra superior. */
    fun refrescar() {
        val red = _estadoRed.value
        if (red.refrescando || (red.cargando && red.error == null)) return
        _estadoRed.update { it.copy(refrescando = true, error = null) }
        viewModelScope.launch { descargar() }
    }

    /** Boton "Reintentar" de la pantalla de error. */
    fun reintentar() {
        _estadoRed.value = EstadoRed(cargando = true)
        viewModelScope.launch { descargar() }
    }

    private suspend fun descargar() {
        // El resultado NO trae la lista: el repositorio actualiza su Flow y la pantalla se redibuja.
        val error = (productoRepository.refrescar() as? Resultado.Error)?.mensaje
        _estadoRed.value = EstadoRed(cargando = false, refrescando = false, error = error)
    }

    private fun filtrar(productos: List<Producto>, filtro: Filtro): List<Producto> {
        val texto = filtro.busqueda.trim()
        return productos.filter { producto ->
            (filtro.categoria == null || producto.categoria == filtro.categoria) &&
                (texto.isEmpty() ||
                    producto.titulo.contains(texto, ignoreCase = true) ||
                    producto.marca?.contains(texto, ignoreCase = true) == true ||
                    producto.categoria.contains(texto, ignoreCase = true))
        }
    }
}
