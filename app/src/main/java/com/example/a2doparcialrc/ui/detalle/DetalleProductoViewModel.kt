package com.example.a2doparcialrc.ui.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2doparcialrc.data.repository.ProductoRepository
import com.example.a2doparcialrc.ui.EstadoRed
import com.example.a2doparcialrc.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel del detalle. El id del producto llega como argumento de navegacion y
 * Navigation Compose lo deja en el [SavedStateHandle].
 *
 * El detalle se lee del repositorio (no se vuelve a pedir a la API). Solo si todavia no hay
 * productos descargados (p. ej. se llego desde Publicaciones) se descargan una vez.
 */
class DetalleProductoViewModel(
    savedStateHandle: SavedStateHandle,
    private val productoRepository: ProductoRepository
) : ViewModel() {

    private val productoId: Int = checkNotNull(savedStateHandle.get<Int>(ARG_PRODUCTO_ID))

    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<DetalleProductoUiState> = combine(
        productoRepository.observarProducto(productoId),
        _estadoRed
    ) { producto, red ->
        DetalleProductoUiState(
            producto = producto,
            cargando = producto == null && red.cargando,
            error = if (producto == null) red.error else null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DetalleProductoUiState()
    )

    init {
        viewModelScope.launch {
            if (productoRepository.hayDatosGuardados()) {
                _estadoRed.value = EstadoRed(cargando = false)
            } else {
                descargar()
            }
        }
    }

    fun reintentar() {
        _estadoRed.value = EstadoRed(cargando = true)
        viewModelScope.launch { descargar() }
    }

    private suspend fun descargar() {
        val error = (productoRepository.refrescar() as? Resultado.Error)?.mensaje
        _estadoRed.value = EstadoRed(cargando = false, error = error)
    }

    companion object {
        const val ARG_PRODUCTO_ID = "productoId"
    }
}
