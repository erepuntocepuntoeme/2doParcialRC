package com.example.a2doparcialrc.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a2doparcialrc.MercadoApplication
import com.example.a2doparcialrc.ui.detalle.DetalleProductoViewModel
import com.example.a2doparcialrc.ui.productos.ProductosViewModel
import com.example.a2doparcialrc.ui.publicaciones.PublicacionesViewModel

/**
 * ViewModelProvider.Factory: le dice a Android COMO construir cada ViewModel, pasandole los
 * repositorios del [AppContainer] por el constructor (inyeccion manual).
 *
 * Uso en una pantalla: `viewModel(factory = FabricaViewModels.Fabrica)`.
 */
object FabricaViewModels {

    val Fabrica: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            ProductosViewModel(contenedor().productoRepository)
        }
        initializer {
            DetalleProductoViewModel(
                savedStateHandle = createSavedStateHandle(), // trae el argumento de navegacion
                productoRepository = contenedor().productoRepository
            )
        }
        initializer {
            PublicacionesViewModel(contenedor().publicacionRepository)
        }
    }

    /** Obtiene el contenedor desde la clase Application. */
    private fun CreationExtras.contenedor(): AppContainer =
        (this[APPLICATION_KEY] as MercadoApplication).contenedor
}
