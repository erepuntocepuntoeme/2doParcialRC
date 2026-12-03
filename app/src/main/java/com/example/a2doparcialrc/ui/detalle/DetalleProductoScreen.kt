package com.example.a2doparcialrc.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.a2doparcialrc.di.FabricaViewModels
import com.example.a2doparcialrc.model.Producto
import com.example.a2doparcialrc.ui.components.MensajeDeError
import com.example.a2doparcialrc.ui.components.MensajeVacio
import com.example.a2doparcialrc.ui.components.PantallaCargando
import com.example.a2doparcialrc.ui.components.TablaPrecios
import com.example.a2doparcialrc.util.capitalizar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleProductoScreen(
    onVolver: () -> Unit,
    viewModel: DetalleProductoViewModel = viewModel(factory = FabricaViewModels.Fabrica)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        uiState.producto?.titulo ?: "Detalle",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingInterno ->
        val modifier = Modifier
            .padding(paddingInterno)
            .fillMaxSize()
        val producto = uiState.producto
        val error = uiState.error
        when {
            producto != null -> DetalleContent(producto, modifier)
            uiState.cargando -> PantallaCargando(modifier, "Cargando producto…")
            error != null -> MensajeDeError(error, viewModel::reintentar, modifier)
            else -> MensajeVacio(
                titulo = "Producto no encontrado",
                detalle = "Este producto no está entre los datos descargados.",
                modifier = modifier
            )
        }
    }
}

@Composable
private fun DetalleContent(producto: Producto, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Galeria de imagenes deslizable
        val imagenes = producto.imagenes.ifEmpty { listOf(producto.miniaturaUrl) }
        LazyRow(
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(imagenes) { url ->
                AsyncImage(
                    model = url,
                    contentDescription = producto.titulo,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .then(if (imagenes.size == 1) Modifier.fillParentMaxWidth() else Modifier.width(280.dp))
                        .height(260.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }

        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(producto.titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = {}, label = { Text(capitalizar(producto.categoria)) })
                producto.marca?.let { AssistChip(onClick = {}, label = { Text(it) }) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text(String.format("%.2f / 5", producto.rating), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.width(16.dp))
                Text(
                    if (producto.stock > 0) "Stock: ${producto.stock} unidades" else "Sin stock",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (producto.stock > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                )
            }
            if (producto.descuento > 0) {
                Text(
                    String.format("¡%.0f%% de descuento!", producto.descuento),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            TablaPrecios(precios = producto.precios, fechaTasa = producto.fechaTasa)
            Text("Descripción", style = MaterialTheme.typography.titleMedium)
            Text(producto.descripcion, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
