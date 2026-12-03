package com.example.a2doparcialrc.ui.publicaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a2doparcialrc.data.repository.PublicacionRepository
import com.example.a2doparcialrc.ui.EstadoRed
import com.example.a2doparcialrc.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** ViewModel de las publicaciones: combina la lista del repositorio con el estado de la red. */
class PublicacionesViewModel(
    private val publicacionRepository: PublicacionRepository
) : ViewModel() {

    private val _estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<PublicacionesUiState> = combine(
        publicacionRepository.observarPublicaciones(),
        _estadoRed
    ) { publicaciones, red ->
        val hayDatos = publicaciones.isNotEmpty()
        PublicacionesUiState(
            publicaciones = publicaciones,
            cargando = red.cargando && !hayDatos,
            refrescando = red.refrescando,
            error = if (hayDatos) null else red.error,
            aviso = if (hayDatos) red.error else null
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PublicacionesUiState()
    )

    init {
        viewModelScope.launch {
            if (publicacionRepository.hayDatosGuardados()) {
                _estadoRed.value = EstadoRed(cargando = false, refrescando = true)
            }
            descargar()
        }
    }

    fun refrescar() {
        val red = _estadoRed.value
        if (red.refrescando || (red.cargando && red.error == null)) return
        _estadoRed.update { it.copy(refrescando = true, error = null) }
        viewModelScope.launch { descargar() }
    }

    fun reintentar() {
        _estadoRed.value = EstadoRed(cargando = true)
        viewModelScope.launch { descargar() }
    }

    private suspend fun descargar() {
        val error = (publicacionRepository.refrescar() as? Resultado.Error)?.mensaje
        _estadoRed.value = EstadoRed(cargando = false, refrescando = false, error = error)
    }
}
