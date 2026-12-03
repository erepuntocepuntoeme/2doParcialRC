package com.example.a2doparcialrc.ui.productos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a2doparcialrc.di.FabricaViewModels
import com.example.a2doparcialrc.model.Producto
import com.example.a2doparcialrc.ui.components.AvisoBanner
import com.example.a2doparcialrc.ui.components.MensajeDeError
import com.example.a2doparcialrc.ui.components.MensajeVacio
import com.example.a2doparcialrc.ui.components.PantallaCargando
import com.example.a2doparcialrc.ui.components.ProductoCard
import com.example.a2doparcialrc.ui.components.TarjetaTasaCambio
import com.example.a2doparcialrc.util.capitalizar

/**
 * Pantalla "con estado": obtiene el ViewModel (desde la fabrica), se suscribe a su `uiState`
 * y delega el dibujo en [ProductosContent], que es "sin estado".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(
    onProductoClick: (Int) -> Unit,
    viewModel: ProductosViewModel = viewModel(factory = FabricaViewModels.Fabrica)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        // Los insets de abajo los maneja el Scaffold de la navegacion (barra inferior).
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Productos") },
                actions = {
                    IconButton(onClick = viewModel::refrescar) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingInterno ->
        ProductosContent(
            uiState = uiState,
            onProductoClick = onProductoClick,
            onFavoritoClick = null, // los favoritos llegan en el checkpoint 3 (Room)
            onBuscar = viewModel::buscar,
            onCategoria = viewModel::seleccionarCategoria,
            onRefrescar = viewModel::refrescar,
            onReintentar = viewModel::reintentar,
            modifier = Modifier.padding(paddingInterno)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosContent(
    uiState: ProductosUiState,
    onProductoClick: (Int) -> Unit,
    onFavoritoClick: ((Producto) -> Unit)?,
    onBuscar: (String) -> Unit,
    onCategoria: (String?) -> Unit,
    onRefrescar: () -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val error = uiState.error
    when {
        uiState.cargando -> PantallaCargando(modifier.fillMaxSize(), "Descargando productos y tipo de cambio…")
        error != null -> MensajeDeError(error, onReintentar, modifier.fillMaxSize())
        else -> Column(modifier.fillMaxSize()) {
            if (uiState.refrescando) LinearProgressIndicator(Modifier.fillMaxWidth())
            uiState.aviso?.let { AvisoBanner(it) }

            BarraDeFiltros(uiState, onBuscar, onCategoria)

            PullToRefreshBox(
                isRefreshing = uiState.refrescando,
                onRefresh = onRefrescar,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    uiState.tasas?.let { tasas -> item(key = "tasas") { TarjetaTasaCambio(tasas) } }

                    if (uiState.productos.isEmpty()) {
                        item(key = "vacio") {
                            MensajeVacio(
                                titulo = if (uiState.totalProductos == 0) "No hay productos" else "Sin resultados",
                                detalle = if (uiState.totalProductos == 0) "Desliza hacia abajo para actualizar."
                                else "Ningún producto coincide con la búsqueda o la categoría.",
                                modifier = Modifier.fillMaxWidth(),
                                icono = Icons.Default.Search
                            )
                        }
                    }
                    items(uiState.productos, key = { it.id }) { producto ->
                        ProductoCard(
                            producto = producto,
                            onClick = { onProductoClick(producto.id) },
                            esFavorito = producto.id in uiState.favoritosIds,
                            onFavoritoClick = onFavoritoClick?.let { { it(producto) } }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraDeFiltros(
    uiState: ProductosUiState,
    onBuscar: (String) -> Unit,
    onCategoria: (String?) -> Unit
) {
    OutlinedTextField(
        value = uiState.busqueda,
        onValueChange = onBuscar,
        placeholder = { Text("Buscar por nombre, marca o categoría") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (uiState.busqueda.isNotEmpty()) {
                IconButton(onClick = { onBuscar("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                }
            }
        },
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp)
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = uiState.categoriaSeleccionada == null,
                onClick = { onCategoria(null) },
                label = { Text("Todas (${uiState.totalProductos})") }
            )
        }
        items(uiState.categorias) { categoria ->
            FilterChip(
                selected = uiState.categoriaSeleccionada == categoria,
                onClick = { onCategoria(categoria) },
                label = { Text(capitalizar(categoria)) }
            )
        }
    }
}
