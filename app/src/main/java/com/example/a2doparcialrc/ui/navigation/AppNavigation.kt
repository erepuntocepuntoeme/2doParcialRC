package com.example.a2doparcialrc.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a2doparcialrc.ui.detalle.DetalleProductoScreen
import com.example.a2doparcialrc.ui.detalle.DetalleProductoViewModel
import com.example.a2doparcialrc.ui.productos.ProductosScreen
import com.example.a2doparcialrc.ui.publicaciones.PublicacionesScreen

private const val RUTA_DETALLE = "detalle"

/** Pestanas de la barra inferior. */
private enum class Pestana(val ruta: String, val etiqueta: String, val icono: ImageVector) {
    PRODUCTOS("productos", "Productos", Icons.Default.ShoppingCart),
    PUBLICACIONES("publicaciones", "Reseñas", Icons.AutoMirrored.Filled.List)
}

/**
 * Grafo de navegacion con barra inferior:
 *  - "productos" (inicio) -> "detalle/{productoId}"
 *  - "publicaciones"      -> "detalle/{productoId}" (al tocar el producto ligado)
 * Cada destino obtiene su propio ViewModel; `productoId` llega al SavedStateHandle del detalle.
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val entradaActual by navController.currentBackStackEntryAsState()
    val destinoActual = entradaActual?.destination
    // En el detalle se oculta la barra inferior para dar mas espacio.
    val mostrarBarra = Pestana.entries.any { pestana ->
        destinoActual?.hierarchy?.any { it.route == pestana.ruta } == true
    }

    Scaffold(
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar {
                    Pestana.entries.forEach { pestana ->
                        NavigationBarItem(
                            selected = destinoActual?.hierarchy?.any { it.route == pestana.ruta } == true,
                            onClick = { navController.irAPestana(pestana.ruta) },
                            icon = { Icon(pestana.icono, contentDescription = null) },
                            label = { Text(pestana.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { paddingInterno ->
        val abrirDetalle: (Int) -> Unit = { id -> navController.navigate("$RUTA_DETALLE/$id") }

        NavHost(
            navController = navController,
            startDestination = Pestana.PRODUCTOS.ruta,
            // Solo el padding de abajo: arriba cada pantalla tiene su TopAppBar.
            modifier = Modifier.padding(bottom = paddingInterno.calculateBottomPadding())
        ) {
            composable(Pestana.PRODUCTOS.ruta) {
                ProductosScreen(onProductoClick = abrirDetalle)
            }
            composable(Pestana.PUBLICACIONES.ruta) {
                PublicacionesScreen(onProductoClick = abrirDetalle)
            }
            composable(
                route = "$RUTA_DETALLE/{${DetalleProductoViewModel.ARG_PRODUCTO_ID}}",
                arguments = listOf(
                    navArgument(DetalleProductoViewModel.ARG_PRODUCTO_ID) { type = NavType.IntType }
                )
            ) {
                DetalleProductoScreen(onVolver = { navController.popBackStack() })
            }
        }
    }
}

/** Navegacion tipica de barra inferior: no apila pestanas repetidas y recuerda su estado. */
private fun NavHostController.irAPestana(ruta: String) = navigate(ruta) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
