package com.example.a2doparcialrc.ui.publicaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.a2doparcialrc.ui.components.AvisoBanner
import com.example.a2doparcialrc.ui.components.MensajeDeError
import com.example.a2doparcialrc.ui.components.MensajeVacio
import com.example.a2doparcialrc.ui.components.PantallaCargando
import com.example.a2doparcialrc.ui.components.PublicacionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicacionesScreen(
    onProductoClick: (Int) -> Unit,
    viewModel: PublicacionesViewModel = viewModel(factory = FabricaViewModels.Fabrica)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Reseñas de productos") },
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
        PublicacionesContent(
            uiState = uiState,
            onProductoClick = onProductoClick,
            onRefrescar = viewModel::refrescar,
            onReintentar = viewModel::reintentar,
            modifier = Modifier.padding(paddingInterno)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicacionesContent(
    uiState: PublicacionesUiState,
    onProductoClick: (Int) -> Unit,
    onRefrescar: () -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val error = uiState.error
    when {
        uiState.cargando -> PantallaCargando(modifier.fillMaxSize(), "Descargando publicaciones y productos…")
        error != null -> MensajeDeError(error, onReintentar, modifier.fillMaxSize())
        else -> Column(modifier.fillMaxSize()) {
            if (uiState.refrescando) LinearProgressIndicator(Modifier.fillMaxWidth())
            uiState.aviso?.let { AvisoBanner(it) }

            PullToRefreshBox(
                isRefreshing = uiState.refrescando,
                onRefresh = onRefrescar,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.publicaciones.isEmpty()) {
                        item {
                            MensajeVacio(
                                titulo = "No hay publicaciones",
                                detalle = "Desliza hacia abajo para actualizar.",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    items(uiState.publicaciones, key = { it.id }) { publicacion ->
                        PublicacionCard(publicacion = publicacion, onProductoClick = onProductoClick)
                    }
                }
            }
        }
    }
}
